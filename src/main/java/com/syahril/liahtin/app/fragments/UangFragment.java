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
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.*;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;
import com.syahril.liahtin.app.R;
import com.syahril.liahtin.app.database.AppDatabase;
import com.syahril.liahtin.app.model.RiwayatScan;
import com.syahril.liahtin.app.helper.TTSHelper;
import com.syahril.liahtin.app.helper.VibrasiHelper;
import java.util.concurrent.ExecutionException;
import java.util.regex.*;

public class UangFragment extends Fragment implements Scannable {

    private PreviewView previewView;
    private TextView tvHasil, tvMode;
    private TTSHelper tts;
    private VibrasiHelper vibrasi;
    private boolean sedangScan = false;

    // Nominal uang Rupiah yang valid
    private static final int[] NOMINAL_VALID = {
        100000, 75000, 50000, 20000, 10000, 5000, 2000, 1000
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_kamera, container, false);
        previewView = view.findViewById(R.id.previewView);
        tvHasil = view.findViewById(R.id.tvHasil);
        tvMode = view.findViewById(R.id.tvMode);
        tvMode.setText("Kenali Uang Rupiah");
        tts = new TTSHelper(requireContext());
        vibrasi = new VibrasiHelper(requireContext());
        tts.speak("Kenali Uang Rupiah. Ketuk dua kali lalu arahkan kamera ke uang kertas.");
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

                TextRecognizer recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);

                ImageAnalysis imageAnalysis = new ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build();

                imageAnalysis.setAnalyzer(ContextCompat.getMainExecutor(requireContext()), imageProxy -> {
                    if (!sedangScan) { imageProxy.close(); return; }

                    @SuppressWarnings("UnsafeOptInUsageError")
                    InputImage image = InputImage.fromMediaImage(
                        imageProxy.getImage(), imageProxy.getImageInfo().getRotationDegrees());

                    recognizer.process(image)
                        .addOnSuccessListener(visionText -> {
                            String teks = visionText.getText();
                            String hasil = kenaliNominal(teks);

                            requireActivity().runOnUiThread(() -> {
                                tvHasil.setText(hasil);
                                tts.speak(hasil);
                                AppDatabase.getInstance(requireContext()).riwayatScanDao()
                                    .insert(new RiwayatScan("Kenali Uang", hasil, System.currentTimeMillis()));
                                if (hasil.contains("tidak dikenali")) {
                                    vibrasi.error();
                                } else {
                                    vibrasi.hasilDitemukan();
                                }
                            });
                            sedangScan = false;
                        })
                        .addOnFailureListener(e -> {
                            tvHasil.setText("Gagal membaca uang");
                            vibrasi.error();
                        })
                        .addOnCompleteListener(t -> imageProxy.close());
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
     * Cari angka dalam teks OCR yang cocok dengan nominal Rupiah.
     * Contoh: "100.000", "100000", "SERATUS RIBU" → Rp100.000
     */
    private String kenaliNominal(String teks) {
        if (teks == null || teks.isEmpty()) return "Uang tidak dikenali. Coba arahkan kamera lebih dekat.";

        String teksUpper = teks.toUpperCase();

        // Cek kata kunci nominal dalam Bahasa Indonesia
        if (teksUpper.contains("SERATUS RIBU") || teksUpper.contains("100.000") || teksUpper.contains("100000"))
            return "Uang Rp100.000 — Seratus Ribu Rupiah";
        if (teksUpper.contains("TUJUH PULUH") || teksUpper.contains("75.000") || teksUpper.contains("75000"))
            return "Uang Rp75.000 — Tujuh Puluh Lima Ribu Rupiah";
        if (teksUpper.contains("LIMA PULUH") || teksUpper.contains("50.000") || teksUpper.contains("50000"))
            return "Uang Rp50.000 — Lima Puluh Ribu Rupiah";
        if (teksUpper.contains("DUA PULUH") || teksUpper.contains("20.000") || teksUpper.contains("20000"))
            return "Uang Rp20.000 — Dua Puluh Ribu Rupiah";
        if (teksUpper.contains("SEPULUH RIBU") || teksUpper.contains("10.000") || teksUpper.contains("10000"))
            return "Uang Rp10.000 — Sepuluh Ribu Rupiah";
        if (teksUpper.contains("LIMA RIBU") || teksUpper.contains("5.000") || teksUpper.contains("5000"))
            return "Uang Rp5.000 — Lima Ribu Rupiah";
        if (teksUpper.contains("DUA RIBU") || teksUpper.contains("2.000") || teksUpper.contains("2000"))
            return "Uang Rp2.000 — Dua Ribu Rupiah";
        if (teksUpper.contains("SERIBU") || teksUpper.contains("1.000") || teksUpper.contains("1000"))
            return "Uang Rp1.000 — Seribu Rupiah";

        // Fallback: cari pola angka besar dalam teks
        Pattern pattern = Pattern.compile("\\b(\\d{1,3}[.,]?\\d{3})\\b");
        Matcher matcher = pattern.matcher(teks);
        while (matcher.find()) {
            String angka = matcher.group().replaceAll("[.,]", "");
            try {
                int nilai = Integer.parseInt(angka);
                for (int nominal : NOMINAL_VALID) {
                    if (nilai == nominal) {
                        return "Uang Rp" + formatNominal(nominal) + " terdeteksi";
                    }
                }
            } catch (NumberFormatException ignored) {}
        }

        return "Uang tidak dikenali. Pastikan uang terlihat jelas dan cukup cahaya.";
    }

    private String formatNominal(int nominal) {
        if (nominal >= 1000) {
            return String.format("%,d", nominal).replace(",", ".");
        }
        return String.valueOf(nominal);
    }

    @Override
    public void mulaiScan() {
        sedangScan = true;
        tvHasil.setText("Sedang mengenali uang...");
        tts.speak("Sedang mengenali uang, tahan kamera tetap diam");
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (tts != null) tts.shutdown();
    }
}
