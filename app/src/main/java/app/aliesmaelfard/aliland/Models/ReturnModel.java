package app.aliesmaelfard.aliland.Models;

import com.google.gson.annotations.SerializedName;

public class ReturnModel<T> {

    @SerializedName("success")
    private boolean success;

    @SerializedName("data")
    private T data;

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}