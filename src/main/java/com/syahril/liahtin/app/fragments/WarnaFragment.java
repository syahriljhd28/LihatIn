package com.syahril.liahtin.app.fragments;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.*;
import android.widget.TextView;
import androidx.annotation.*;
import androidx.camera.core.*;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import com.google.common.util.concurrent.ListenableFuture;
import com.syahril.liahtin.app.R;
import com.syahril.liahtin.app.database.AppDatabase;
import com.syahril.liahtin.app.model.RiwayatScan;
import com.syahril.liahtin.app.helper.TTSHelper;
import com.syahril.liahtin.app.helper.VibrasiHelper;
import java.util.concurrent.ExecutionException;

public class WarnaFragment extends Fragment implements Scannable {

    private PreviewView previewView;
    private TextView tvHasil, tvMode;
    private TTSHelper tts;
    private VibrasiHelper vibrasi;
    private boolean sedangScan = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_kamera, container, false);
        previewView = view.findViewById(R.id.previewView);
        tvHasil = view.findViewById(R.id.tvHasil);
        tvMode = view.findViewById(R.id.tvMode);
        tvMode.setText("Deteksi Warna");
        tts = new TTSHelper(requireContext());
        vibrasi = new VibrasiHelper(requireContext());
        tts.speak("Deteksi Warna. Ketuk dua kali untuk mendeteksi warna.");
        startCamera();
        return view;
    }

    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> future =
            ProcessCameraProvider.getInstance(requireContext());
        future.addListener(() -> {
            try {
                ProcessCameraProvider provider = future.get();
                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(previewView.getSurfaceProvider());

                ImageAnalysis imageAnalysis = new ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                    .build();

                imageAnalysis.setAnalyzer(ContextCompat.getMainExecutor(requireContext()), imageProxy -> {
                    if (!sedangScan) { imageProxy.close(); return; }

                    Bitmap bitmap = imageProxy.toBitmap();
                    String namaWarna = deteksiWarnaDominan(bitmap);

                    requireActivity().runOnUiThread(() -> {
                        tvHasil.setText("Warna dominan: " + namaWarna);
                        tts.speak("Warna yang terdeteksi adalah " + namaWarna);
                        AppDatabase.getInstance(requireContext()).riwayatScanDao()
                            .insert(new RiwayatScan("Deteksi Warna", "Warna dominan: " + namaWarna, System.currentTimeMillis()));
                        vibrasi.hasilDitemukan();
                    });

                    sedangScan = false;
                    imageProxy.close();
                });

                provider.unbindAll();
                provider.bindToLifecycle(getViewLifecycleOwner(),
                    new CameraSelector.Builder()
                        .requireLensFacing(CameraSelector.LENS_FACING_BACK).build(),
                    preview, imageAnalysis);

            } catch (ExecutionException | InterruptedException e) {
                e.printStackTrace();
            }
        }, ContextCompat.getMainExecutor(requireContext()));
    }

    /**
     * Ambil rata-rata piksel dari area tengah gambar,
     * lalu cocokkan ke nama warna dalam Bahasa Indonesia.
     */
    private String deteksiWarnaDominan(Bitmap bitmap) {
        int lebar = bitmap.getWidth();
        int tinggi = bitmap.getHeight();

        // Ambil area 20% tengah gambar
        int x1 = lebar * 2 / 5, x2 = lebar * 3 / 5;
        int y1 = tinggi * 2 / 5, y2 = tinggi * 3 / 5;

        long totalR = 0, totalG = 0, totalB = 0;
        int jumlahPiksel = 0;

        for (int x = x1; x < x2; x++) {
            for (int y = y1; y < y2; y++) {
                int pixel = bitmap.getPixel(x, y);
                totalR += (pixel >> 16) & 0xFF;
                totalG += (pixel >> 8) & 0xFF;
                totalB += pixel & 0xFF;
                jumlahPiksel++;
            }
        }

        int r = (int) (totalR / jumlahPiksel);
        int g = (int) (totalG / jumlahPiksel);
        int b = (int) (totalB / jumlahPiksel);

        return namaWarna(r, g, b);
    }

    private String namaWarna(int r, int g, int b) {
        // Konversi ke HSV untuk klasifikasi lebih akurat
        float[] hsv = new float[3];
        android.graphics.Color.RGBToHSV(r, g, b, hsv);
        float h = hsv[0]; // Hue 0-360
        float s = hsv[1]; // Saturation 0-1
        float v = hsv[2]; // Value 0-1

        if (v < 0.15f) return "hitam";
        if (v > 0.9f && s < 0.1f) return "putih";
        if (s < 0.15f) {
            if (v < 0.4f) return "abu-abu gelap";
            if (v < 0.7f) return "abu-abu";
            return "abu-abu terang";
        }

        // Klasifikasi berdasarkan Hue
        if (h < 15 || h >= 345) return r > 150 ? "merah" : "merah tua";
        if (h < 30) return "merah oranye";
        if (h < 50) return "oranye";
        if (h < 70) return "kuning";
        if (h < 80) return "kuning kehijauan";
        if (h < 160) return g > 150 ? "hijau" : "hijau tua";
        if (h < 180) return "hijau tosca";
        if (h < 200) return "biru muda";
        if (h < 260) return b > 150 ? "biru" : "biru tua";
        if (h < 290) return "ungu";
        if (h < 320) return "merah muda";
        if (h < 345) return "pink";
        return "merah";
    }

    @Override
    public void mulaiScan() {
        sedangScan = true;
        tvHasil.setText("Sedang mendeteksi warna...");
        tts.speak("Sedang mendeteksi warna");
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (tts != null) tts.shutdown();
    }
}
