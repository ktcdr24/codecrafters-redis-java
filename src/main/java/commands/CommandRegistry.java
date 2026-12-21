package commands;

import java.util.HashMap;
import java.util.Map;

public class CommandRegistry {
    
    final Map<String, Command> registry;

    public CommandRegistry() {
        registry = new HashMap<>();
    }

    public void register(String name, Command command) {
        registry.put(name, command);
    }

    public Command get(String name) {
        return registry.get(name);
    }

}
