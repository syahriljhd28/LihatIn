package com.syahril.liahtin.app.fragments;

import androidx.annotation.NonNull;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;
import java.util.function.Consumer;

public class TeksAnalyzer implements ImageAnalysis.Analyzer {

    private final Consumer<String> onHasil;
    private final TextRecognizer recognizer;
    private boolean selesai = false;

    public TeksAnalyzer(Consumer<String> onHasil) {
        this.onHasil = onHasil;
        recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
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

        recognizer.process(image)
                .addOnSuccessListener(visionText -> {
                    if (!selesai) {
                        selesai = true;
                        String teks = visionText.getText().trim();
                        if (teks.isEmpty()) {
                            onHasil.accept("");
                        } else {
                            onHasil.accept("Teks terbaca: " + teks);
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
}
