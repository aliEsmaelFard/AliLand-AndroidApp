package app.aliesmaelfard.aliland.Models;

import com.google.gson.annotations.SerializedName;

public class AdUrlModel {

    @SerializedName("linkUrl")
    private String linkUrl;

    public String getLinkUrl() {
        return linkUrl;
    }
}