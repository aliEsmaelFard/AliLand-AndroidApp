package app.aliesmaelfard.aliland.Fragments;


import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;


import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;


import java.util.List;


import app.aliesmaelfard.aliland.Api.AdUrlRetrofitClient;
import app.aliesmaelfard.aliland.Api.ApiService;
import app.aliesmaelfard.aliland.Api.RetrofitClient;
import app.aliesmaelfard.aliland.ArticleViewerActivity;
import app.aliesmaelfard.aliland.Models.AdUrlModel;
import app.aliesmaelfard.aliland.Models.ArticleModel;
import app.aliesmaelfard.aliland.Models.ReturnListModel;
import app.aliesmaelfard.aliland.R;
import app.aliesmaelfard.aliland.adapter.ArticleAdapter;


import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class ArticlesFragment extends Fragment {


    public EditText etSearch;
    public ImageView ivSearch;


    private RecyclerView recyclerView;
    private ProgressBar progressBar;


    private ArticleAdapter adapter;
    private ApiService apiService;


    private int page = 1;
    private final int pageSize = 10;


    private boolean isLoading = false;
    private boolean hasMore = true;


    private String currentQuery = "";

    private final Handler searchHandler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;

    private String addURl = "";

    public ArticlesFragment() {
        // Required empty public constructor
    }




    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }




    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {


        View view = inflater.inflate(
                R.layout.fragment_articles,
                container,
                false
        );


        etSearch = view.findViewById(R.id.etSearch);
        ivSearch = view.findViewById(R.id.ivSearch);


        recyclerView = view.findViewById(R.id.rvArticles);
        progressBar = view.findViewById(R.id.progressBar);



        apiService = RetrofitClient.getApiService();



        adapter = new ArticleAdapter();

        // Set click listener
        adapter.setOnItemClickListener(item -> {
            // Here you get the full ArticleModel of the clicked row

            // Example: Open detail screen
            Intent intent = new Intent(requireContext(), ArticleViewerActivity.class);
            intent.putExtra("articleid", item.getId());   // Make sure ArticleModel implements Serializable or Parcelable
            startActivity(intent);

            // Or just show title for test:
            // Toast.makeText(getContext(), item.getTitle(), Toast.LENGTH_SHORT).show();
        });

        recyclerView.setAdapter(adapter);


        LinearLayoutManager layoutManager =
                new LinearLayoutManager(getContext());


        recyclerView.setLayoutManager(layoutManager);

        recyclerView.setHasFixedSize(true);

        recyclerView.setAdapter(adapter);




        // First load
        loadArticles();




        // ==========================
        // Search box
        // ==========================


        etSearch.addTextChangedListener(new TextWatcher() {


            @Override
            public void beforeTextChanged(
                    CharSequence s,
                    int start,
                    int count,
                    int after) {

            }


            @Override
            public void onTextChanged(
                    CharSequence s,
                    int start,
                    int before,
                    int count) {


                if (s.length() > 0) {


                    ivSearch.setImageResource(
                            R.drawable.round_close_24
                    );


                } else {


                    ivSearch.setImageResource(
                            R.drawable.search_24px
                    );


                }

            }



            @Override
            public void afterTextChanged(Editable s) {

                String query = s.toString().trim();

                searchHandler.removeCallbacksAndMessages(null);

                searchRunnable = () -> {

                    if (query.isEmpty()) {

                        clearSearchResults();

                    } else {

                        performSearch(query);

                    }

                };

                searchHandler.postDelayed(searchRunnable, 600);

            }
        });






        ivSearch.setOnClickListener(v -> {


            if (etSearch.getText().length() > 0) {

                etSearch.setText("");

                clearSearchResults();


            } else {


                performSearch(
                        etSearch.getText().toString()
                );


            }


        });






        // ==========================
        // Infinite scrolling
        // ==========================


        recyclerView.addOnScrollListener(
                new RecyclerView.OnScrollListener() {


                    @Override
                    public void onScrolled(
                            @NonNull RecyclerView recyclerView,
                            int dx,
                            int dy) {


                        int lastVisible =
                                layoutManager.findLastVisibleItemPosition();



                        if (lastVisible >= adapter.getItemCount() - 3
                                && !isLoading
                                && hasMore) {


                            page++;

                            loadArticles();


                        }


                    }

                });


        launchAdWebView(view);



        return view;

    }



    private void launchAdWebView(View view) {

        getAdUrl(new OnAdUrlReceived() {

            @Override
            public void onReceived(String url) {

                WebView myWebView = view.findViewById(R.id.myWebView);

                WebSettings settings = myWebView.getSettings();
                settings.setJavaScriptEnabled(true);
                settings.setDomStorageEnabled(true);
                myWebView.setVerticalScrollBarEnabled(false);
                myWebView.setHorizontalScrollBarEnabled(false);
                myWebView.setOverScrollMode(View.OVER_SCROLL_NEVER);

                myWebView.setWebViewClient(new WebViewClient());
                myWebView.loadUrl("https://aliland.ir/alads");

                if (url == null || url.trim().length() <= 3)
                    return;

                myWebView.setOnTouchListener((v, event) -> {

                    if (event.getAction() == MotionEvent.ACTION_UP) {

                        Intent intent = new Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse(url)
                        );

                        startActivity(intent);

                        return true;
                    }

                    return false;
                });
            }
        });
    }

    private void getAdUrl(final OnAdUrlReceived listener) {

        AdUrlRetrofitClient.getApiService()
                .getAdUrl()
                .enqueue(new Callback<AdUrlModel>() {

                    @Override
                    public void onResponse(Call<AdUrlModel> call, Response<AdUrlModel> response) {

                        if (response.isSuccessful() && response.body() != null) {

                            String url = response.body().getLinkUrl();

                            listener.onReceived(url);

                        } else {

                            listener.onReceived(null);

                        }
                    }

                    @Override
                    public void onFailure(Call<AdUrlModel> call, Throwable t) {

                        Log.e("AD_URL", t.getMessage());

                        listener.onReceived(null);

                    }
                });
    }
    private void loadArticles() {


        isLoading = true;


        progressBar.setVisibility(View.VISIBLE);



        Call<ReturnListModel<ArticleModel>> call;



        if (currentQuery.isEmpty()) {


            call = apiService.getArticles(
                    page,
                    pageSize
            );


        } else {


            call = apiService.searchArticles(
                    currentQuery,
                    page,
                    pageSize
            );


        }






        call.enqueue(new Callback<ReturnListModel<ArticleModel>>() {

            @Override
            public void onResponse(
                    Call<ReturnListModel<ArticleModel>> call,
                    Response<ReturnListModel<ArticleModel>> response) {

                isLoading = false;

                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful()
                        && response.body() != null) {



                    List<ArticleModel> items =
                            response.body().getItems();



                    if (items == null || items.isEmpty()) {
                        if (page == 1 && !currentQuery.isEmpty()) {
                            Toast.makeText(getContext(), "نتیجه ای یافت نشد", Toast.LENGTH_SHORT).show();
                        }

                        hasMore = false;

                        return;

                    }

                    // Replace this part
                    if (page == 1) {
                        adapter.clear();
                    }

                    adapter.addItems(items);



                    if (adapter.getItemCount()
                            >= response.body().getTotal()) {


                        hasMore = false;

                    }



                }


            }




            @Override
            public void onFailure(
                    Call<ReturnListModel<ArticleModel>> call,
                    Throwable t) {


                isLoading = false;


                progressBar.setVisibility(View.GONE);


            }


        });


    }








    private void clearSearchResults() {

        if(currentQuery.isEmpty())
            return;

        currentQuery = "";

        page = 1;
        hasMore = true;

        adapter.clear();

        loadArticles();

    }






    private void performSearch(String query) {

        query = query.trim();

        if (query.equals(currentQuery))
            return;

        currentQuery = query;

        page = 1;
        hasMore = true;

        adapter.clear();

        loadArticles();

    }


    interface OnAdUrlReceived {
        void onReceived(String url);
    }
}