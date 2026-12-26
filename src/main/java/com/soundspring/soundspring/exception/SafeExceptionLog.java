package com.soundspring.soundspring.exception;

import org.slf4j.Logger;

public final class SafeExceptionLog {
    private SafeExceptionLog() { }

    public static void unexpected(Logger log, Throwable exception) {
        // No original messages, causes or suppressed exceptions: those may contain credentials or payloads.
        Throwable safe = new Throwable(exception.getClass().getName());
        safe.setStackTrace(exception.getStackTrace());
        log.error("Unexpected application failure", safe);
    }
}
