package app.aliesmaelfard.aliland;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.appbar.MaterialToolbar;

import java.io.IOException;
import java.io.InputStream;

import app.aliesmaelfard.aliland.Api.ApiService;
import app.aliesmaelfard.aliland.Api.RetrofitClient;
import app.aliesmaelfard.aliland.Models.ArticleModel;
import app.aliesmaelfard.aliland.Models.ReturnModel;
import app.aliesmaelfard.aliland.Utils.BookmarkManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ArticleViewerActivity extends AppCompatActivity {

    private MaterialToolbar toolbar;
    private ImageView imgArticle;
    private TextView tvTitle, tvMeta;
    private WebView webView;
    private ProgressBar progressBar;
    private ApiService apiService;

    private ImageView ivFavorite;
    private BookmarkManager bookmarkManager;
    private int articleId = -1;
    private boolean isFavorite = false;

    private ImageView ivShare;

    private String ArticleUrl ;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_article_viewer);

        // Find views
        toolbar = findViewById(R.id.toolbar);
        imgArticle = findViewById(R.id.imgArticle);
        tvTitle = findViewById(R.id.tvTitle);
        tvMeta = findViewById(R.id.tvMeta);
        webView = findViewById(R.id.webView);
        progressBar = findViewById(R.id.progressBar);
        ivFavorite = findViewById(R.id.ivFavorite);
        ivShare = findViewById(R.id.ivShare);

        ivShare.setOnClickListener(v -> shareText());

        // Toolbar setup
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(null);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        // WebView settings
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setLoadWithOverviewMode(true);
        webSettings.setAllowFileAccess(true);
        webSettings.setAllowContentAccess(true);
        webSettings.setUseWideViewPort(true);
        webSettings.setBuiltInZoomControls(false);
        webSettings.setDisplayZoomControls(false);

        webView.setWebViewClient(new WebViewClient() {

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {

//                Intent intent = new Intent(
//                        Intent.ACTION_VIEW,
//                        request.getUrl()
//                );
//
//                view.getContext().startActivity(intent);

                return true; // Don't load it inside the WebView
            }

            @Override
            @SuppressWarnings("deprecation")
            public boolean shouldOverrideUrlLoading(WebView view, String url) {

//                Intent intent = new Intent(
//                        Intent.ACTION_VIEW,
//                        Uri.parse(url)
//                );
//
//                view.getContext().startActivity(intent);

                return true; // Don't load it inside the WebView
            }
        });

        // Get article id
        articleId = getIntent().getIntExtra("articleid", -1);
        if (articleId == -1) {
            Toast.makeText(this, "Article not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }



        bookmarkManager = new BookmarkManager(this);
        apiService = RetrofitClient.getApiService();

        // Favorite button
        updateFavoriteIcon();
        ivFavorite.setOnClickListener(v -> toggleFavorite());

        // Load article
        loadContent(articleId);
    }

    private void loadContent(int id) {
        progressBar.setVisibility(View.VISIBLE);

        apiService.getArticle(id).enqueue(new Callback<ReturnModel<ArticleModel>>() {
            @Override
            public void onResponse(Call<ReturnModel<ArticleModel>> call,
                                   Response<ReturnModel<ArticleModel>> response) {

                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    ArticleModel article = response.body().getData();

                    if (article != null) {

                        ArticleUrl = article.getUrl();

                                // Title
                        tvTitle.setText(article.getTitle());

                        // Meta (author + date)
                        String meta = "";
                        if (article.getAuthor() != null) meta += article.getAuthor();
                        if (article.getDate() != null) {
                            if (!meta.isEmpty()) meta += "  •  ";
                            meta += article.getDate();
                        }
                        tvMeta.setText(meta);

                        // Image
                        Glide.with(ArticleViewerActivity.this)
                                .load(article.getImage())
                                .centerCrop()
                                .placeholder(R.drawable.ic_launcher_foreground)
                                .into(imgArticle);

                        // Content
                        if (article.getContent() != null) {
                            loadHtmlContent(article.getContent());
                        }
                    }
                } else {
                    Toast.makeText(ArticleViewerActivity.this, "Failed to load", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ReturnModel<ArticleModel>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(ArticleViewerActivity.this, "Error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadHtmlContent(String html) {


        // Clean fixed sizes
        html = html.replaceAll("(?i)(width|height)=\"[0-9]+\"", "");
        html = html.replaceAll("(?i)style=\"[^\"]*(width|height):[^;\"]+;?[^\"]*\"", "");

        try {
            String[] files = getApplicationContext()
                    .getAssets()
                    .list("");

            for (String file : files) {
                Log.d("MY_ASSETS", file);
            }

            InputStream is = getApplicationContext()
                    .getAssets()
                    .open("font/iranyekennum.ttf");

            Log.d("FONT_TEST", "FOUND");
            is.close();

        } catch (Exception e) {
            Log.e("FONT_TEST", "FAILED", e);
        }


        String styledHtml =
                "<!DOCTYPE html>" +
                        "<html dir='rtl'>" +
                        "<head>" +
                        "<meta charset='utf-8'>" +
                        "<meta name='viewport' content='width=device-width, initial-scale=1'>" +
                        "<style>" +

                        "@font-face{" +
                        "font-family:'IranYekan';" +
                        "src:url('font/iranyekan.ttf') format('truetype');" +
                        "}" +

                        "*{" +
                        "font-family:'IranYekan',sans-serif !important;" +
                        "}" +

                        "html,body{" +
                        "margin:0;" +
                        "padding:10px;" +
                        "background:#121212;" +
                        "color:#E6E6E6;" +
                        "font-size:17px;" +
                        "line-height:2;" +
                        "direction:rtl;" +
                        "text-align:justify;" +
                        "}" +

                        "a{" +
                        "color:inherit;" +
                        "text-decoration:none;" +
                        "background:transparent;" +
                        "-webkit-tap-highlight-color:transparent;" +
                        "}" +

                        "a:active," +
                        "a:focus," +
                        "a:visited{" +
                        "color:inherit;" +
                        "text-decoration:none;" +
                        "background:transparent;" +
                        "outline:none;" +
                        "}" +

                        "img{" +
                        "max-width:100%;" +
                        "height:auto;" +
                        "display:block;" +
                        "margin:20px auto;" +
                        "}" +

                        "</style>" +
                        "</head>" +
                        "<body>" +
                        html +
                        "</body>" +
                        "</html>";


        webView.loadDataWithBaseURL(
                "file:///android_asset/",
                styledHtml,
                "text/html",
                "UTF-8",
                null
        );
    }

    private void updateFavoriteIcon() {
        if (articleId == -1) return;

        isFavorite = bookmarkManager.isSaved(articleId);

        if (isFavorite) {
            ivFavorite.setImageResource(R.drawable.baseline_favorite_24);
        } else {
            ivFavorite.setImageResource(R.drawable.outline_favorite_24);
        }
    }

    private void toggleFavorite() {
        if (articleId == -1) return;

        if (isFavorite) {
            bookmarkManager.remove(articleId);
            isFavorite = false;
            ivFavorite.setImageResource(R.drawable.outline_favorite_24);
            Toast.makeText(this, "از ذخیره شده ها حذف شد", Toast.LENGTH_SHORT).show();
        } else {
            bookmarkManager.save(articleId);
            isFavorite = true;
            ivFavorite.setImageResource(R.drawable.baseline_favorite_24);
            Toast.makeText(this, "به ذخیره شده ها اضافه شد", Toast.LENGTH_SHORT).show();
        }
    }

    private void shareText() {


        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, ArticleUrl);

        startActivity(Intent.createChooser(intent, "Share via"));
    }
    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}