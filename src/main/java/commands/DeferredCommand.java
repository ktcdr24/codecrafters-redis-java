package commands;

import java.util.Optional;

@FunctionalInterface
public interface DeferredCommand {
    
    Optional<String> tryExecute();

}
