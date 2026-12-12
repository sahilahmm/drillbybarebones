package com.sah.drill;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Rect;
import android.util.Base64;

import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

@CapacitorPlugin(name = "MlKitOcr")
public class MlKitOcrPlugin extends Plugin {
    private TextRecognizer recognizer;

    @PluginMethod
    public void recognize(final PluginCall call) {
        String data = call.getString("data");
        if (data == null) { call.reject("no image data"); return; }
        try {
            byte[] bytes = Base64.decode(data, Base64.DEFAULT);
            final Bitmap bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
            if (bmp == null) { call.reject("could not decode image"); return; }
            if (recognizer == null) recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
            recognizer.process(InputImage.fromBitmap(bmp, 0))
                .addOnSuccessListener(result -> {
                    JSArray words = new JSArray();
                    int lineNo = 0;
                    for (Text.TextBlock block : result.getTextBlocks()) {
                        for (Text.Line line : block.getLines()) {
                            lineNo++;
                            for (Text.Element el : line.getElements()) {
                                Rect r = el.getBoundingBox();
                                if (r == null) continue;
                                JSObject w = new JSObject();
                                w.put("t", el.getText());
                                w.put("l", r.left);
                                w.put("tp", r.top);
                                w.put("r", r.right);
                                w.put("b", r.bottom);
                                w.put("ln", lineNo);
                                words.put(w);
                            }
                        }
                    }
                    JSObject res = new JSObject();
                    res.put("words", words);
                    res.put("w", bmp.getWidth());
                    res.put("h", bmp.getHeight());
                    call.resolve(res);
                })
                .addOnFailureListener(e -> call.reject(String.valueOf(e.getMessage())));
        } catch (Exception e) {
            call.reject(String.valueOf(e.getMessage()));
        }
    }
}
