package com.syahril.liahtin.app.fragments;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.ImageFormat;
import android.graphics.Rect;
import android.graphics.YuvImage;
import androidx.annotation.NonNull;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;
import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.util.function.Consumer;

public class WarnaAnalyzer implements ImageAnalysis.Analyzer {

    private final Consumer<String> onHasil;
    private boolean selesai = false;

    public WarnaAnalyzer(Consumer<String> onHasil) {
        this.onHasil = onHasil;
    }

    @Override
    public void analyze(@NonNull ImageProxy imageProxy) {
        if (selesai) {
            imageProxy.close();
            return;
        }

        try {
            Bitmap bitmap = imageProxyToBitmap(imageProxy);
            if (bitmap != null) {
                selesai = true;
                int dominanHex = getDominantColor(bitmap);
                String namaWarna = hexKeNamaWarna(dominanHex);
                onHasil.accept("Warna dominan yang terdeteksi adalah " + namaWarna);
            } else {
                selesai = true;
                onHasil.accept("");
            }
        } catch (Exception e) {
            selesai = true;
            onHasil.accept("");
        } finally {
            imageProxy.close();
        }
    }

    private Bitmap imageProxyToBitmap(ImageProxy imageProxy) {
        ImageProxy.PlaneProxy[] planes = imageProxy.getPlanes();
        ByteBuffer yBuffer  = planes[0].getBuffer();
        ByteBuffer uBuffer  = planes[1].getBuffer();
        ByteBuffer vBuffer  = planes[2].getBuffer();

        int ySize = yBuffer.remaining();
        int uSize = uBuffer.remaining();
        int vSize = vBuffer.remaining();

        byte[] nv21 = new byte[ySize + uSize + vSize];
        yBuffer.get(nv21, 0, ySize);
        vBuffer.get(nv21, ySize, vSize);
        uBuffer.get(nv21, ySize + vSize, uSize);

        YuvImage yuvImage = new YuvImage(nv21, ImageFormat.NV21,
                imageProxy.getWidth(), imageProxy.getHeight(), null);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        yuvImage.compressToJpeg(new Rect(0, 0,
                imageProxy.getWidth(), imageProxy.getHeight()), 80, out);

        byte[] jpegBytes = out.toByteArray();
        return BitmapFactory.decodeByteArray(jpegBytes, 0, jpegBytes.length);
    }

    private int getDominantColor(Bitmap bitmap) {
        // Sample area tengah bitmap untuk performa lebih baik
        Bitmap scaled = Bitmap.createScaledBitmap(bitmap, 50, 50, true);
        long rTotal = 0, gTotal = 0, bTotal = 0;
        int pixelCount = scaled.getWidth() * scaled.getHeight();

        for (int x = 0; x < scaled.getWidth(); x++) {
            for (int y = 0; y < scaled.getHeight(); y++) {
                int pixel = scaled.getPixel(x, y);
                rTotal += (pixel >> 16) & 0xFF;
                gTotal += (pixel >> 8)  & 0xFF;
                bTotal +=  pixel        & 0xFF;
            }
        }

        int r = (int) (rTotal / pixelCount);
        int g = (int) (gTotal / pixelCount);
        int b = (int) (bTotal / pixelCount);
        return (r << 16) | (g << 8) | b;
    }

    private String hexKeNamaWarna(int hex) {
        int r = (hex >> 16) & 0xFF;
        int g = (hex >> 8)  & 0xFF;
        int b =  hex        & 0xFF;

        // Konversi ke HSV untuk identifikasi warna lebih akurat
        float[] hsv = new float[3];
        android.graphics.Color.RGBToHSV(r, g, b, hsv);
        float h = hsv[0];
        float s = hsv[1];
        float v = hsv[2];

        // Gelap / terang / netral
        if (v < 0.2f) return "hitam";
        if (v > 0.9f && s < 0.1f) return "putih";
        if (s < 0.15f) {
            if (v < 0.5f) return "abu-abu gelap";
            return "abu-abu";
        }

        // Identifikasi berdasarkan hue
        if (h < 15 || h >= 345) return "merah";
        if (h < 45)  return "oranye";
        if (h < 70)  return "kuning";
        if (h < 150) return "hijau";
        if (h < 190) return "hijau tosca";
        if (h < 260) return "biru";
        if (h < 290) return "ungu";
        if (h < 345) return "merah muda";

        return "tidak dikenali";
    }
}
