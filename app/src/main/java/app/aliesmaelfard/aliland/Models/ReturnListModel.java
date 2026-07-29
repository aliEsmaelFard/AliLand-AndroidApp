package app.aliesmaelfard.aliland.Models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ReturnListModel<T> {

    @SerializedName("success")
    private boolean success;

    @SerializedName("page")
    private int page;

    @SerializedName("pageSize")
    private int pageSize;

    @SerializedName("total")
    private int total;

    @SerializedName("items")
    private List<T> items;

    public boolean isSuccess() {
        return success;
    }

    public int getPage() {
        return page;
    }

    public int getPageSize() {
        return pageSize;
    }

    public int getTotal() {
        return total;
    }

    public List<T> getItems() {
        return items;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public void setItems(List<T> items) {
        this.items = items;
    }
}