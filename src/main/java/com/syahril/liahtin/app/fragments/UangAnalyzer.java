package com.syahril.liahtin.app.fragments;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.ImageFormat;
import android.graphics.Rect;
import android.graphics.YuvImage;
import androidx.annotation.NonNull;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.label.ImageLabeling;
import com.google.mlkit.vision.label.ImageLabeler;
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions;
import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.util.function.Consumer;

public class UangAnalyzer implements ImageAnalysis.Analyzer {

    private final Consumer<String> onHasil;
    private final ImageLabeler labeler;
    private boolean selesai = false;

    // Karakteristik warna dominan uang Rupiah per nominal
    // (pendekatan warna rata-rata khas tiap pecahan)
    private static final int[][] WARNA_UANG = {
        // {R_min, R_max, G_min, G_max, B_min, B_max, nominal}
        {150, 210, 50,  110, 30,  80,  100000}, // Merah kecoklatan (100rb)
        {180, 240, 130, 190, 40,  100, 50000},  // Biru kehijauan (50rb)
        {160, 220, 100, 160, 30,  90,  20000},  // Hijau (20rb)
        {180, 240, 160, 220, 60,  120, 10000},  // Ungu kebiruan (10rb)
        {170, 230, 130, 190, 80,  140, 5000},   // Abu kehijauan (5rb)
        {190, 250, 160, 220, 100, 160, 2000},   // Abu kebiruan (2rb)
        {190, 250, 170, 230, 120, 180, 1000},   // Abu muda (1rb)
    };

    public UangAnalyzer(Consumer<String> onHasil) {
        this.onHasil = onHasil;
        labeler = ImageLabeling.getClient(
                new ImageLabelerOptions.Builder().setConfidenceThreshold(0.6f).build()
        );
    }

    @Override
    public void analyze(@NonNull ImageProxy imageProxy) {
        if (selesai) {
            imageProxy.close();
            return;
        }

        Bitmap bitmap = imageProxyToBitmap(imageProxy);
        if (bitmap == null) {
            selesai = true;
            onHasil.accept("");
            imageProxy.close();
            return;
        }

        // Step 1: cek apakah ada uang via ML Kit label
        InputImage input = InputImage.fromBitmap(bitmap, 0);
        labeler.process(input)
                .addOnSuccessListener(labels -> {
                    boolean adaUang = labels.stream()
                            .anyMatch(l -> l.getText().toLowerCase().contains("money")
                                    || l.getText().toLowerCase().contains("currency")
                                    || l.getText().toLowerCase().contains("banknote")
                                    || l.getText().toLowerCase().contains("cash"));

                    if (!selesai) {
                        selesai = true;
                        if (adaUang) {
                            // Step 2: estimasi nominal via warna
                            int nominal = estimasiNominal(bitmap);
                            if (nominal > 0) {
                                onHasil.accept("Uang Rupiah terdeteksi. Estimasi nominal: "
                                        + formatRupiah(nominal));
                            } else {
                                onHasil.accept("Uang Rupiah terdeteksi, namun nominal tidak dapat dipastikan. Coba lebih dekat.");
                            }
                        } else {
                            onHasil.accept("Tidak terdeteksi uang kertas. Pastikan uang berada di tengah kamera.");
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    if (!selesai) {
                        selesai = true;
                        onHasil.accept("");
                    }
                })
                .addOnCompleteListener(task -> imageProxy.close());
    }

    private int estimasiNominal(Bitmap bitmap) {
        Bitmap scaled = Bitmap.createScaledBitmap(bitmap, 50, 50, true);
        long rT = 0, gT = 0, bT = 0;
        int total = scaled.getWidth() * scaled.getHeight();

        for (int x = 0; x < scaled.getWidth(); x++) {
            for (int y = 0; y < scaled.getHeight(); y++) {
                int px = scaled.getPixel(x, y);
                rT += (px >> 16) & 0xFF;
                gT += (px >> 8)  & 0xFF;
                bT +=  px        & 0xFF;
            }
        }

        int r = (int)(rT / total);
        int g = (int)(gT / total);
        int b = (int)(bT / total);

        for (int[] warna : WARNA_UANG) {
            if (r >= warna[0] && r <= warna[1]
                    && g >= warna[2] && g <= warna[3]
                    && b >= warna[4] && b <= warna[5]) {
                return warna[6];
            }
        }
        return 0;
    }

    private String formatRupiah(int nominal) {
        if (nominal >= 1000) {
            return "Rp " + (nominal / 1000) + " ribu rupiah";
        }
        return "Rp " + nominal;
    }

    private Bitmap imageProxyToBitmap(ImageProxy imageProxy) {
        try {
            ImageProxy.PlaneProxy[] planes = imageProxy.getPlanes();
            ByteBuffer yBuf = planes[0].getBuffer();
            ByteBuffer uBuf = planes[1].getBuffer();
            ByteBuffer vBuf = planes[2].getBuffer();

            byte[] nv21 = new byte[yBuf.remaining() + uBuf.remaining() + vBuf.remaining()];
            yBuf.get(nv21, 0, yBuf.remaining());
            vBuf.get(nv21, yBuf.capacity(), vBuf.remaining());
            uBuf.get(nv21, yBuf.capacity() + vBuf.capacity(), uBuf.remaining());

            YuvImage yuvImage = new YuvImage(nv21, ImageFormat.NV21,
                    imageProxy.getWidth(), imageProxy.getHeight(), null);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            yuvImage.compressToJpeg(
                    new Rect(0, 0, imageProxy.getWidth(), imageProxy.getHeight()), 80, out);
            byte[] bytes = out.toByteArray();
            return BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
        } catch (Exception e) {
            return null;
        }
    }
}
