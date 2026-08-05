package app.aliesmaelfard.aliland.Api;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class AdUrlRetrofitClient {

    private static Retrofit retrofit;

    private static final String BASE_URL = "https://aliland.ir/";

    public static AdUrlApiService getApiService() {

        if (retrofit == null) {

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();

        }

        return retrofit.create(AdUrlApiService.class);
    }
}