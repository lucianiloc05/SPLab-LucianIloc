package org.sp.redapple.command;

import org.springframework.stereotype.Component;

/**
 * Synchronous {@link CommandExecutor} running commands directly on the caller thread.
 */
@Component
public class SyncCommandExecutor implements CommandExecutor {

    @Override
    public <R> R execute(Command<R> command) {
        return command.execute();
    }
}
