package com.javatime.model;
import com.mapbox.geojson.Point;
public class CoffeeShop {
    public final String id, name, address;
    public final Point location;
    public final float rating;
    public final BusynessLevel busynessLevel;
    public CoffeeShop(String id, String name, String address, Point location, float rating, BusynessLevel busynessLevel) {
        this.id = id; this.name = name; this.address = address;
        this.location = location; this.rating = rating; this.busynessLevel = busynessLevel;
    }
}
