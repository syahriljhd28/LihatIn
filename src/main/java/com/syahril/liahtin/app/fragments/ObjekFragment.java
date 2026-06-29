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
import com.google.mlkit.vision.objects.*;
import com.google.mlkit.vision.objects.defaults.ObjectDetectorOptions;
import com.syahril.liahtin.app.R;
import com.syahril.liahtin.app.database.AppDatabase;
import com.syahril.liahtin.app.model.RiwayatScan;
import com.syahril.liahtin.app.helper.TTSHelper;
import com.syahril.liahtin.app.helper.VibrasiHelper;
import java.util.concurrent.ExecutionException;

public class ObjekFragment extends Fragment implements Scannable {

    private PreviewView previewView;
    private TextView tvHasil, tvMode;
    private TTSHelper tts;
    private VibrasiHelper vibrasi;
    private ImageAnalysis imageAnalysis;
    private boolean sedangScan = false;

    // Peta label ML Kit → Bahasa Indonesia
    private String terjemahkan(String label) {
        switch (label.toLowerCase()) {
            case "person": return "orang";
            case "chair": return "kursi";
            case "table": return "meja";
            case "door": return "pintu";
            case "window": return "jendela";
            case "bottle": return "botol";
            case "cup": return "gelas";
            case "book": return "buku";
            case "laptop": return "laptop";
            case "phone": return "ponsel";
            case "bag": return "tas";
            case "car": return "mobil";
            case "motorcycle": return "motor";
            default: return label;
        }
    }

    private String posisi(DetectedObject obj, int lebarGambar) {
        if (obj.getBoundingBox() == null) return "depan";
        int tengahObjek = obj.getBoundingBox().centerX();
        int sepertiga = lebarGambar / 3;
        if (tengahObjek < sepertiga) return "kiri";
        else if (tengahObjek > sepertiga * 2) return "kanan";
        else return "depan";
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_kamera, container, false);
        previewView = view.findViewById(R.id.previewView);
        tvHasil = view.findViewById(R.id.tvHasil);
        tvMode = view.findViewById(R.id.tvMode);
        tvMode.setText("Deteksi Objek");
        tts = new TTSHelper(requireContext());
        vibrasi = new VibrasiHelper(requireContext());
        tts.speak("Deteksi Objek. Ketuk dua kali untuk mulai scan.");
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

                ObjectDetectorOptions options = new ObjectDetectorOptions.Builder()
                    .setDetectorMode(ObjectDetectorOptions.STREAM_MODE)
                    .enableMultipleObjects()
                    .enableClassification()
                    .build();
                ObjectDetector detector = ObjectDetection.getClient(options);

                imageAnalysis = new ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build();

                imageAnalysis.setAnalyzer(ContextCompat.getMainExecutor(requireContext()), imageProxy -> {
                    if (!sedangScan) { imageProxy.close(); return; }

                    @SuppressWarnings("UnsafeOptInUsageError")
                    InputImage image = InputImage.fromMediaImage(
                        imageProxy.getImage(), imageProxy.getImageInfo().getRotationDegrees());

                    detector.process(image)
                        .addOnSuccessListener(objects -> {
                            if (objects.isEmpty()) {
                                tvHasil.setText("Tidak ada objek terdeteksi");
                            } else {
                                StringBuilder sb = new StringBuilder();
                                StringBuilder ucap = new StringBuilder("Terdeteksi: ");
                                for (DetectedObject obj : objects) {
                                    String label = obj.getLabels().isEmpty() ? "objek" :
                                        terjemahkan(obj.getLabels().get(0).getText());
                                    String pos = posisi(obj, image.getWidth());
                                    sb.append(label).append(" di ").append(pos).append("\n");
                                    ucap.append(label).append(" di ").append(pos).append(". ");
                                }
                                tvHasil.setText(sb.toString().trim());
                                tts.speak(ucap.toString());
                                vibrasi.hasilDitemukan();
                                // Simpan ke riwayat
                                AppDatabase.getInstance(requireContext()).riwayatScanDao()
                                    .insert(new RiwayatScan("Deteksi Objek", sb.toString().trim(), System.currentTimeMillis()));
                                sedangScan = false;
                            }
                        })
                        .addOnFailureListener(e -> tvHasil.setText("Gagal mendeteksi"))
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
        tvHasil.setText("Sedang mendeteksi...");
        tts.speak("Sedang mendeteksi objek");
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (tts != null) tts.shutdown();
    }
}
