package com.javatime.api;
import com.javatime.model.BestTimeForecastResponse;
import retrofit2.Call;
import retrofit2.http.*;
public interface BestTimeService {
    @POST("forecasts") @FormUrlEncoded
    Call<BestTimeForecastResponse> createForecast(
            @Field("api_key_private") String apiKey,
            @Field("venue_name") String venueName,
            @Field("venue_address") String venueAddress);
}
