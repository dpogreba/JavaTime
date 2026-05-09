package com.javatime.api;
import com.javatime.model.FoursquarePlaceResult;
import retrofit2.Call;
import retrofit2.http.*;
public interface FoursquareService {
    @GET("places/search")
    Call<FoursquarePlaceResult> searchNearby(
            @Header("Authorization") String apiKey, @Query("ll") String latLng,
            @Query("categories") String categories, @Query("radius") int radius,
            @Query("limit") int limit, @Query("fields") String fields);
}
