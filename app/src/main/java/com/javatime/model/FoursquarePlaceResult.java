package com.javatime.model;
import com.google.gson.annotations.SerializedName;
import java.util.List;
public class FoursquarePlaceResult {
    @SerializedName("results") public List<Place> results;
    public static class Place {
        @SerializedName("fsq_id") public String id;
        @SerializedName("name") public String name;
        @SerializedName("geocodes") public Geocodes geocodes;
        @SerializedName("rating") public Double rating;
        @SerializedName("location") public Location location;
        public static class Geocodes {
            @SerializedName("main") public Coords main;
            public static class Coords {
                @SerializedName("latitude") public double latitude;
                @SerializedName("longitude") public double longitude;
            }
        }
        public static class Location {
            @SerializedName("formatted_address") public String formattedAddress;
        }
    }
}
