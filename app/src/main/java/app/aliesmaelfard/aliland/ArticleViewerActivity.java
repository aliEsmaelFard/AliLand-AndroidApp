package app.aliesmaelfard.aliland;

import android.os.Bundle;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import app.aliesmaelfard.aliland.Api.ApiService;
import app.aliesmaelfard.aliland.Api.RetrofitClient;
import app.aliesmaelfard.aliland.Models.ArticleModel;
import app.aliesmaelfard.aliland.Models.ReturnModel;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ArticleViewerActivity extends AppCompatActivity {

    private WebView webView;
    private ProgressBar progressBar;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_article_viewer);

        webView = findViewById(R.id.webView);
        progressBar = findViewById(R.id.progressBar);

        // WebView settings
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setLoadWithOverviewMode(true);
        webSettings.setUseWideViewPort(true);
        webSettings.setBuiltInZoomControls(false);
        webSettings.setDisplayZoomControls(false);

        webView.setWebViewClient(new WebViewClient());

        int articleId = getIntent().getIntExtra("articleid", -1);

        if (articleId == -1) {
            Toast.makeText(this, "Article not found", Toast.LENGTH_SHORT).show();
            //finish();
            return;
        }

        apiService = RetrofitClient.getApiService();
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

                    ReturnModel<ArticleModel> res = response.body();
                    ArticleModel article = res.getData(); // change if needed

                    if (article != null && article.getContent() != null) {
                        // Load HTML content
                        String html = article.getContent();

                        // Optional: add some basic styling
                        String styledHtml = "<html><head>" +
                                "<meta name='viewport' content='width=device-width, initial-scale=1.0'>" +
                                "<style>body{padding:16px; font-size:16px; line-height:1.6;} img{max-width:100%; height:auto;}</style>" +
                                "</head><body>" + html + "</body></html>";

                        webView.loadDataWithBaseURL(null, styledHtml, "text/html", "UTF-8", null);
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

    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}