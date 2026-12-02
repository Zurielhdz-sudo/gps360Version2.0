
package uth.edu.mx.gps360version20.ws;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class WebApiAdapter {

    private static WebApiService API_SERVICE;

    private static final String BASE_URL =
            "https://zurielhernandezramir1790271621827.0230004.misitiohostgator.com/ws_app/ws/";

    public static WebApiService getApiService() {

        if (API_SERVICE == null) {

            HttpLoggingInterceptor logging =
                    new HttpLoggingInterceptor();

            logging.setLevel(
                    HttpLoggingInterceptor.Level.BODY
            );

            OkHttpClient httpClient =
                    new OkHttpClient.Builder()
                            .addInterceptor(logging)
                            .build();

            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(
                            GsonConverterFactory.create()
                    )
                    .client(httpClient)
                    .build();

            API_SERVICE =
                    retrofit.create(WebApiService.class);
        }

        return API_SERVICE;
    }
}

