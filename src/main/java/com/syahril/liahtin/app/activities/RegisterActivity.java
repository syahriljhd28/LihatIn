package com.syahril.liahtin.app.activities;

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

public class RegisterActivity extends AppCompatActivity {

    private TTSHelper tts;
    private VibrasiHelper vibrasi;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        db = AppDatabase.getInstance(this);
        tts = new TTSHelper(this);
        vibrasi = new VibrasiHelper(this);

        tts.speak("Halaman Daftar. Silakan buat nama pengguna dan kata sandi baru.");

        EditText etUsername = findViewById(R.id.etUsername);
        EditText etPassword = findViewById(R.id.etPassword);
        Button btnRegister = findViewById(R.id.btnRegister);
        TextView tvLogin = findViewById(R.id.tvLogin);

        btnRegister.setOnClickListener(v -> {
            String user = etUsername.getText().toString().trim();
            String pass = etPassword.getText().toString().trim();

            if (user.isEmpty() || pass.isEmpty()) {
                tts.speak("Nama pengguna dan kata sandi tidak boleh kosong.");
                Toast.makeText(this, "Isi semua bidang", Toast.LENGTH_SHORT).show();
                return;
            }

            // Cek apakah username sudah ada
            User existingUser = db.userDao().getUserByUsername(user);
            if (existingUser != null) {
                tts.speak("Nama pengguna sudah digunakan. Pilih nama lain.");
                Toast.makeText(this, "Username sudah ada", Toast.LENGTH_SHORT).show();
            } else {
                db.userDao().register(new User(user, pass));
                vibrasi.konfirmasi();
                tts.speak("Pendaftaran berhasil. Silakan masuk.");
                Toast.makeText(this, "Berhasil Daftar", Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        tvLogin.setOnClickListener(v -> finish());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (tts != null) tts.shutdown();
    }
}
