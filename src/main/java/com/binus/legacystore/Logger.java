package com.binus.legacystore;

/**
 * Lightweight console logger decoupled from BaseNotifier to eliminate the Refused Bequest
 * and Liskov Substitution Principle violation present in the legacy hierarchy.
 */
public class Logger {

    public static final int LEVEL_DEBUG = 0;
    public static final int LEVEL_INFO = 1;
    public static final int LEVEL_WARN = 2;
    public static final int LEVEL_ERROR = 3;

    private final String prefix;

    /** Creates a logger with the default {@code [LOG]} prefix. */
    public Logger() {
        this("[LOG]");
    }

    /** Creates a logger tagged with a subsystem prefix for easier debugging. */
    public Logger(String prefix) {
        this.prefix = prefix;
    }

    /** Writes an informational message prefixed with this logger's tag. */
    public void log(String message) {
        System.out.println(prefix + " " + message);
    }

    /** Writes a message annotated with a numeric severity level. */
    public void logWithLevel(int level, String message) {
        System.out.println(prefix + "[L" + level + "] " + message);
    }

    /** Logs a debug-level message. */
    public void debug(String message) {
        logWithLevel(LEVEL_DEBUG, message);
    }

    /** Logs a warning-level message. */
    public void warn(String message) {
        logWithLevel(LEVEL_WARN, message);
    }

    /** Logs an error-level message. */
    public void error(String message) {
        logWithLevel(LEVEL_ERROR, message);
    }
}
