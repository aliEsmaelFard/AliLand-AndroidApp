package app.aliesmaelfard.aliland.Api;




import app.aliesmaelfard.aliland.Models.ArticleModel;
import app.aliesmaelfard.aliland.Models.ReturnListModel;
import app.aliesmaelfard.aliland.Models.ReturnModel;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    // Get Articles
    @GET("articles")
    Call<ReturnListModel<ArticleModel>> getArticles(
            @Query("page") int page,
            @Query("pageSize") int pageSize
    );

    // Search Articles
    @GET("articles")
    Call<ReturnListModel<ArticleModel>> searchArticles(
            @Query("q") String query,
            @Query("page") int page,
            @Query("pageSize") int pageSize
    );

    // Get Single Article
    @GET("articles/{id}")
    Call<ReturnModel<ArticleModel>> getArticle(
            @Path("id") int id
    );

}