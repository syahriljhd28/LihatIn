package com.syahril.liahtin.app.helper;

import android.content.Context;
import android.os.VibrationEffect;
import android.os.Vibrator;

public class VibrasiHelper {
    private final Vibrator vibrator;

    public VibrasiHelper(Context context) {
        vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
    }

    // Getaran pendek - konfirmasi aksi
    public void konfirmasi() {
        vibrate(new long[]{0, 80});
    }

    // Getaran panjang - hasil ditemukan
    public void hasilDitemukan() {
        vibrate(new long[]{0, 150, 80, 150});
    }

    // Getaran error
    public void error() {
        vibrate(new long[]{0, 300, 100, 300});
    }

    // Ganti fitur (dua ketuk pendek)
    public void gantiMode() {
        vibrate(new long[]{0, 60, 60, 60});
    }

    private void vibrate(long[] pattern) {
        if (vibrator != null && vibrator.hasVibrator()) {
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1));
        }
    }
}
