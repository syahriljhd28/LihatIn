package com.syahril.liahtin.app.helper;

import android.content.Context;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;

public class VibrationHelper {

    private final Vibrator vibrator;

    public VibrationHelper(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            VibratorManager manager = (VibratorManager) context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
            vibrator = manager.getDefaultVibrator();
        } else {
            vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
        }
    }

    /** Getaran singkat — konfirmasi aksi */
    public void vibrateShort() {
        vibrate(80);
    }

    /** Getaran sedang — hasil ditemukan */
    public void vibrateMedium() {
        vibrate(200);
    }

    /** Getaran panjang — error / tidak ada hasil */
    public void vibrateLong() {
        vibrate(500);
    }

    /** Pola getaran — ganti fitur */
    public void vibratePattern() {
        long[] pattern = {0, 100, 100, 100};
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1));
        } else {
            vibrator.vibrate(pattern, -1);
        }
    }

    private void vibrate(long ms) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE));
        } else {
            vibrator.vibrate(ms);
        }
    }
}
