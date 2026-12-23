package commands;

import java.util.List;

public sealed interface CommandResult {

    /**
     * Commands the return immediate response
     * Immediate
     * @param response
     */
    record Immediate(String response) implements  CommandResult {}

    /**
     * Commands the are blocked and will return response when avaiable within exipr mills
     * Deferred
     * @param keys
     * @param deadlineMillis
     */
    record Deferred(List<String> keys, long deadlineMillis, DeferredCommand command) implements CommandResult {

        public Deferred {
            keys = List.copyOf(keys);
        }

    }
    
}
