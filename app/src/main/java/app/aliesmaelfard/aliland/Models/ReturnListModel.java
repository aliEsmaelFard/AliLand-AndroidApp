package app.aliesmaelfard.aliland.Models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

/**
 * A generic wrapper for list responses from the API.
 * 
 * Improvements:
 * 1. Fields can be made final to promote immutability (Gson uses reflection).
 * 2. Added a helper method to check if more items are available.
 */
public class ReturnListModel<T> {

    @SerializedName("success")
    private final boolean success;

    @SerializedName("page")
    private final int page;

    @SerializedName("pageSize")
    private final int pageSize;

    @SerializedName("total")
    private final int total;

    @SerializedName("items")
    private final List<T> items;

    public ReturnListModel(boolean success, int page, int pageSize, int total, List<T> items) {
        this.success = success;
        this.page = page;
        this.pageSize = pageSize;
        this.total = total;
        this.items = items;
    }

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

    /**
     * Helper to check if there are more pages to load.
     */
    public boolean hasMore() {
        return items != null && (page * pageSize) < total;
    }
}