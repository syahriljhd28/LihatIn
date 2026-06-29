package com.syahril.liahtin.app.helper;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import java.util.ArrayList;
import java.util.List;

public class PermissionHelper {
    public static final int REQUEST_CODE = 100;

    private static final String[] PERMISSIONS = {
        Manifest.permission.CAMERA,
        Manifest.permission.RECORD_AUDIO
    };

    public static boolean semuaSudahDiberikan(Activity activity) {
        for (String permission : PERMISSIONS) {
            if (ContextCompat.checkSelfPermission(activity, permission)
                    != PackageManager.PERMISSION_GRANTED) return false;
        }
        return true;
    }

    public static void minta(Activity activity) {
        List<String> belumDiberikan = new ArrayList<>();
        for (String permission : PERMISSIONS) {
            if (ContextCompat.checkSelfPermission(activity, permission)
                    != PackageManager.PERMISSION_GRANTED) {
                belumDiberikan.add(permission);
            }
        }
        if (!belumDiberikan.isEmpty()) {
            ActivityCompat.requestPermissions(activity,
                belumDiberikan.toArray(new String[0]), REQUEST_CODE);
        }
    }
}
