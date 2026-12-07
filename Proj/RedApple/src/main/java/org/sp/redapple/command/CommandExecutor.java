package org.sp.redapple.command;

/**
 * Invoker contract for executing {@link Command} instances.
 */
public interface CommandExecutor {

    <R> R execute(Command<R> command);
}
