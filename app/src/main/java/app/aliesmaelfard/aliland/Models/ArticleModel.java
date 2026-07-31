package app.aliesmaelfard.aliland.Models;

import com.google.gson.annotations.SerializedName;

public class ArticleModel {

    @SerializedName("id")
    private int id;

    @SerializedName("title")
    private String title;

    @SerializedName("excerpt")
    private String excerpt;

    @SerializedName("image")
    private String image;

    @SerializedName("date")
    private String date;

    @SerializedName("author")
    private String author;

    @SerializedName("category")
    private String category;

    @SerializedName("content")
    private String content;

    @SerializedName("url")
    private String url;
    public ArticleModel() {
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getExcerpt() {
        return excerpt;
    }

    public String getImage() {
        return image;
    }

    public String getDate() {
        return date;
    }

    public String getAuthor() {
        return author;
    }

    public String getCategory() {
        return category;
    }
    public String getContent() {
        return content;
    }
    public String getUrl() {
        return url;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setExcerpt(String excerpt) {
        this.excerpt = excerpt;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public void setCategory(String category) {
        this.category = category;
    }
    public void setContent(String content) {
        this.content = content;
    }
    public void setUrl(String url) {
        this.url = url;
    }
}