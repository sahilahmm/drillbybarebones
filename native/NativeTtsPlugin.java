package com.sah.drill;

import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@CapacitorPlugin(name = "NativeTts")
public class NativeTtsPlugin extends Plugin {
    private TextToSpeech tts;
    private volatile boolean ready = false;
    private final Map<String, PluginCall> calls = new ConcurrentHashMap<>();

    @Override
    public void load() {
        tts = new TextToSpeech(getContext(), status -> {
            ready = (status == TextToSpeech.SUCCESS);
            if (ready) {
                tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                    @Override public void onStart(String id) {}
                    @Override public void onDone(String id) { finish(id, false); }
                    @Override public void onError(String id) { finish(id, true); }
                    @Override public void onStop(String id, boolean interrupted) { finish(id, true); }
                });
            }
        });
    }

    private void finish(String id, boolean stopped) {
        PluginCall c = calls.remove(id);
        if (c != null) {
            JSObject r = new JSObject();
            r.put("stopped", stopped);
            c.resolve(r);
        }
    }

    @PluginMethod
    public void speak(PluginCall call) {
        if (!ready) { call.reject("Voice engine not ready yet, try again in a moment"); return; }
        String text = call.getString("text", "");
        if (text.isEmpty()) { call.resolve(); return; }
        float rate = call.getFloat("rate", 1.0f);
        String lang = call.getString("lang", "en-US");
        int r = tts.setLanguage(Locale.forLanguageTag(lang));
        if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) {
            tts.setLanguage(Locale.US);
        }
        tts.setSpeechRate(rate);
        String id = UUID.randomUUID().toString();
        calls.put(id, call);
        getBridge().saveCall(call);
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, id);
    }

    @PluginMethod
    public void stop(PluginCall call) {
        if (tts != null) tts.stop();
        call.resolve();
    }

    @Override
    protected void handleOnDestroy() {
        if (tts != null) { tts.stop(); tts.shutdown(); }
    }
}
