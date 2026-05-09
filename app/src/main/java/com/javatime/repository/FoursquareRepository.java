package com.javatime.repository;
import com.javatime.api.FoursquareService;
import com.javatime.model.CoffeeShop;
import com.javatime.model.FoursquarePlaceResult;
import com.javatime.util.BusynessEstimator;
import com.mapbox.geojson.Point;
import java.util.*;
import retrofit2.*;
import retrofit2.converter.gson.GsonConverterFactory;
public class FoursquareRepository {
    private static final String BASE_URL = "https://api.foursquare.com/v3/";
    private final FoursquareService service;
    private final String apiKey;
    public interface ShopsCallback { void onSuccess(List<CoffeeShop> shops); void onFailure(Exception e); }
    public FoursquareRepository(String apiKey) {
        this.apiKey = apiKey;
        this.service = new Retrofit.Builder().baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create()).build().create(FoursquareService.class);
    }
    public void fetchNearbyCoffeeShops(double lat, double lng, ShopsCallback callback) {
        service.searchNearby(apiKey, lat+","+lng, "13032", 1500, 20, "fsq_id,name,geocodes,rating,location")
                .enqueue(new Callback<FoursquarePlaceResult>() {
                    @Override public void onResponse(Call<FoursquarePlaceResult> call, Response<FoursquarePlaceResult> r) {
                        if (!r.isSuccessful() || r.body() == null) { callback.onFailure(new Exception("Error: "+r.code())); return; }
                        List<CoffeeShop> shops = new ArrayList<>();
                        for (FoursquarePlaceResult.Place p : r.body().results) { CoffeeShop s = map(p); if (s != null) shops.add(s); }
                        callback.onSuccess(shops);
                    }
                    @Override public void onFailure(Call<FoursquarePlaceResult> call, Throwable t) { callback.onFailure(new Exception(t)); }
                });
    }
    private CoffeeShop map(FoursquarePlaceResult.Place p) {
        if (p.geocodes == null || p.geocodes.main == null || p.name == null) return null;
        float rating = p.rating != null ? p.rating.floatValue() : 0f;
        String addr = p.location != null ? p.location.formattedAddress : "";
        return new CoffeeShop(p.id, p.name, addr, Point.fromLngLat(p.geocodes.main.longitude, p.geocodes.main.latitude), rating, BusynessEstimator.estimate(rating));
    }
}
