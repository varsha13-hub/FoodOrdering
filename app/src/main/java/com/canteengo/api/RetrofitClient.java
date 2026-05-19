package com.canteengo.api;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Retrofit Client boilerplate for future live API integration.
 */
public class RetrofitClient {
    private static Retrofit retrofit = null;
    private static final String BASE_URL = "https://your-firebase-or-backend-url.com/";

    public static ApiService getApiService() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit.create(ApiService.class);
    }
}
