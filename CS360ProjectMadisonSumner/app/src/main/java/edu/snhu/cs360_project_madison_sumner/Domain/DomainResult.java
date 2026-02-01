package edu.snhu.cs360_project_madison_sumner.Domain;

public class DomainResult<T> {
    private boolean success;
    private String errorMessage;

    private T value;

    public DomainResult(boolean success, String errorMessage, T value) {
        this.success = success;
        this.errorMessage = errorMessage;
        this.value = value;
    }

    public boolean isSuccess() { return success; }

    public T getValue() {return value; }
    public String getErrorMessage() { return errorMessage; }

    // Convenience factory methods
    public static <T> DomainResult<T> success(T value) {
        return new DomainResult<>(true, null, value);
    }

    public static <T> DomainResult<T> failure(String errorMessage) {
        return new DomainResult<>(false, errorMessage, null);
    }
}
