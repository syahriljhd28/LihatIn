package com.syahril.liahtin.app.activities;

import android.os.Bundle;
import android.view.GestureDetector;
import android.view.MotionEvent;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.syahril.liahtin.app.R;
import com.syahril.liahtin.app.fragments.*;
import com.syahril.liahtin.app.helper.PermissionHelper;
import com.syahril.liahtin.app.helper.TTSHelper;
import com.syahril.liahtin.app.helper.VibrasiHelper;

public class MainActivity extends AppCompatActivity {

    private final String[] NAMA_FITUR = {"Deteksi Objek", "Baca Teks", "Deteksi Warna", "Kenali Uang"};
    private int indexFitur = 0;

    private GestureDetector gestureDetector;
    private TTSHelper tts;
    private VibrasiHelper vibrasi;
    private BottomNavigationView bottomNav;

    private final Fragment[] fragmentsScan = {
        new ObjekFragment(),
        new TeksFragment(),
        new WarnaFragment(),
        new UangFragment()
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tts = new TTSHelper(this);
        vibrasi = new VibrasiHelper(this);

        if (!PermissionHelper.semuaSudahDiberikan(this)) {
            PermissionHelper.minta(this);
        }

        bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                tampilkanFragment(new HomeFragment());
                return true;
            } else if (id == R.id.nav_scan) {
                bukaFiturScan(indexFitur);
                return true;
            } else if (id == R.id.nav_navigasi) {
                tampilkanFragment(new NavigasiFragment());
                return true;
            } else if (id == R.id.nav_riwayat) {
                tampilkanFragment(new RiwayatFragment());
                return true;
            } else if (id == R.id.nav_about) {
                tampilkanFragment(new AboutFragment());
                return true;
            }
            return false;
        });

        // Tampilkan Dashboard (Beranda) saat pertama kali buka
        if (savedInstanceState == null) {
            tampilkanFragment(new HomeFragment());
        }

        setupGesture();
    }

    private void setupGesture() {
        gestureDetector = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            private static final float MIN_SWIPE = 100f;
            private static final float MIN_VELOCITY = 100f;

            @Override
            public boolean onFling(MotionEvent e1, MotionEvent e2, float vX, float vY) {
                // Swipe hanya aktif jika sedang di mode Scan
                Fragment current = getSupportFragmentManager().findFragmentById(R.id.fragment_container);
                if (!(current instanceof Scannable)) return false;

                float deltaX = e2.getX() - e1.getX();
                if (Math.abs(deltaX) > MIN_SWIPE && Math.abs(vX) > MIN_VELOCITY) {
                    if (deltaX < 0) {
                        indexFitur = (indexFitur + 1) % fragmentsScan.length;
                    } else {
                        indexFitur = (indexFitur - 1 + fragmentsScan.length) % fragmentsScan.length;
                    }
                    vibrasi.gantiMode();
                    tts.speak("Fitur " + NAMA_FITUR[indexFitur]);
                    bukaFiturScan(indexFitur);
                    return true;
                }
                return false;
            }

            @Override
            public boolean onDoubleTap(MotionEvent e) {
                Fragment f = getSupportFragmentManager().findFragmentById(R.id.fragment_container);
                if (f instanceof Scannable) {
                    vibrasi.konfirmasi();
                    ((Scannable) f).mulaiScan();
                }
                return true;
            }
        });
    }

    public void bukaFiturScan(int index) {
        indexFitur = index;
        bottomNav.getMenu().findItem(R.id.nav_scan).setChecked(true);
        tampilkanFragment(fragmentsScan[indexFitur]);
    }

    public void bukaRiwayat() {
        bottomNav.getMenu().findItem(R.id.nav_riwayat).setChecked(true);
        tampilkanFragment(new RiwayatFragment());
    }

    public void bukaNavigasi() {
        bottomNav.getMenu().findItem(R.id.nav_navigasi).setChecked(true);
        tampilkanFragment(new NavigasiFragment());
    }

    private void tampilkanFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        return gestureDetector.onTouchEvent(event) || super.onTouchEvent(event);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (tts != null) tts.shutdown();
    }
}
