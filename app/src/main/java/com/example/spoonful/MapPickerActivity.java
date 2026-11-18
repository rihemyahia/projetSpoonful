package com.example.spoonful;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONObject;
import org.osmdroid.config.Configuration;
import org.osmdroid.events.DelayedMapListener;
import org.osmdroid.events.MapEventsReceiver;
import org.osmdroid.events.MapListener;
import org.osmdroid.events.ScrollEvent;
import org.osmdroid.events.ZoomEvent;
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase;
import org.osmdroid.tileprovider.tilesource.XYTileSource;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.CustomZoomButtonsController;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.MapEventsOverlay;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MapPickerActivity extends AppCompatActivity {

    private MapView map;
    private TextView tvAddress;
    private MaterialButton btnConfirm;
    private FusedLocationProviderClient fusedClient;
    private final ExecutorService io = Executors.newSingleThreadExecutor();

    private double selLat, selLng;
    private String selectedAddress;
    private boolean hasSelection = false;
    private int requestId = 0; // ignore outdated geocoding results
    private boolean userHasInteracted = false;

    // 100% Free OpenStreetMap DE tile source
    public static final OnlineTileSourceBase FREE_TILE_SOURCE = new XYTileSource(
            "OpenStreetMapDE",
            0, 19, 256, ".png",
            new String[] {
                    "https://tile.openstreetmap.de/"
            }
    );

    private static final String USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/122.0.0.0 Safari/537.36 SpoonfulApp/1.0";

    private final ActivityResultLauncher<String[]> locationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                Boolean fineGranted = result.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false);
                Boolean coarseGranted = result.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false);
                if (Boolean.TRUE.equals(fineGranted) || Boolean.TRUE.equals(coarseGranted)) {
                    moveToMyLocation(true);
                } else {
                    Toast.makeText(this, "Permission non accordée pour la localisation", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // osmdroid configuration
        Configuration.getInstance().setUserAgentValue(USER_AGENT);
        Configuration.getInstance().load(this, PreferenceManager.getDefaultSharedPreferences(this));

        setContentView(R.layout.activity_map_picker);

        fusedClient = LocationServices.getFusedLocationProviderClient(this);
        tvAddress = findViewById(R.id.tvAddress);
        btnConfirm = findViewById(R.id.btnConfirm);
        FloatingActionButton fab = findViewById(R.id.fabMyLocation);

        setupMap();

        btnConfirm.setEnabled(false);
        btnConfirm.setOnClickListener(v -> {
            if (!hasSelection) return;
            Intent data = new Intent();
            data.putExtra("lat", selLat);
            data.putExtra("lng", selLng);
            data.putExtra("address", selectedAddress);
            setResult(RESULT_OK, data);
            finish();
        });

        fab.setOnClickListener(v -> requestAndMoveToMyLocation(true));

        // Initial location request
        requestAndMoveToMyLocation(false);
    }

    private void setupMap() {
        map = findViewById(R.id.map);

        // Wipe local tile cache
        try {
            map.getTileProvider().clearTileCache();
            File tileCache = Configuration.getInstance().getOsmdroidTileCache();
            if (tileCache != null && tileCache.exists()) {
                deleteDir(tileCache);
            }
        } catch (Exception ignored) { }

        map.setTileSource(FREE_TILE_SOURCE);
        map.setMultiTouchControls(true);
        map.getZoomController().setVisibility(CustomZoomButtonsController.Visibility.NEVER);
        map.setMinZoomLevel(4.0);

        // Default start position (Tunis) until GPS responds
        map.getController().setZoom(15.0);
        map.getController().setCenter(new GeoPoint(36.8065, 10.1815));

        // Enable tapping anywhere on the map to select a point
        MapEventsOverlay eventsOverlay = new MapEventsOverlay(new MapEventsReceiver() {
            @Override
            public boolean singleTapConfirmedHelper(GeoPoint p) {
                userHasInteracted = true;
                map.getController().animateTo(p);
                return true;
            }

            @Override
            public boolean longPressHelper(GeoPoint p) {
                userHasInteracted = true;
                map.getController().animateTo(p);
                return true;
            }
        });
        map.getOverlays().add(0, eventsOverlay);

        // Instant feedback while moving
        map.addMapListener(new MapListener() {
            @Override public boolean onScroll(ScrollEvent e) { userHasInteracted = true; onMoving(); return false; }
            @Override public boolean onZoom(ZoomEvent e) { userHasInteracted = true; onMoving(); return false; }
        });

        // Geocode location 400 ms after map stops panning
        map.addMapListener(new DelayedMapListener(new MapListener() {
            @Override public boolean onScroll(ScrollEvent e) { onSettled(); return false; }
            @Override public boolean onZoom(ZoomEvent e) { onSettled(); return false; }
        }, 400));

        onSettled();
    }

    private boolean deleteDir(File dir) {
        if (dir != null && dir.isDirectory()) {
            String[] children = dir.list();
            if (children != null) {
                for (String child : children) {
                    deleteDir(new File(dir, child));
                }
            }
        }
        return dir != null && dir.delete();
    }

    private void requestAndMoveToMyLocation(boolean force) {
        if (force) userHasInteracted = false;
        if (hasPermission()) {
            moveToMyLocation(force);
        } else {
            locationPermissionLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
        }
    }

    private void onMoving() {
        tvAddress.setText("Recherche de l'adresse...");
        btnConfirm.setEnabled(false);
    }

    private void onSettled() {
        GeoPoint c = (GeoPoint) map.getMapCenter();
        selLat = c.getLatitude();
        selLng = c.getLongitude();
        reverseGeocode(selLat, selLng);
    }

    @SuppressLint("MissingPermission")
    private void moveToMyLocation(boolean force) {
        if (!hasPermission()) return;

        if (force) {
            Toast.makeText(this, "Obtention de votre position...", Toast.LENGTH_SHORT).show();
        }

        fusedClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, new CancellationTokenSource().getToken())
                .addOnSuccessListener(loc -> {
                    if (loc != null && (force || !userHasInteracted)) {
                        applyLocation(loc);
                    } else if (loc == null) {
                        fusedClient.getLastLocation().addOnSuccessListener(lastLoc -> {
                            if (lastLoc != null && (force || !userHasInteracted)) {
                                applyLocation(lastLoc);
                            }
                        });
                    }
                })
                .addOnFailureListener(e -> fusedClient.getLastLocation().addOnSuccessListener(lastLoc -> {
                    if (lastLoc != null && (force || !userHasInteracted)) applyLocation(lastLoc);
                }));
    }

    private void applyLocation(Location loc) {
        GeoPoint gp = new GeoPoint(loc.getLatitude(), loc.getLongitude());
        map.getController().setZoom(17.0);
        map.getController().animateTo(gp);
        selLat = loc.getLatitude();
        selLng = loc.getLongitude();
        reverseGeocode(selLat, selLng);
    }

    private void reverseGeocode(double lat, double lng) {
        final int id = ++requestId;
        io.execute(() -> {
            String address = null;

            // 1) Android Geocoder
            try {
                List<Address> list = new Geocoder(this, Locale.getDefault()).getFromLocation(lat, lng, 1);
                if (list != null && !list.isEmpty()) {
                    address = list.get(0).getAddressLine(0);
                }
            } catch (Exception ignored) { }

            // 2) Fallback: OpenStreetMap Nominatim
            if (address == null) address = nominatim(lat, lng);

            // 3) Fallback: Raw coordinates
            if (address == null) address = String.format(Locale.US, "%.5f, %.5f", lat, lng);

            final String result = address;
            runOnUiThread(() -> {
                if (id != requestId) return;
                selectedAddress = result;
                hasSelection = true;
                tvAddress.setText(result);
                btnConfirm.setEnabled(true);
            });
        });
    }

    private String nominatim(double lat, double lng) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(String.format(Locale.US,
                    "https://nominatim.openstreetmap.org/reverse?format=jsonv2&lat=%f&lon=%f", lat, lng));
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestProperty("User-Agent", USER_AGENT);
            conn.setConnectTimeout(6000);
            conn.setReadTimeout(6000);
            BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
            return new JSONObject(sb.toString()).optString("display_name", null);
        } catch (Exception e) {
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private boolean hasPermission() {
        return checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                || checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    @Override protected void onResume() { super.onResume(); map.onResume(); }
    @Override protected void onPause() { map.onPause(); super.onPause(); }

    @Override
    protected void onDestroy() {
        io.shutdown();
        map.onDetach();
        super.onDestroy();
    }
}