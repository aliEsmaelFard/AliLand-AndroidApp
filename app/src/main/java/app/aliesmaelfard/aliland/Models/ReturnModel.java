package app.aliesmaelfard.aliland.Models;

public class ReturnModel<T> {

    private T item;
    private String message;
    private boolean success;

    public ReturnModel() {
    }

    public T getItem() {
        return item;
    }

    public void setItem(T item) {
        this.item = item;
    }

    public String getMessage() {
        return message;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }
}