package commands.streams;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import commands.Command;
import commands.CommandResult;
import datastore.RedisDatastore;
import datastore.RedisValue.StreamEntry;
import datastore.RedisValue.StreamId;
import resp.RespFormatter;

public class XReadCommand implements Command {

    private record StreamsCommandInput(String key, StreamId startExc) {}
    private record StreamOutput(String key, List<Map.Entry<StreamId, StreamEntry>> streamItems) {}

    private static final String DOLLAR = "$";

    private final RedisDatastore datastore;

    public XReadCommand(RedisDatastore datastore) {
        this.datastore = datastore;
    }

    @Override
    public CommandResult execute(List<String> args, ClientContext clientContext) {
        String subCommand = args.get(0);

        if (subCommand.equalsIgnoreCase("BLOCK")) {
            long timeoutMills = Long.parseLong(args.get(1));
            long deadlineMillis = timeoutMills == 0 ? Long.MAX_VALUE : System.currentTimeMillis() + timeoutMills;
            List<String> subCommmandArgs = args.subList(2, args.size());
            return processSubCommand(subCommmandArgs, true, deadlineMillis);
        }

        return processSubCommand(args, false, 0);
    }

    private CommandResult processSubCommand(List<String> subCommmandArgs, boolean isBlocking, long deadlineMillis) {
        String subCommand = subCommmandArgs.get(0);
        if (subCommand.equalsIgnoreCase("STREAMS")) {
            List<String> streamsArgs = subCommmandArgs.subList(1, subCommmandArgs.size());
            if (streamsArgs.size() < 2 || streamsArgs.size() % 2 != 0) {
                return new CommandResult.Immediate(RespFormatter.formatSimpleError("WRONGARGS"));
            }
            List<StreamsCommandInput> streamsCommandInputs = parseStreamSubCommandArgs(streamsArgs);
            List<StreamOutput> streamOutputs = executeStreams(streamsCommandInputs);

            if (!isBlocking) {
                return new CommandResult.Immediate(formatOutput(streamOutputs));
            }

            if (streamOutputs.isEmpty()) {
                return new CommandResult.Deferred(
                        streamsCommandInputs.stream().map(StreamsCommandInput::key).toList(),
                        deadlineMillis,
                        () -> {
                            List<StreamOutput> out = executeStreams(streamsCommandInputs);
                            return out.isEmpty() ? Optional.empty() : Optional.of(formatOutput(out));
                        });
            } else {
                return new CommandResult.Immediate(formatOutput(streamOutputs));
            }
        }
        return new CommandResult.Immediate(RespFormatter.formatSimpleError("Expected STREAMS"));
    }

    private List<StreamsCommandInput> parseStreamSubCommandArgs(List<String> streamsArgs) {
        int streamArgsSize = streamsArgs.size();
        List<StreamsCommandInput> streamsCommandInputs = new ArrayList<>();
        for (int i = 0; i < streamArgsSize / 2; i++) {
            String key = streamsArgs.get(i);
            String streamIdOrDollar = streamsArgs.get(i + streamArgsSize / 2);

            StreamId startExc = null;
            if (streamIdOrDollar.equalsIgnoreCase(DOLLAR)) {
                startExc = this.datastore.getLastStreamId(key);
            } else {
                startExc = parse(streamIdOrDollar, 0L);
            }
            streamsCommandInputs.add(new StreamsCommandInput(key, startExc));
        }
        return streamsCommandInputs;
    }

    private List<StreamOutput> executeStreams(List<StreamsCommandInput> streamsCommandInputs) {
        List<StreamOutput> streamOutputs = new ArrayList<>();
        for (StreamsCommandInput input : streamsCommandInputs) {
            StreamId end = new StreamId(Long.MAX_VALUE, Long.MAX_VALUE);
            List<Map.Entry<StreamId, StreamEntry>> items = datastore.getStreamInRange(input.key(), input.startExc(), false, end, true);

            if (!items.isEmpty()) {
                streamOutputs.add(new StreamOutput(input.key(), items));
            }
        }
        return streamOutputs;
    }

    private String formatOutput(List<StreamOutput> streamOutputs) {
        if (streamOutputs.isEmpty()) {
            return RespFormatter.NULL_ARRAY;
        }

        StringBuilder toReturn = new StringBuilder();
        toReturn.append(String.format("*%d%s", streamOutputs.size(), RespFormatter.TERMINATOR));
        for (StreamOutput streamOutput : streamOutputs) {
            String key = streamOutput.key();
            List<Map.Entry<StreamId, StreamEntry>> items = streamOutput.streamItems();

            toReturn.append(String.format("*%d%s", 2, RespFormatter.TERMINATOR));
            toReturn.append(RespFormatter.formatBulkString(key));
            toReturn.append(RespFormatter.formatStreamArray(items));
        }
        return toReturn.toString();
    }

    private StreamId parse(String arg, long defaultSeqNumber) {
        String[] parts = arg.split("-");
        if (parts.length == 1) {
            return new StreamId(Long.parseLong(parts[0]), defaultSeqNumber);
        } else {
            return new StreamId(Long.parseLong(parts[0]), Long.parseLong(parts[1]));
        }
    }

}
