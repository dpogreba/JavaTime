package com.javatime;
import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import com.google.android.gms.location.*;
import com.javatime.databinding.ActivityMainBinding;
import com.javatime.model.*;
import com.javatime.repository.FoursquareRepository;
import com.javatime.ui.CoffeeShopBottomSheet;
import com.mapbox.geojson.Point;
import com.mapbox.maps.*;
import com.mapbox.maps.plugin.Plugin;
import com.mapbox.maps.plugin.annotation.*;
import com.mapbox.maps.plugin.annotation.generated.*;
import com.mapbox.maps.plugin.locationcomponent.LocationComponentPlugin;
import java.util.*;
public class MainActivity extends AppCompatActivity {
    private static final int LOC_REQ = 1001;
    private ActivityMainBinding binding;
    private MapboxMap mapboxMap;
    private CircleAnnotationManager circleAnnotationManager;
    private FusedLocationProviderClient fusedLocationClient;
    private FoursquareRepository foursquareRepository;
    private final Map<Long,CoffeeShop> markerMap = new HashMap<>();
    @Override protected void onCreate(Bundle s) {
        super.onCreate(s);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        com.mapbox.maps.MapboxOptions.INSTANCE.setAccessToken(BuildConfig.MAPBOX_ACCESS_TOKEN);
        foursquareRepository = new FoursquareRepository(BuildConfig.FOURSQUARE_API_KEY);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        mapboxMap = binding.mapView.getMapboxMap();
        mapboxMap.loadStyleUri(Style.MAPBOX_STREETS, style -> { setupAnnotations(); requestLocation(); });
    }
    private void setupAnnotations() {
        AnnotationPlugin ap = binding.mapView.getPlugin(Plugin.Companion.MAPBOX_ANNOTATION_PLUGIN_ID);
        if (ap==null) return;
        circleAnnotationManager = (CircleAnnotationManager) ap.createAnnotationManager(AnnotationType.CircleAnnotation,null);
        circleAnnotationManager.addClickListener(a -> {
            CoffeeShop shop = markerMap.get(a.getId());
            if (shop!=null) CoffeeShopBottomSheet.newInstance(shop).show(getSupportFragmentManager(),"detail");
            return true;
        });
    }
    private void requestLocation() {
        if (ActivityCompat.checkSelfPermission(this,Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED)
            loadLocation();
        else ActivityCompat.requestPermissions(this,new String[]{Manifest.permission.ACCESS_FINE_LOCATION},LOC_REQ);
    }
    private void loadLocation() {
        if (ActivityCompat.checkSelfPermission(this,Manifest.permission.ACCESS_FINE_LOCATION)!=PackageManager.PERMISSION_GRANTED) return;
        LocationComponentPlugin lp = binding.mapView.getPlugin(Plugin.Companion.MAPBOX_LOCATION_COMPONENT_PLUGIN_ID);
        if (lp!=null) lp.setEnabled(true);
        fusedLocationClient.getLastLocation().addOnSuccessListener(loc -> {
            if (loc==null) { Toast.makeText(this,"No location",Toast.LENGTH_SHORT).show(); return; }
            mapboxMap.setCamera(new CameraOptions.Builder().center(Point.fromLngLat(loc.getLongitude(),loc.getLatitude())).zoom(15.0).build());
            loadShops(loc.getLatitude(),loc.getLongitude());
        });
    }
    private void loadShops(double lat, double lng) {
        foursquareRepository.fetchNearbyCoffeeShops(lat,lng,new FoursquareRepository.ShopsCallback() {
            @Override public void onSuccess(List<CoffeeShop> shops) {
                runOnUiThread(() -> { circleAnnotationManager.deleteAll(); markerMap.clear(); for (CoffeeShop s:shops) addCircle(s); });
            }
            @Override public void onFailure(Exception e) {
                runOnUiThread(() -> Toast.makeText(MainActivity.this,"Error: "+e.getMessage(),Toast.LENGTH_LONG).show());
            }
        });
    }
    private void addCircle(CoffeeShop shop) {
        CircleAnnotationOptions o = new CircleAnnotationOptions().withPoint(shop.location)
                .withCircleRadius(12.0).withCircleColor(hex(shop.busynessLevel))
                .withCircleStrokeWidth(2.0).withCircleStrokeColor("#FFFFFF").withCircleOpacity(0.9);
        markerMap.put(circleAnnotationManager.create(o).getId(),shop);
    }
    private String hex(BusynessLevel l) {
        switch(l) { case LOW: return "#4CAF50"; case MODERATE: return "#FFC107"; case HIGH: return "#FF9800"; case VERY_HIGH: return "#F44336"; default: return "#9E9E9E"; }
    }
    @Override public void onRequestPermissionsResult(int req,@NonNull String[] p,@NonNull int[] r) {
        super.onRequestPermissionsResult(req,p,r);
        if (req==LOC_REQ&&r.length>0&&r[0]==PackageManager.PERMISSION_GRANTED) loadLocation();
        else Toast.makeText(this,"Location required",Toast.LENGTH_SHORT).show();
    }
    @Override protected void onStart() { super.onStart(); binding.mapView.onStart(); }
    @Override protected void onStop() { super.onStop(); binding.mapView.onStop(); }
    @Override protected void onDestroy() { super.onDestroy(); binding.mapView.onDestroy(); }
}
