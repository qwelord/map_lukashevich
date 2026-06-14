package com.example.map_lukashevich;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.yandex.mapkit.MapKitFactory;
import com.yandex.mapkit.geometry.Point;
import com.yandex.mapkit.map.CameraPosition;
import com.yandex.mapkit.map.InputListener;
import com.yandex.mapkit.map.Map;
import com.yandex.mapkit.map.MapObjectCollection;
import com.yandex.mapkit.mapview.MapView;
import com.yandex.runtime.image.ImageProvider;

public class MainActivity extends AppCompatActivity {

    private LocationManager locationManager;
    private TextView textAddress;
    private MapView mapView;
    private LocationListener locationListener;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 100;
    private MapObjectCollection mapObjects;

    private final InputListener inputListener = new InputListener() {
        @Override
        public void onMapTap(@NonNull Map map, @NonNull Point point) {
            mapObjects.clear();
            mapObjects.addPlacemark(point,
                    ImageProvider.fromResource(MainActivity.this, R.drawable.location));
            String coords = point.getLongitude() + "," + point.getLatitude();
            new GetAddressByGPS(coords, textAddress).execute();
        }

        @Override
        public void onMapLongTap(@NonNull Map map, @NonNull Point point) {}
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        MapKitFactory.setApiKey("295bd0c9-1d89-4596-854c-b33883bcc423");
        MapKitFactory.initialize(this);
        setContentView(R.layout.activity_main);
        mapView = findViewById(R.id.mapview);
        textAddress = findViewById(R.id.edittext);
        locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
        mapObjects = mapView.getMap().getMapObjects();

        Button btnAddressList = findViewById(R.id.btn_address_list);
        btnAddressList.setOnClickListener(v -> showAddressDialog());

        mapView.getMap().addInputListener(inputListener);

        locationListener = new LocationListener() {
            @Override
            public void onLocationChanged(@NonNull Location location) {
                if (location != null) {
                    mapObjects.clear();
                    Point userPoint = new Point(location.getLatitude(), location.getLongitude());
                    mapObjects.addPlacemark(userPoint,
                            ImageProvider.fromResource(MainActivity.this, R.drawable.location));
                    mapView.getMap().move(
                            new CameraPosition(userPoint, 15, 0, 0));
                    GetAddressByGPS getAddressByGPS = new GetAddressByGPS(
                            location.getLongitude() + "," + location.getLatitude(),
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

    @Override
    protected void onStart() {
        super.onStart();
        MapKitFactory.getInstance().onStart();
        mapView.onStart();
        checkAndRequestLocationPermission();
    }

    private void checkAndRequestLocationPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
        } else {
            startLocationUpdates();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startLocationUpdates();
            }
        }
    }

    private void startLocationUpdates() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 1000, 10, locationListener);
            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000, 10, locationListener);
        }
    }

    private void showAddressDialog() {
        final String[] addresses = {
                "г. Калининград, пр-т Победы, д. 189Б",
                "г. Санкт-Петербург, пр-т Большеохтинский, д. 4 лит.А",
                "Пермь, улица Ленина, 44",
                "Пермь, улица Луначарского, 24"
        };
        final Point[] coordinates = {
                new Point(54.7348, 20.4895),
                new Point(59.9582, 30.4087),
                new Point(58.0105, 56.2294),
                new Point(58.0111, 56.2123)
        };

        new AlertDialog.Builder(this)
                .setTitle("Мои адреса")
                .setItems(addresses, (dialog, which) -> {
                    mapObjects.clear();
                    mapObjects.addPlacemark(coordinates[which],
                            ImageProvider.fromResource(MainActivity.this, R.drawable.location));
                    mapView.getMap().move(new CameraPosition(coordinates[which], 15, 0, 0));
                    new GetAddressByGPS(coordinates[which].getLongitude() + "," + coordinates[which].getLatitude(), textAddress).execute();
                })
                .show();
    }

    @Override
    protected void onStop() {
        super.onStop();
        mapView.onStop();
        MapKitFactory.getInstance().onStop();
    }
}