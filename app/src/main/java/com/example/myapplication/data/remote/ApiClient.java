package com.example.myapplication.data.remote;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Konfigurasi singleton Retrofit untuk komunikasi Web Service REST API.
 * Menggunakan alamat host lokal emulator {@code http://10.0.2.2:8080/} sebagai default.
 */
public final class ApiClient {

    public static final String BASE_URL = "http://10.0.2.2:8080/";

    private static volatile Retrofit retrofit;
    private static volatile ApiService apiService;

    private ApiClient() {
    }

    public static Retrofit getRetrofit() {
        if (retrofit == null) {
            synchronized (ApiClient.class) {
                if (retrofit == null) {
                    retrofit = new Retrofit.Builder()
                            .baseUrl(BASE_URL)
                            .addConverterFactory(GsonConverterFactory.create())
                            .build();
                }
            }
        }
        return retrofit;
    }

    public static ApiService getService() {
        if (apiService == null) {
            synchronized (ApiClient.class) {
                if (apiService == null) {
                    apiService = getRetrofit().create(ApiService.class);
                }
            }
        }
        return apiService;
    }
}
