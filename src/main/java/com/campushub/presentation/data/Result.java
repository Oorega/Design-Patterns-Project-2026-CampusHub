package com.campushub.presentation.data;

/** Outcome of a data operation: either a value or a user-readable error message. */
public record Result<T>(T value, String error) {

    public static <T> Result<T> ok(T value) {
        return new Result<>(value, null);
    }

    public static <T> Result<T> fail(String message) {
        return new Result<>(null, message);
    }

    public boolean isOk() {
        return error == null;
    }
}
