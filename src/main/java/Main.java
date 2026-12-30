import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import channel.ChannelManager;
import client.ClientHandler;
import commands.CommandNotifier;
import commands.CommandRegistry;
import commands.common.TypeCommand;
import commands.list.BLPopCommand;
import commands.list.LLenCommand;
import commands.list.LPopCommand;
import commands.list.LPushCommand;
import commands.list.LRangeCommand;
import commands.list.RPushCommand;
import commands.primitive.GetCommand;
import commands.primitive.IncrCommand;
import commands.primitive.SetCommand;
import commands.probe.EchoCommand;
import commands.probe.PingCommand;
import commands.replication.InfoCommand;
import commands.replication.PSyncCommand;
import commands.replication.ReplconfCommand;
import commands.streams.XAddCommand;
import commands.streams.XRangeCommand;
import commands.streams.XReadCommand;
import commands.subscriptions.PublishCommand;
import commands.subscriptions.SubscribeCommand;
import commands.subscriptions.UnsubscribeCommand;
import commands.transaction.DiscardCommand;
import commands.transaction.ExecCommand;
import commands.transaction.MultiCommand;
import commands.transaction.UnwatchCommand;
import commands.transaction.WatchCommand;
import datastore.RedisDatastore;
import redis.RedisInstanceProperties;
import redis.RedisInstanceType;
import resp.RespFormatter;

public class Main {

    private static final int DEFAULT_PORT = 6379;
    private static final String ARG_PORT = "port";
    private static final String ARG_REPLICA_OF = "replicaof";
    private static final Map<String, String> ARGS_MAP = Map.of("--port", ARG_PORT, "--replicaof", ARG_REPLICA_OF);
    

    public static void main(String[] args) {

        // You can use print statements as follows for debugging, they'll be visible
        // when running tests.
        System.out.println("Logs from your program will appear here!");

        Map<String, String> parsedArgs = parseArgs(args);
        int serverPort = Integer.parseInt(parsedArgs.getOrDefault(ARG_PORT, Integer.toString(DEFAULT_PORT)));

        RedisDatastore datastore = new RedisDatastore();
        RedisInstanceProperties properties = null;
        if (parsedArgs.containsKey(ARG_REPLICA_OF)) {
            properties = RedisInstanceProperties.initializeReplica(parsedArgs.get(ARG_REPLICA_OF));
        } else {
            properties = RedisInstanceProperties.initializePrimary();
        }

        CommandRegistry commandRegistry = new CommandRegistry();
        commandRegistry.register("PING", new PingCommand());
        commandRegistry.register("ECHO", new EchoCommand());
        commandRegistry.register("SET", new SetCommand(datastore));
        commandRegistry.register("GET", new GetCommand(datastore));
        commandRegistry.register("RPUSH", new RPushCommand(datastore));
        commandRegistry.register("LPUSH", new LPushCommand(datastore));
        commandRegistry.register("LRANGE", new LRangeCommand(datastore));
        commandRegistry.register("LLEN", new LLenCommand(datastore));
        commandRegistry.register("LPOP", new LPopCommand(datastore));
        commandRegistry.register("BLPOP", new BLPopCommand(datastore));
        commandRegistry.register("TYPE", new TypeCommand(datastore));
        commandRegistry.register("XADD", new XAddCommand(datastore));
        commandRegistry.register("XRANGE", new XRangeCommand(datastore));
        commandRegistry.register("XREAD", new XReadCommand(datastore));
        commandRegistry.register("INCR", new IncrCommand(datastore));
        commandRegistry.register("MULTI", new MultiCommand());
        commandRegistry.register("EXEC", new ExecCommand());
        commandRegistry.register("DISCARD", new DiscardCommand());
        commandRegistry.register("WATCH", new WatchCommand(datastore));
        commandRegistry.register("UNWATCH", new UnwatchCommand());
        commandRegistry.register("SUBSCRIBE", new SubscribeCommand());
        commandRegistry.register("UNSUBSCRIBE", new UnsubscribeCommand());
        commandRegistry.register("PUBLISH", new PublishCommand());
        commandRegistry.register("INFO", new InfoCommand(properties));
        commandRegistry.register("REPLCONF", new ReplconfCommand());
        commandRegistry.register("PSYNC", new PSyncCommand(properties));

        CommandNotifier notifier = new CommandNotifier();
        ChannelManager channelManager = new ChannelManager();
        Socket primaryHostSocket = null;

        try {
            Selector selector = Selector.open();
            ServerSocketChannel server = ServerSocketChannel.open();
            // First argument will always be port. "./your_program.sh --port <PORT>"
            
            server.bind(new InetSocketAddress(serverPort));
            server.configureBlocking(false);
            server.register(selector, SelectionKey.OP_ACCEPT);

            if (properties.instanceType() == RedisInstanceType.REPLICA) {
                primaryHostSocket = new Socket(properties.primaryRedisInstanceHost(), properties.primaryRedisInstancePort());
                performHandshake(primaryHostSocket, serverPort);
            }

            while (true) {
                selector.select(200);

                notifier.processTimeouts();
                notifier.processAllResults();

                var itertor = selector.selectedKeys().iterator();

                while (itertor.hasNext()) {
                    SelectionKey key = itertor.next();
                    itertor.remove();

                    if (key.isAcceptable()) {
                        acceptClient(server, selector, commandRegistry, notifier, datastore, channelManager);
                    }
                    
                    if (key.isReadable()) {
                        ClientHandler handler = (ClientHandler) key.attachment();
                        handler.handleClient();
                        notifier.processAllResults();
                    }
                }
            }

        } catch (IOException e) {
            System.out.println("IOException: " + e.getMessage());
        }
    }

    static void acceptClient(ServerSocketChannel server, Selector selector, 
        CommandRegistry commandRegistry, CommandNotifier notifier, RedisDatastore datastore, 
        ChannelManager channelManager
    ) throws IOException {
        SocketChannel client = server.accept();

        if (client != null) {
            client.configureBlocking(false);
            client.register(selector, SelectionKey.OP_READ, new ClientHandler(client, commandRegistry, notifier, datastore, channelManager));
        }
    }

    private static Map<String, String> parseArgs(String[] args) {
        Map<String, String> parsedArgs = new HashMap<>();
        for (int i=0; i<args.length; i+=2) {
            String key = args[i];
            String value = args[i+1];
            if (ARGS_MAP.containsKey(key)) {
                parsedArgs.put(ARGS_MAP.get(key), value);
            }
        }
        return parsedArgs;
    }

    private static void performHandshake(Socket primaryHostSocket, int serverPort) throws IOException {
        System.out.println(String.format(">> Start Handshake with {}", primaryHostSocket.getInetAddress().getHostAddress()));
        BufferedReader reader = new BufferedReader(new InputStreamReader(primaryHostSocket.getInputStream()));

        sendAndExpect(primaryHostSocket, reader, "PING");
        sendAndExpect(primaryHostSocket, reader, "REPLCONF", "listening-port", Integer.toString(serverPort));
        sendAndExpect(primaryHostSocket, reader, "REPLCONF", "capa", "psync2");
        sendAndExpect(primaryHostSocket, reader, "PSYNC", "?", "-1");

        System.out.println(">> End Handshake");
    }

    private static void sendAndExpect(Socket primary, BufferedReader primaryReader, String... commands) throws IOException {
        String command = RespFormatter.formatArray(List.of(commands));

        System.out.println(String.format(">> Sending command: {}", List.of(commands)));
        primary.getOutputStream().write(command.getBytes(StandardCharsets.UTF_8));
        String reply = primaryReader.readLine();
        System.out.println(String.format(">> Got reply: {}", reply));
    }

}
