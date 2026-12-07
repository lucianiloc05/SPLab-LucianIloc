package org.sp.redapple.command;

/**
 * Command contract encapsulating a single application request or action.
 */
@FunctionalInterface
public interface Command<R> {

    R execute();
}
