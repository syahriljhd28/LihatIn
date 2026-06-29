package com.syahril.liahtin.app.fragments;

import androidx.annotation.NonNull;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.objects.DetectedObject;
import com.google.mlkit.vision.objects.ObjectDetection;
import com.google.mlkit.vision.objects.ObjectDetector;
import com.google.mlkit.vision.objects.defaults.ObjectDetectorOptions;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class ObjekAnalyzer implements ImageAnalysis.Analyzer {

    private final Consumer<String> onHasil;
    private final ObjectDetector detector;
    private boolean selesai = false;

    // Terjemahan label ML Kit → Bahasa Indonesia
    private static final Map<String, String> TERJEMAHAN = Map.ofEntries(
            Map.entry("Fashion good", "pakaian atau aksesori"),
            Map.entry("Food", "makanan"),
            Map.entry("Home good", "perabot rumah"),
            Map.entry("Place", "tempat atau lokasi"),
            Map.entry("Plant", "tanaman"),
            Map.entry("Person", "orang"),
            Map.entry("Vehicle", "kendaraan"),
            Map.entry("Animal", "hewan"),
            Map.entry("Furniture", "furnitur"),
            Map.entry("Electronics", "perangkat elektronik")
    );

    public ObjekAnalyzer(Consumer<String> onHasil) {
        this.onHasil = onHasil;

        ObjectDetectorOptions options = new ObjectDetectorOptions.Builder()
                .setDetectorMode(ObjectDetectorOptions.SINGLE_IMAGE_MODE)
                .enableMultipleObjects()
                .enableClassification()
                .build();

        detector = ObjectDetection.getClient(options);
    }

    @Override
    public void analyze(@NonNull ImageProxy imageProxy) {
        if (selesai) {
            imageProxy.close();
            return;
        }

        InputImage image = InputImage.fromMediaImage(
                imageProxy.getImage(),
                imageProxy.getImageInfo().getRotationDegrees()
        );

        detector.process(image)
                .addOnSuccessListener(objects -> {
                    if (!selesai) {
                        selesai = true;
                        String hasil = buildHasil(objects);
                        onHasil.accept(hasil);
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

    private String buildHasil(List<DetectedObject> objects) {
        if (objects == null || objects.isEmpty()) return "";

        StringBuilder sb = new StringBuilder("Terdeteksi: ");
        for (int i = 0; i < objects.size(); i++) {
            DetectedObject obj = objects.get(i);
            String label = "objek tidak diketahui";

            if (!obj.getLabels().isEmpty()) {
                String raw = obj.getLabels().get(0).getText();
                label = TERJEMAHAN.getOrDefault(raw, raw);
            }

            // Posisi objek (kiri / tengah / kanan)
            String posisi = getPosisi(obj, 1080);
            sb.append(label).append(" di ").append(posisi);

            if (i < objects.size() - 1) sb.append(", dan ");
        }

        return sb.toString();
    }

    private String getPosisi(DetectedObject obj, int imgWidth) {
        float centerX = obj.getBoundingBox().centerX();
        float ratio = centerX / imgWidth;
        if (ratio < 0.35f) return "sebelah kiri";
        if (ratio > 0.65f) return "sebelah kanan";
        return "bagian tengah";
    }
}
