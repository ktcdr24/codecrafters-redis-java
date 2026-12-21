package commands;

import java.util.List;

import datastore.SimpleCache;

public class SetCommand implements Command {

    @Override
    public String execute(List<String> args) {
        SimpleCache.getInstance().set(args.get(0), args.get(1));
        // SET command returns a simple string
        return "+OK\r\n";
    }
    
}
