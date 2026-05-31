package com.hoan23520511.speechapp;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.view.View;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private static final int PERMISSIONS_REQUEST_RECORD_AUDIO = 1;
    private SpeechRecognizer speechRecognizer;
    private Button btnRecord;
    private TextView tvOriginalText, tvTranslatedText;
    private Spinner spinnerLanguage;
    private boolean isRecording = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnRecord = findViewById(R.id.btnRecord);
        tvOriginalText = findViewById(R.id.tvOriginalText);
        tvTranslatedText = findViewById(R.id.tvTranslatedText);
        spinnerLanguage = findViewById(R.id.spinnerLanguage);

        checkMicrophonePermission();

        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this);
        speechRecognizer.setRecognitionListener(new RecognitionListener() {
            @Override
            public void onReadyForSpeech(Bundle params) {}
            @Override
            public void onBeginningOfSpeech() {}
            @Override
            public void onRmsChanged(float rmsdB) {}
            @Override
            public void onBufferReceived(byte[] buffer) {}
            @Override
            public void onEndOfSpeech() {}
            @Override
            public void onError(int error) {}

            @Override
            public void onResults(Bundle results) {
                ArrayList<String> matches = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if (matches != null) {
                    String originalText = matches.get(0);
                    tvOriginalText.setText(originalText);
                    translateText(originalText); // Gọi API dịch
                }
                stopRecording();
            }

            @Override
            public void onPartialResults(Bundle partialResults) {}
            @Override
            public void onEvent(int eventType, Bundle params) {}
        });

        btnRecord.setOnClickListener(v -> {
            if (!isRecording) startRecording();
            else stopRecording();
        });
    }

    private void checkMicrophonePermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.RECORD_AUDIO}, PERMISSIONS_REQUEST_RECORD_AUDIO);
        }
    }

    private void startRecording() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        speechRecognizer.startListening(intent);
        btnRecord.setText("Stop Recording");
        isRecording = true;
    }

    private void stopRecording() {
        speechRecognizer.stopListening();
        btnRecord.setText("Start Recording");
        isRecording = false;
    }

    // Tích hợp LibreTranslate API (Giả lập gọi HTTP POST)
    private void translateText(String text) {
        new Thread(() -> {
            try {
                URL url = new URL("https://translate.argosopentech.com/translate");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);

                // Target language lấy từ Spinner (ví dụ code cứng là VN sang EN)
                String jsonInputString = "{\"q\": \"" + text + "\", \"source\": \"vi\", \"target\": \"en\"}";

                try (OutputStream os = conn.getOutputStream()) {
                    byte[] input = jsonInputString.getBytes("utf-8");
                    os.write(input, 0, input.length);
                }

                // Trong bài tập thực tế sẽ parse JSON response ở đây
                runOnUiThread(() -> tvTranslatedText.setText("Translated (API Mock): " + text));
                
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
}