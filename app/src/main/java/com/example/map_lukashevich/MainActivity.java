package com.example.map_lukashevich;

import android.location.Location;
import android.location.LocationListener;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.yandex.mapkit.geometry.Point;
import com.yandex.mapkit.map.CameraPosition;
import com.yandex.mapkit.mapview.MapView;
import com.yandex.runtime.image.ImageProvider;

public class MainActivity extends AppCompatActivity {

    private MapView mapView;
    private String textAddress = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mapView = findViewById(R.id.mapview);

        LocationListener locationListener = new LocationListener() {
            @Override
            public void onLocationChanged(@NonNull Location location) {
                if (location != null) {
                    mapView.getMap().move(
                            new CameraPosition(
                                    new Point(location.getLatitude(), location.getLongitude()),
                                    15, 0, 0));
                    mapView.getMap().getMapObjects().clear();
                    mapView.getMap().getMapObjects().addPlacemark(
                            new Point(location.getLatitude(), location.getLongitude()),
                            ImageProvider.fromResource(MainActivity.this, R.drawable.location)
                    );
                    GetAddressByGPS getAddressByGPS = new GetAddressByGPS(
                            String.valueOf(location.getLongitude()) + "," + String.valueOf(location.getLatitude()),
                            textAddress
                    );
                    getAddressByGPS.execute();
                }
            }

            @Override
            public void onProviderDisabled(String provider) {}

            @Override
            public void onProviderEnabled(String provider) {}

            @Override
            public void onStatusChanged(String provider, int status, Bundle extras) {}
        };
    }
}