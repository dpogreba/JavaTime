package com.javatime.model;
import com.javatime.R;
public enum BusynessLevel {
    LOW("~5 min", R.color.busyness_low),
    MODERATE("~15 min", R.color.busyness_moderate),
    HIGH("~25 min", R.color.busyness_high),
    VERY_HIGH("30+ min", R.color.busyness_very_high);
    public final String waitEstimate;
    public final int colorRes;
    BusynessLevel(String waitEstimate, int colorRes) {
        this.waitEstimate = waitEstimate; this.colorRes = colorRes;
    }
}
