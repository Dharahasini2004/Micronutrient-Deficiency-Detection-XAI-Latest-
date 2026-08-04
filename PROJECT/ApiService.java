package com.example.rose;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;

public interface ApiService {
    @Multipart
    @POST("/predict")
    Call<PredictionResponse> uploadImage(
            @Part MultipartBody.Part file,
            @Part("soil_type") RequestBody soilType,
            @Part("language") RequestBody language
    );
}