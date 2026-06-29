package com.syahril.liahtin.app.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.syahril.liahtin.app.R;
import com.syahril.liahtin.app.activities.MainActivity;
import com.syahril.liahtin.app.helper.TTSHelper;

public class HomeFragment extends Fragment {

    private TTSHelper tts;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        
        tts = new TTSHelper(requireContext());
        tts.speak("Selamat datang di LihatIn. Pilih salah satu layanan untuk memulai.");

        view.findViewById(R.id.btnObjek).setOnClickListener(v -> ((MainActivity)requireActivity()).bukaFiturScan(0));
        view.findViewById(R.id.btnTeks).setOnClickListener(v -> ((MainActivity)requireActivity()).bukaFiturScan(1));
        view.findViewById(R.id.btnWarna).setOnClickListener(v -> ((MainActivity)requireActivity()).bukaFiturScan(2));
        view.findViewById(R.id.btnUang).setOnClickListener(v -> ((MainActivity)requireActivity()).bukaFiturScan(3));
        view.findViewById(R.id.btnRiwayat).setOnClickListener(v -> ((MainActivity)requireActivity()).bukaRiwayat());
        view.findViewById(R.id.btnNavigasi).setOnClickListener(v -> ((MainActivity)requireActivity()).bukaNavigasi());

        return view;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (tts != null) tts.shutdown();
    }
}
