package com.boss.analyticsacademy;

import com.boss.analyticsacademy.model.FreteRequestModel;
import com.boss.analyticsacademy.model.FreteResponseModel;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface FreteApi {

    @POST("calcularFreteCorreios")
    Call<FreteResponseModel> calcularFrete(@Body FreteRequestModel request);

}
