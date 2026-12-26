package commands;

import java.util.ArrayList;
import java.util.List;

import resp.RespFormatter;
import resp.RespValue.RespArray;
import resp.RespValue.RespSimpleError;

public class ExecCommand implements Command {

    @Override
    public CommandResult execute(List<String> args) {
        throw new UnsupportedOperationException("Unimplemented method 'execute'");
    }

    @Override
    public CommandResult execute(List<String> args, ClientContext context) {
        if (!context.client().hasActiveTransaction()) {
            return new CommandResult.Immediate(new RespSimpleError("ERR EXEC without MULTI").format());    
        }

        List<CommandResult> results = context.client().executeTransaction(); 
        List<String> respFormattedResults = new ArrayList<>();
        for (CommandResult result : results) {
            respFormattedResults.add(
                switch (result) {
                    case CommandResult.Immediate immediate -> immediate.response();
                    case CommandResult.Deferred _ -> RespFormatter.NULL_ARRAY;
                }
            );
        }
        return new CommandResult.Immediate(new RespArray(respFormattedResults).format());
    }

}
