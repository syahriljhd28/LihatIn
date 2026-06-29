package com.syahril.liahtin.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.syahril.liahtin.app.R;
import com.syahril.liahtin.app.database.AppDatabase;
import com.syahril.liahtin.app.model.User;
import com.syahril.liahtin.app.helper.TTSHelper;
import com.syahril.liahtin.app.helper.VibrasiHelper;

public class LoginActivity extends AppCompatActivity {

    private TTSHelper tts;
    private VibrasiHelper vibrasi;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        db = AppDatabase.getInstance(this);
        tts = new TTSHelper(this);
        vibrasi = new VibrasiHelper(this);

        tts.speak("Halaman Masuk. Silakan masukkan nama pengguna dan kata sandi Anda.");

        EditText etUsername = findViewById(R.id.etUsername);
        EditText etPassword = findViewById(R.id.etPassword);
        Button btnLogin = findViewById(R.id.btnLogin);
        TextView tvRegister = findViewById(R.id.tvRegister);

        btnLogin.setOnClickListener(v -> {
            String user = etUsername.getText().toString().trim();
            String pass = etPassword.getText().toString().trim();

            if (user.isEmpty() || pass.isEmpty()) {
                tts.speak("Nama pengguna dan kata sandi tidak boleh kosong.");
                return;
            }

            // Cek ke database
            User validUser = db.userDao().login(user, pass);

            if (validUser != null) {
                vibrasi.konfirmasi();
                tts.speak("Masuk berhasil. Selamat datang " + user);
                startActivity(new Intent(this, MainActivity.class));
                finish();
            } else {
                vibrasi.error();
                tts.speak("Masuk gagal. Periksa kembali nama pengguna dan kata sandi Anda.");
                Toast.makeText(this, "Login Gagal", Toast.LENGTH_SHORT).show();
            }
        });

        tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (tts != null) tts.shutdown();
    }
}
