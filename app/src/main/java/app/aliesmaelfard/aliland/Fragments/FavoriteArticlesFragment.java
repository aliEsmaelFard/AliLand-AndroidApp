package app.aliesmaelfard.aliland.Fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import app.aliesmaelfard.aliland.Api.ApiService;
import app.aliesmaelfard.aliland.Api.RetrofitClient;
import app.aliesmaelfard.aliland.ArticleViewerActivity;
import app.aliesmaelfard.aliland.Models.ArticleModel;
import app.aliesmaelfard.aliland.Models.ReturnModel;
import app.aliesmaelfard.aliland.R;
import app.aliesmaelfard.aliland.adapter.ArticleAdapter;
import app.aliesmaelfard.aliland.Utils.BookmarkManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FavoriteArticlesFragment extends Fragment {

    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private TextView tvEmpty;
    private ArticleAdapter adapter;
    private ApiService apiService;
    private BookmarkManager bookmarkManager;

    private List<Integer> allSavedIds = new ArrayList<>();
    private int page = 0;
    private final int pageSize = 10;
    private boolean isLoading = false;
    private boolean hasMore = true;

    public FavoriteArticlesFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_favorite_articles, container, false);

        recyclerView = view.findViewById(R.id.rvFavorites);
        progressBar = view.findViewById(R.id.progressBar);
        tvEmpty = view.findViewById(R.id.tvEmpty);

        apiService = RetrofitClient.getApiService();
        bookmarkManager = new BookmarkManager(requireContext());

        adapter = new ArticleAdapter();

        // Click listener
        adapter.setOnItemClickListener(item -> {
            Intent intent = new Intent(requireContext(), ArticleViewerActivity.class);
            intent.putExtra("articleid", item.getId());
            startActivity(intent);
        });

        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext());
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setHasFixedSize(true);
        recyclerView.setAdapter(adapter);

        // Infinite scroll
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                int lastVisible = layoutManager.findLastVisibleItemPosition();

                if (lastVisible >= adapter.getItemCount() - 3 && !isLoading && hasMore) {
                    page++;
                    fetchNextPage();
                }
            }
        });

        // First load
       // loadFavorites();

        return view;
    }

    private void loadFavorites() {
        isLoading = false;
        hasMore = true;
        page = 0;

        allSavedIds.clear();
        allSavedIds.addAll(bookmarkManager.getAll()); // already sorted (newest first)

        adapter.clear();

        if (allSavedIds.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            progressBar.setVisibility(View.GONE);
            return;
        }

        tvEmpty.setVisibility(View.GONE);
        fetchNextPage();
    }
    private void fetchNextPage() {
        if (isLoading || !hasMore) return;

        int fromIndex = page * pageSize;

        if (fromIndex >= allSavedIds.size()) {
            hasMore = false;
            return;
        }

        int toIndex = Math.min(fromIndex + pageSize, allSavedIds.size());

        // Important: create a new list (copy)
        List<Integer> pageIds = new ArrayList<>(allSavedIds.subList(fromIndex, toIndex));

        isLoading = true;
        progressBar.setVisibility(View.VISIBLE);

        fetchArticles(pageIds, 0, new ArrayList<>());
    }
    private void fetchArticles(List<Integer> ids, int index, List<ArticleModel> collected) {
        if (index >= ids.size()) {
            isLoading = false;
            progressBar.setVisibility(View.GONE);

            if (!collected.isEmpty()) {
                adapter.addItems(collected);
            } else {
                hasMore = false;
            }
            return;
        }

        int id = ids.get(index);

        apiService.getArticle(id).enqueue(new Callback<ReturnModel<ArticleModel>>() {
            @Override
            public void onResponse(Call<ReturnModel<ArticleModel>> call,
                                   Response<ReturnModel<ArticleModel>> response) {

                if (response.isSuccessful()
                        && response.body() != null
                        && response.body().getData() != null) {

                    ArticleModel article = response.body().getData();

                    // Prevent duplicate
                    boolean exists = false;
                    for (ArticleModel item : collected) {
                        if (item.getId() == article.getId()) {
                            exists = true;
                            break;
                        }
                    }

                    if (!exists) {
                        collected.add(article);
                    }
                }

                fetchArticles(ids, index + 1, collected);
            }

            @Override
            public void onFailure(Call<ReturnModel<ArticleModel>> call, Throwable t) {
                fetchArticles(ids, index + 1, collected);
            }
        });
    }
    @Override
    public void onResume() {
        super.onResume();
        // Only refresh if the fragment is visible
        if (isVisible()) {
            loadFavorites();
        }
    }
}