package com.javatime.util;
import com.javatime.model.BusynessLevel;
import java.util.Calendar;
public class BusynessEstimator {
    public static BusynessLevel estimate(float rating) {
        Calendar cal = Calendar.getInstance();
        int hour = cal.get(Calendar.HOUR_OF_DAY), day = cal.get(Calendar.DAY_OF_WEEK);
        boolean isWeekend = (day==Calendar.SATURDAY||day==Calendar.SUNDAY);
        int score = base(hour,isWeekend);
        if (rating>=4.5f) score=Math.min(score+1,4);
        if (score<=1) return BusynessLevel.LOW;
        if (score==2) return BusynessLevel.MODERATE;
        if (score==3) return BusynessLevel.HIGH;
        return BusynessLevel.VERY_HIGH;
    }
    private static int base(int h, boolean w) {
        if (!w) {
            if(h>=7&&h<9) return 4; if(h>=9&&h<11) return 3;
            if(h>=11&&h<13) return 3; if(h>=13&&h<19) return 2;
        } else {
            if(h>=8&&h<11) return 3; if(h>=11&&h<14) return 4; if(h>=14&&h<17) return 2;
        }
        return 1;
    }
}
