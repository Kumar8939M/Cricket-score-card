package com.cricket.scorer.network;

import android.content.Context;
import com.cricket.scorer.utils.SessionManager;
import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {
    // For Emulator use 10.0.2.2, for real device use your machine's IP address
    private static final String BASE_URL = "http://10.0.2.2:8080/api/"; 
    private static Retrofit retrofit;

    public static Retrofit getRetrofitClient(Context context) {
        if (retrofit == null) {
            SessionManager sessionManager = new SessionManager(context);
            AuthInterceptor authInterceptor = new AuthInterceptor(sessionManager);

            OkHttpClient okHttpClient = new OkHttpClient.Builder()
                    .addInterceptor(authInterceptor)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(okHttpClient)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }

    public static ApiService getApiService(Context context) {
        return getRetrofitClient(context).create(ApiService.class);
    }
}
