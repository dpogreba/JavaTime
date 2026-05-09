package com.javatime.repository;
import com.javatime.api.BestTimeService;
import com.javatime.model.BestTimeForecastResponse;
import com.javatime.model.BusynessLevel;
import java.util.*;
import retrofit2.*;
import retrofit2.converter.gson.GsonConverterFactory;
public class BestTimeRepository {
    private static final String BASE_URL = "https://besttime.app/api/v1/";
    private final Map<String, BusynessLevel> cache = new HashMap<>();
    private final BestTimeService service;
    private final String apiKey;
    public interface BusynessCallback { void onResult(BusynessLevel level); }
    public BestTimeRepository(String apiKey) {
        this.apiKey = apiKey;
        this.service = new Retrofit.Builder().baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create()).build().create(BestTimeService.class);
    }
    public void fetchBusyness(String name, String addr, BusynessCallback cb) {
        String key = name+"|"+addr;
        if (cache.containsKey(key)) { cb.onResult(cache.get(key)); return; }
        service.createForecast(apiKey, name, addr).enqueue(new Callback<BestTimeForecastResponse>() {
            @Override public void onResponse(Call<BestTimeForecastResponse> c, Response<BestTimeForecastResponse> r) {
                if (!r.isSuccessful() || r.body() == null || !"OK".equals(r.body().status)) { cb.onResult(null); return; }
                BusynessLevel l = parse(r.body()); cache.put(key, l); cb.onResult(l);
            }
            @Override public void onFailure(Call<BestTimeForecastResponse> c, Throwable t) { cb.onResult(null); }
        });
    }
    private BusynessLevel parse(BestTimeForecastResponse body) {
        Calendar cal = Calendar.getInstance();
        int cd = cal.get(Calendar.DAY_OF_WEEK);
        int btd = (cd == Calendar.SUNDAY) ? 6 : (cd - Calendar.MONDAY);
        int h = cal.get(Calendar.HOUR_OF_DAY);
        if (body.analysis == null) return BusynessLevel.LOW;
        for (BestTimeForecastResponse.DayAnalysis day : body.analysis) {
            if (day.dayInfo == null || day.dayInfo.dayInt != btd || day.dayRaw == null) continue;
            BestTimeForecastResponse.DayAnalysis.HourData best = null; int bd = Integer.MAX_VALUE;
            for (BestTimeForecastResponse.DayAnalysis.HourData x : day.dayRaw) { int d=Math.abs(x.hour-h); if(d<bd){bd=d;best=x;} }
            if (best != null) return toLevel(best.intensityNr);
        }
        return BusynessLevel.LOW;
    }
    private BusynessLevel toLevel(int i) {
        if (i<=0) return BusynessLevel.LOW; if (i<=2) return BusynessLevel.MODERATE;
        if (i==3) return BusynessLevel.HIGH; return BusynessLevel.VERY_HIGH;
    }
}
