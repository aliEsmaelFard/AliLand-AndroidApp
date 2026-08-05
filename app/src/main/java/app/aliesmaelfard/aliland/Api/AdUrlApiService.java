package app.aliesmaelfard.aliland.Api;

import app.aliesmaelfard.aliland.Models.AdUrlModel;
import retrofit2.Call;
import retrofit2.http.GET;

public interface AdUrlApiService {

    @GET("config.json")
    Call<AdUrlModel> getAdUrl();

}