package com.boss.analyticsacademy.utils;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    private static volatile Retrofit retrofit;

    //private static final String BASE_URL = "https://us-central1-analyticsacademy-53039e0f.cloudfunctions.net/";
    private static final String BASE_URL = "https://us-central1-analyticsacademy-53039e0f.cloudfunctions.net/calcularFreteCorreios";

    // IMPORTANTE: terminar com /

    public static Retrofit getInstance() {

        if (retrofit == null) {

            synchronized (RetrofitClient.class) {
                if (retrofit == null) {

                    // Interceptor de log (DEBUG)
                    HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
                    logging.setLevel(HttpLoggingInterceptor.Level.BODY);

                    OkHttpClient client = new OkHttpClient.Builder()
                            .connectTimeout(15, TimeUnit.SECONDS)
                            .readTimeout(15, TimeUnit.SECONDS)
                            .writeTimeout(15, TimeUnit.SECONDS)
                            .addInterceptor(logging)
                            .build();

                    retrofit = new Retrofit.Builder()
                            .baseUrl(BASE_URL)
                            .client(client)
                            .addConverterFactory(GsonConverterFactory.create())
                            .build();
                }
            }
        }
        return retrofit;
    }
}
