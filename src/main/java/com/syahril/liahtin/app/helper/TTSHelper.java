package com.syahril.liahtin.app.helper;

import android.content.Context;
import android.speech.tts.TextToSpeech;
import java.util.Locale;

public class TTSHelper {
    private TextToSpeech tts;
    private boolean isReady = false;

    public TTSHelper(Context context) {
        tts = new TextToSpeech(context, status -> {
            if (status == TextToSpeech.SUCCESS) {
                tts.setLanguage(new Locale("id", "ID"));
                tts.setSpeechRate(0.9f);
                isReady = true;
            }
        });
    }

    public void speak(String text) {
        if (isReady && text != null && !text.isEmpty())
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, null);
    }

    public void speakQueue(String text) {
        if (isReady && text != null && !text.isEmpty())
            tts.speak(text, TextToSpeech.QUEUE_ADD, null, null);
    }

    public void stop() { if (isReady) tts.stop(); }

    public void shutdown() {
        if (tts != null) { tts.stop(); tts.shutdown(); }
    }
}
