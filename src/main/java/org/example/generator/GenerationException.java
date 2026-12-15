package org.example.generator;

public class GenerationException extends Exception {

    private final boolean fatal;

    // Невалидный объект
    public GenerationException(String errorMessage) {
        this(errorMessage, null, false);
    }

    public GenerationException(String errorMessage, Throwable cause) {
        this(errorMessage, cause, false);
    }

    public GenerationException(String errorMessage, boolean fatal) {
        this(errorMessage, null, fatal);
    }

    public GenerationException(String errorMessage, Throwable cause, boolean fatal) {
        super(errorMessage, cause);
        this.fatal = fatal;
    }

    public boolean isFatal() {
        return fatal;
    }

    public static GenerationException fatal(String errorMessage) {
        return new GenerationException(errorMessage, null, true);
    }

    public static GenerationException fatal(String errorMessage, Throwable cause) {
        return new GenerationException(errorMessage, cause, true);
    }
}