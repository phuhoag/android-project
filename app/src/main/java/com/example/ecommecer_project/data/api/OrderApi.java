package com.example.ecommecer_project.data.api;

import com.example.ecommecer_project.model.OrderEmailRequest;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface OrderApi {
    
    @POST("api/orders/send-email")
    Call<Void> sendOrderEmail(@Body OrderEmailRequest request);
}
