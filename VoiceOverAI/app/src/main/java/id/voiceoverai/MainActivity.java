package id.voiceoverai;

import android.app.Activity;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.speech.tts.Voice;
import android.widget.*;
import android.view.ViewGroup;
import java.io.File;
import java.util.*;

public class MainActivity extends Activity {
    private TextToSpeech tts;
    private EditText input;
    private Spinner voiceSpinner, emotionSpinner;
    private SeekBar speedBar, pitchBar;
    private TextView status;
    private final ArrayList<Voice> voices = new ArrayList<>();
    private boolean ready = false;

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        buildUi();
        tts = new TextToSpeech(this, result -> {
            if (result == TextToSpeech.SUCCESS) { ready = true; loadVoices(); }
            else status.setText("Mesin suara Android gagal dimulai.");
        });
    }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 28, 24, 24);
        scroll.addView(root);
        setContentView(scroll);
        TextView title = new TextView(this);
        title.setText("VOICE OVER AI"); title.setTextSize(26); title.setTextColor(0xff202124);
        root.addView(title);
        TextView sub = new TextView(this);
        sub.setText("Studio suara • mode offline jika mesin suara mendukung"); sub.setTextSize(14);
        root.addView(sub);
        input = new EditText(this); input.setHint("Tulis naskah di sini..."); input.setMinLines(5); input.setGravity(48);
        root.addView(input, matchWrap());
        addLabel(root, "Pilih karakter suara Indonesia yang tersedia di HP");
        voiceSpinner = new Spinner(this); root.addView(voiceSpinner, matchWrap());
        addLabel(root, "Ekspresi / gaya baca");
        emotionSpinner = new Spinner(this);
        String[] emotions = {"Normal","Ceria","Sedih","Tegas","Lembut","Bersemangat","Tenang"};
        emotionSpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, emotions));
        root.addView(emotionSpinner, matchWrap());
        addLabel(root, "Kecepatan");
        speedBar = new SeekBar(this); speedBar.setMax(150); speedBar.setProgress(50); root.addView(speedBar, matchWrap());
        addLabel(root, "Tinggi nada");
        pitchBar = new SeekBar(this); pitchBar.setMax(150); pitchBar.setProgress(50); root.addView(pitchBar, matchWrap());
        Button speak = new Button(this); speak.setText("PUTAR SUARA"); root.addView(speak, matchWrap());
        speak.setOnClickListener(v -> speakText());
        Button export = new Button(this); export.setText("EKSPOR AUDIO WAV"); root.addView(export, matchWrap());
        export.setOnClickListener(v -> exportWav());
        status = new TextView(this); status.setText("Menyiapkan mesin suara..."); status.setTextSize(13); root.addView(status, matchWrap());
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }
    private void addLabel(LinearLayout root, String text) {
        TextView label = new TextView(this); label.setText(text); label.setTextSize(15); label.setPadding(0,20,0,6); root.addView(label);
    }
    private void loadVoices() {
        voices.clear(); ArrayList<String> labels = new ArrayList<>();
        Set<Voice> all = tts.getVoices();
        if (all != null) for (Voice voice : all) {
            Locale locale = voice.getLocale();
            if (locale != null && "id".equalsIgnoreCase(locale.getLanguage())) {
                voices.add(voice);
                labels.add(locale.getDisplayName(Locale.forLanguageTag("id")) + " • " + voice.getName() + " • " + (voice.isNetworkConnectionRequired() ? "online" : "offline"));
            }
        }
        if (labels.isEmpty()) labels.add("Suara Indonesia belum tersedia di mesin TTS HP");
        voiceSpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, labels));
        status.setText("Mesin siap. Ditemukan " + voices.size() + " suara Indonesia. Periksa label offline.");
    }
    private Voice selectedVoice() {
        int i=voiceSpinner.getSelectedItemPosition(); return i>=0 && i<voices.size()?voices.get(i):null;
    }
    private float[] styleValues() {
        float rate=0.5f+speedBar.getProgress()/100f, tone=0.5f+pitchBar.getProgress()/100f;
        String e=String.valueOf(emotionSpinner.getSelectedItem());
        if ("Ceria".equals(e)||"Bersemangat".equals(e)){rate*=1.12f;tone*=1.08f;}
        if ("Sedih".equals(e)||"Tenang".equals(e)){rate*=0.88f;tone*=0.94f;}
        if ("Tegas".equals(e)) rate*=0.96f;
        if ("Lembut".equals(e)){rate*=0.92f;tone*=1.03f;}
        return new float[]{Math.max(0.1f,Math.min(2f,rate)),Math.max(0.1f,Math.min(2f,tone))};
    }
    private boolean prepareSpeech() {
        if(!ready){status.setText("Mesin suara belum siap.");return false;}
        String text=input.getText().toString().trim();
        if(text.isEmpty()){status.setText("Tulis teks terlebih dahulu.");return false;}
        Voice voice=selectedVoice();
        if(voice==null){status.setText("Belum ada suara Indonesia. Pasang data suara Indonesia di pengaturan Text-to-Speech Android.");return false;}
        if(voice.isNetworkConnectionRequired()){status.setText("Suara ini memerlukan internet. Pilih suara bertanda offline.");return false;}
        tts.setVoice(voice); float[] p=styleValues(); tts.setSpeechRate(p[0]); tts.setPitch(p[1]); return true;
    }
    private void speakText() {
        if(prepareSpeech()){tts.speak(input.getText().toString(),TextToSpeech.QUEUE_FLUSH,null,"voiceover-preview");status.setText("Memutar pratinjau suara.");}
    }
    private void exportWav() {
        if(!prepareSpeech())return;
        File dir=getExternalFilesDir(null);
        if(dir==null){status.setText("Penyimpanan aplikasi tidak tersedia.");return;}
        File out=new File(dir,"voiceover-"+System.currentTimeMillis()+".wav");
        int result=tts.synthesizeToFile(input.getText().toString(),null,out,"voiceover-export");
        if(result==TextToSpeech.SUCCESS)status.setText("Permintaan ekspor WAV dikirim. File berada di Android/data/id.voiceoverai/files. Pastikan proses sintesis selesai.");
        else status.setText("Ekspor gagal dimulai.");
    }
    @Override protected void onDestroy(){if(tts!=null){tts.stop();tts.shutdown();}super.onDestroy();}
}
