package com.syahril.liahtin.app.fragments;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.syahril.liahtin.app.R;
import com.syahril.liahtin.app.helper.TTSHelper;
import com.syahril.liahtin.app.helper.VibrasiHelper;
import java.util.ArrayList;
import java.util.Locale;

public class NavigasiFragment extends Fragment {

    private static final int REQ_CODE_SPEECH = 100;
    private TextView tvStatus;
    private TTSHelper tts;
    private VibrasiHelper vibrasi;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_navigasi, container, false);
        
        tvStatus = view.findViewById(R.id.tvStatusNav);
        tts = new TTSHelper(requireContext());
        vibrasi = new VibrasiHelper(requireContext());

        tts.speak("Halaman Navigasi. Ketuk tombol besar di tengah layar untuk menyebutkan tujuan Anda.");

        view.findViewById(R.id.btnVoiceSearch).setOnClickListener(v -> mulaiBicara());

        return view;
    }

    private void mulaiBicara() {
        vibrasi.konfirmasi();
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, new Locale("id", "ID"));
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Mau ke mana?");

        try {
            startActivityForResult(intent, REQ_CODE_SPEECH);
        } catch (Exception e) {
            Toast.makeText(getContext(), "Speech recognition tidak tersedia", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQ_CODE_SPEECH && resultCode == Activity.RESULT_OK && data != null) {
            ArrayList<String> result = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (result != null && !result.isEmpty()) {
                String tujuan = result.get(0);
                tvStatus.setText("Tujuan: " + tujuan);
                tts.speak("Mencari rute jalan kaki ke " + tujuan + ". Membuka panduan navigasi.");
                
                // Launch Google Maps in Walking Mode
                Uri gmmIntentUri = Uri.parse("google.navigation:q=" + tujuan + "&mode=w");
                Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
                mapIntent.setPackage("com.google.android.apps.maps");
                
                if (mapIntent.resolveActivity(requireActivity().getPackageManager()) != null) {
                    startActivity(mapIntent);
                } else {
                    tts.speak("Aplikasi Google Maps tidak ditemukan. Silakan instal terlebih dahulu.");
                }
            }
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (tts != null) tts.shutdown();
    }
}
