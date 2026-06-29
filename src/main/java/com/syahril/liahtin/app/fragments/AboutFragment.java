package com.syahril.liahtin.app.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.syahril.liahtin.app.R;
import com.syahril.liahtin.app.helper.TTSHelper;

public class AboutFragment extends Fragment {

    private TTSHelper tts;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_about, container, false);
        tts = new TTSHelper(requireContext());
        tts.speak("Halaman Tentang. Aplikasi dibuat oleh Syahril Jihad.");
        return view;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (tts != null) tts.shutdown();
    }
}
