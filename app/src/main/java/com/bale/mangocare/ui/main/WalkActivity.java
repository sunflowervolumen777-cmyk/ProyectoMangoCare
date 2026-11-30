package com.bale.mangocare.ui.main;

import android.Manifest;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.location.Location;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.bale.mangocare.R;
import com.bale.mangocare.data.model.WalkModel;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Polyline;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

// Paseo en curso: GPS en vivo, ruta en el mapa, tiempo, distancia y sensor acelerómetro (pasos)
public class WalkActivity extends AppCompatActivity implements SensorEventListener {

    private MapView map;
    private Polyline route;
    private Marker marker;
    private TextView tvTime, tvDistance, tvSteps;
    private FusedLocationProviderClient fused;
    private LocationCallback callback;
    private boolean tracking = false;
    private Location last;
    private double distanceM = 0;
    private long startMs;
    private String petId = "", petName = "";

    // Sensor Acelerómetro
    private SensorManager sensorManager;
    private Sensor accelerometer;
    private int stepCount = 0;
    private long lastStepTimeMs = 0;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable ticker = new Runnable() {
        @Override public void run() {
            long s = segundos();
            tvTime.setText(String.format(Locale.US, "%02d:%02d:%02d", s / 3600, (s % 3600) / 60, s % 60));
            handler.postDelayed(this, 1000);
        }
    };

    private final ActivityResultLauncher<String[]> permisos = registerForActivityResult(
            new ActivityResultContracts.RequestMultiplePermissions(), r -> {
                if (Boolean.TRUE.equals(r.get(Manifest.permission.ACCESS_FINE_LOCATION))
                        || Boolean.TRUE.equals(r.get(Manifest.permission.ACCESS_COARSE_LOCATION))) {
                    iniciarGps();
                } else {
                    Toast.makeText(this, "Sin permiso de ubicación no se puede registrar la ruta", Toast.LENGTH_LONG).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Configuration.getInstance().load(this, getSharedPreferences("osm", MODE_PRIVATE));
        Configuration.getInstance().setUserAgentValue(getPackageName());
        setContentView(R.layout.activity_walk);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        petId = getIntent().getStringExtra("petId") == null ? "" : getIntent().getStringExtra("petId");
        petName = getIntent().getStringExtra("petName") == null ? "" : getIntent().getStringExtra("petName");

        tvTime = findViewById(R.id.tvWalkTime);
        tvDistance = findViewById(R.id.tvWalkDistance);
        tvSteps = findViewById(R.id.tvWalkSteps);
        ((TextView) findViewById(R.id.tvWalkTitle)).setText(petName.isEmpty() ? "Paseo en curso" : "Paseo con " + petName);

        // Inicializar sensor acelerómetro
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        if (sensorManager != null) {
            accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        }

        map = findViewById(R.id.mapWalk);
        map.setTileSource(TileSourceFactory.MAPNIK);
        map.setMultiTouchControls(true);
        map.getController().setZoom(17.0);
        map.getController().setCenter(new GeoPoint(-33.4489, -70.6693));

        route = new Polyline();
        route.getOutlinePaint().setColor(0xFFFC5C7D);
        route.getOutlinePaint().setStrokeWidth(10f);
        map.getOverlays().add(route);
        marker = new Marker(map);
        marker.setTitle("Estás aquí");
        map.getOverlays().add(marker);

        fused = LocationServices.getFusedLocationProviderClient(this);
        startMs = SystemClock.elapsedRealtime();
        handler.post(ticker);

        callback = new LocationCallback() {
            @Override public void onLocationResult(LocationResult result) {
                for (Location loc : result.getLocations()) nuevaUbicacion(loc);
            }
        };

        ((ImageView) findViewById(R.id.btnBackWalk)).setOnClickListener(v -> confirmarCancelar());
        ((MaterialButton) findViewById(R.id.btnFinishWalk)).setOnClickListener(v -> finalizar());
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() { confirmarCancelar(); }
        });

        pedirPermisos();
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];
            double magnitude = Math.sqrt(x * x + y * y + z * z);

            long now = SystemClock.elapsedRealtime();
            // Detecta el impulso de caminar o agitar suavemente evitando rebotes < 380ms
            if (magnitude > 12.2 && (now - lastStepTimeMs) > 380) {
                lastStepTimeMs = now;
                stepCount++;
                if (tvSteps != null) {
                    tvSteps.setText(String.valueOf(stepCount));
                }
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    private long segundos() { return (SystemClock.elapsedRealtime() - startMs) / 1000; }

    private boolean tienePermiso() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    private void pedirPermisos() {
        if (tienePermiso()) iniciarGps();
        else permisos.launch(new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION});
    }

    @SuppressWarnings("MissingPermission")
    private void iniciarGps() {
        if (tracking || !tienePermiso()) return;
        LocationRequest req = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 3000)
                .setMinUpdateDistanceMeters(3f).build();
        try {
            fused.requestLocationUpdates(req, callback, Looper.getMainLooper());
            tracking = true;
            fused.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                    .addOnSuccessListener(loc -> { if (loc != null) nuevaUbicacion(loc); });
        } catch (SecurityException e) {
            Toast.makeText(this, "No se pudo iniciar el GPS", Toast.LENGTH_SHORT).show();
        }
    }

    private void detenerGps() {
        if (tracking) { fused.removeLocationUpdates(callback); tracking = false; }
    }

    private void nuevaUbicacion(Location loc) {
        if (last != null && loc.hasAccuracy() && loc.getAccuracy() > 30f) return;
        if (last != null) {
            float d = last.distanceTo(loc);
            if (d < 2f) return;
            distanceM += d;
        }
        last = loc;
        GeoPoint p = new GeoPoint(loc.getLatitude(), loc.getLongitude());
        route.addPoint(p);
        marker.setPosition(p);
        map.getController().animateTo(p);
        map.invalidate();
        tvDistance.setText(String.format(Locale.US, "%.2f km", distanceM / 1000.0));
    }

    private void finalizar() {
        detenerGps();
        handler.removeCallbacks(ticker);

        String fecha = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());
        String safePetId = petId != null ? petId : "";
        String safePetName = (petName != null && !petName.isEmpty()) ? petName : "Mascota";
        WalkModel w = new WalkModel(safePetId, safePetName, fecha, segundos(), distanceM);

        // 1. Guardar en SQLite local de forma segura
        try {
            com.bale.mangocare.data.local.DatabaseHelper dbHelper =
                    new com.bale.mangocare.data.local.DatabaseHelper(this);
            dbHelper.insertarPaseo(w);
        } catch (Exception e) {
            android.util.Log.e("MangoCareSQLite", "Error insertando paseo local", e);
        }

        // 2. Guardar en Firestore
        String uid = FirebaseAuth.getInstance().getCurrentUser() == null
                ? null : FirebaseAuth.getInstance().getCurrentUser().getUid();

        if (uid == null) {
            Toast.makeText(this, "Paseo guardado localmente (" + stepCount + " pasos)", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        FirebaseFirestore.getInstance().collection("usuarios").document(uid)
                .collection("paseos").add(w)
                .addOnSuccessListener(r -> {
                    if (!isFinishing()) {
                        Toast.makeText(this, String.format(Locale.US, "Paseo guardado: %.2f km • %d pasos", distanceM / 1000.0, stepCount), Toast.LENGTH_LONG).show();
                        finish();
                    }
                })
                .addOnFailureListener(e -> {
                    if (!isFinishing()) {
                        Toast.makeText(this, "Paseo guardado localmente (" + stepCount + " pasos).", Toast.LENGTH_LONG).show();
                        finish();
                    }
                });
    }

    private void confirmarCancelar() {
        new AlertDialog.Builder(this)
                .setTitle("Cancelar paseo")
                .setMessage("Se perderá el recorrido de este paseo. ¿Salir?")
                .setPositiveButton("Salir", (d, w) -> finish())
                .setNegativeButton("Seguir paseando", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        map.onResume();
        iniciarGps();
        if (sensorManager != null && accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        map.onPause();
        detenerGps();
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(ticker);
    }
}