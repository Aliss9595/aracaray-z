package com.arac.launcher;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity implements LocationListener {

    private TextView txtClock, txtDate, txtSpeed, txtGpsStatus;
    private Handler clockHandler = new Handler();
    private LocationManager locationManager;
    private static final int REQ_LOCATION = 101;

    private final Runnable clockRunnable = new Runnable() {
        @Override
        public void run() {
            updateClockAndDate();
            clockHandler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        hideSystemUI();

        txtClock = findViewById(R.id.txtClock);
        txtDate = findViewById(R.id.txtDate);
        txtSpeed = findViewById(R.id.txtSpeed);
        txtGpsStatus = findViewById(R.id.txtGpsStatus);

        LinearLayout leftPanel = findViewById(R.id.leftPanel);
        stylePanel(leftPanel, "#161B22", "#30363D");

        Button btnNavi = findViewById(R.id.btnNavi);
        Button btnMusic = findViewById(R.id.btnMusic);
        Button btnRadio = findViewById(R.id.btnRadio);
        Button btnBluetooth = findViewById(R.id.btnBluetooth);
        Button btnApps = findViewById(R.id.btnApps);
        Button btnSettings = findViewById(R.id.btnSettings);

        styleCardButton(btnNavi, "#1F6FEB", "#388BFD");
        styleCardButton(btnMusic, "#238636", "#2EA043");
        styleCardButton(btnRadio, "#B86E14", "#D29922");
        styleCardButton(btnBluetooth, "#1D4ED8", "#3B82F6");
        styleCardButton(btnApps, "#6E40C9", "#8957E5");
        styleCardButton(btnSettings, "#30363D", "#484F58");

        btnNavi.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String[] naviApps = {"com.here.app.maps", "ru.yandex.yandexmaps", "net.osmand", "com.google.android.apps.maps", "com.waze"};
                if (!launchByExactPackage(naviApps)) {
                    try {
                        Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q="));
                        startActivity(mapIntent);
                    } catch (Exception e) {
                        Toast.makeText(MainActivity.this, "Navigasyon uygulaması bulunamadı", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });

        btnMusic.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String[] musicApps = {"com.spotify.music", "com.google.android.apps.youtube.music", "com.maxmpz.audioplayer", "com.aimp.player"};
                if (!launchByExactPackage(musicApps)) {
                    if (!launchByKeyword(new String[]{"music", "audio", "player", "mp3"})) {
                        Toast.makeText(MainActivity.this, "Müzik uygulaması bulunamadı", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });

        btnRadio.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!launchByKeyword(new String[]{"radio", "fm"})) {
                    Toast.makeText(MainActivity.this, "Radyo modülü bulunamadı", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnBluetooth.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!launchByKeyword(new String[]{"btphone", "btmusic", "bluetooth", ".bt"})) {
                    try {
                        startActivity(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS));
                    } catch (Exception e) {
                        Toast.makeText(MainActivity.this, "Bluetooth açılamadı", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });

        btnApps.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAllAppsDialog();
            }
        });

        btnSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    startActivity(new Intent(Settings.ACTION_SETTINGS));
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "Ayarlar açılamadı", Toast.LENGTH_SHORT).show();
                }
            }
        });

        initGpsSpeedometer();
    }

    private void updateClockAndDate() {
        Locale tr = new Locale("tr", "TR");
        Date now = new Date();
        txtClock.setText(new SimpleDateFormat("HH:mm", tr).format(now));
        txtDate.setText(new SimpleDateFormat("dd MMMM EEEE", tr).format(now));
    }

    private void initGpsSpeedometer() {
        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 23) {
            if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, REQ_LOCATION);
                return;
            }
        }
        startLocationUpdates();
    }

    private void startLocationUpdates() {
        try {
            if (locationManager != null && locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000, 1, this);
                txtGpsStatus.setText("GPS Sinyali Aranıyor...");
            } else {
                txtGpsStatus.setText("GPS Kapalı");
            }
        } catch (SecurityException ignored) {
        }
    }

    @Override
    public void onLocationChanged(Location location) {
        if (location != null) {
            int speedKmh = Math.round(location.getSpeed() * 3.6f);
            txtSpeed.setText(String.valueOf(speedKmh));
            txtGpsStatus.setText("GPS Aktif");
            txtGpsStatus.setTextColor(Color.parseColor("#3FB950"));
        }
    }

    @Override
    public void onStatusChanged(String provider, int status, Bundle extras) {}

    @Override
    public void onProviderEnabled(String provider) {
        txtGpsStatus.setText("GPS Sinyali Aranıyor...");
    }

    @Override
    public void onProviderDisabled(String provider) {
        txtGpsStatus.setText("GPS Kapalı");
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        if (requestCode == REQ_LOCATION && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startLocationUpdates();
        }
    }

    private boolean launchByExactPackage(String[] packages) {
        PackageManager pm = getPackageManager();
        for (String pkg : packages) {
            Intent launchIntent = pm.getLaunchIntentForPackage(pkg);
            if (launchIntent != null) {
                startActivity(launchIntent);
                return true;
            }
        }
        return false;
    }

    private boolean launchByKeyword(String[] keywords) {
        PackageManager pm = getPackageManager();
        Intent mainIntent = new Intent(Intent.ACTION_MAIN, null);
        mainIntent.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> apps = pm.queryIntentActivities(mainIntent, 0);

        for (ResolveInfo info : apps) {
            String pkg = info.activityInfo.packageName.toLowerCase(Locale.US);
            if (pkg.equals(getPackageName())) continue;
            for (String key : keywords) {
                if (pkg.contains(key)) {
                    Intent launch = pm.getLaunchIntentForPackage(info.activityInfo.packageName);
                    if (launch != null) {
                        startActivity(launch);
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private void showAllAppsDialog() {
        final PackageManager pm = getPackageManager();
        Intent mainIntent = new Intent(Intent.ACTION_MAIN, null);
        mainIntent.addCategory(Intent.CATEGORY_LAUNCHER);
        final List<ResolveInfo> apps = pm.queryIntentActivities(mainIntent, 0);

        Collections.sort(apps, new Comparator<ResolveInfo>() {
            @Override
            public int compare(ResolveInfo a, ResolveInfo b) {
                return a.loadLabel(pm).toString().compareToIgnoreCase(b.loadLabel(pm).toString());
            }
        });

        List<String> appNames = new ArrayList<>();
        for (ResolveInfo info : apps) {
            appNames.add(info.loadLabel(pm).toString());
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Yüklü Uygulamalar");
        builder.setItems(appNames.toArray(new String[0]), new android.content.DialogInterface.OnClickListener() {
            @Override
            public void onClick(android.content.DialogInterface dialog, int which) {
                String pkg = apps.get(which).activityInfo.packageName;
                Intent launch = pm.getLaunchIntentForPackage(pkg);
                if (launch != null) {
                    startActivity(launch);
                }
            }
        });
        builder.show();
    }

    private void styleCardButton(Button btn, String normalColor, String pressedColor) {
        GradientDrawable normal = new GradientDrawable();
        normal.setColor(Color.parseColor(normalColor));
        normal.setCornerRadius(24f);

        GradientDrawable pressed = new GradientDrawable();
        pressed.setColor(Color.parseColor(pressedColor));
        pressed.setCornerRadius(24f);

        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_pressed}, pressed);
        states.addState(new int[]{}, normal);

        btn.setBackground(states);
    }

    private void stylePanel(View view, String bgColor, String borderColor) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(Color.parseColor(bgColor));
        shape.setCornerRadius(24f);
        shape.setStroke(2, Color.parseColor(borderColor));
        view.setBackground(shape);
    }

    private void hideSystemUI() {
        if (Build.VERSION.SDK_INT >= 19) {
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        hideSystemUI();
        clockHandler.post(clockRunnable);
    }

    @Override
    protected void onPause() {
        super.onPause();
        clockHandler.removeCallbacks(clockRunnable);
    }

    @Override
    public void onBackPressed() {
    }
}
