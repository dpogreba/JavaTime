package com.javatime.model;
import com.google.gson.annotations.SerializedName;
import java.util.List;
public class BestTimeForecastResponse {
    @SerializedName("analysis") public List<DayAnalysis> analysis;
    @SerializedName("status") public String status;
    public static class DayAnalysis {
        @SerializedName("day_info") public DayInfo dayInfo;
        @SerializedName("day_raw") public List<HourData> dayRaw;
        public static class DayInfo { @SerializedName("day_int") public int dayInt; }
        public static class HourData {
            @SerializedName("hour") public int hour;
            @SerializedName("intensity_nr") public int intensityNr;
        }
    }
}
