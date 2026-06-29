package com.syahril.liahtin.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import androidx.appcompat.app.AppCompatActivity;
import com.syahril.liahtin.app.R;
import com.syahril.liahtin.app.helper.TTSHelper;

public class SplashActivity extends AppCompatActivity {
    private TTSHelper tts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        tts = new TTSHelper(this);

        // Sambut pengguna dengan suara setelah TTS siap
        new Handler().postDelayed(() -> {
            tts.speak(getString(R.string.selamat_datang));
        }, 800);

        // Pindah ke LoginActivity setelah 3 detik
        new Handler().postDelayed(() -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        }, 3500);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (tts != null) tts.shutdown();
    }
}
