package com.syahril.liahtin.app.fragments;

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

public class TeksFragment extends Fragment implements Scannable {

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
        tvMode.setText("Baca Teks");
        tts = new TTSHelper(requireContext());
        vibrasi = new VibrasiHelper(requireContext());
        tts.speak("Baca Teks. Ketuk dua kali untuk scan tulisan.");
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
                            String teks = visionText.getText().trim();
                            if (teks.isEmpty()) {
                                tvHasil.setText("Tidak ada teks terdeteksi");
                                tts.speak("Tidak ada teks yang dapat dibaca");
                                vibrasi.error();
                            } else {
                                tvHasil.setText(teks);
                                tts.speak(teks);
                                vibrasi.hasilDitemukan();
                            }
                            sedangScan = false;
                        })
                        .addOnFailureListener(e -> {
                            tvHasil.setText("Gagal membaca teks");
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

    @Override
    public void mulaiScan() {
        sedangScan = true;
        tvHasil.setText("Sedang membaca teks...");
        tts.speak("Sedang membaca tulisan");
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (tts != null) tts.shutdown();
    }
}
