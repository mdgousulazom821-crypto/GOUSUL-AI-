package com.gousulai.app;

import android.app.*;
import android.os.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.speech.*;
import android.speech.tts.TextToSpeech;
import android.view.*;
import android.widget.*;
import org.json.JSONObject;
import java.net.*;
import java.io.*;
import java.util.*;

public class MainActivity extends Activity {
    // Set this to your deployed HTTPS backend URL before release.
    private static final String BACKEND_URL = "https://YOUR-BACKEND-DOMAIN.example/chat";
    private LinearLayout root, content, messages;
    private EditText prompt;
    private TextToSpeech tts;
    private String themeName = "Cyber Blue";
    private final String[] names = {"Cyber Blue","Dark Neon","Green Matrix","Light Theme","Purple Dream","Gold Premium","Sunset","Ocean","Midnight Black","Royal Red","Emerald Green","Silver Premium","Aurora","Rose Pink","Galaxy Space"};
    private final int[][] colors = {
        {0xFF080D1B,0xFF101A32,0xFF142442,0xFF00BFFF,0xFF087DFF,0xFFFFFFFF},
        {0xFF09000F,0xFF190B29,0xFF27123D,0xFFD94CFF,0xFF8B00FF,0xFFFFFFFF},
        {0xFF001108,0xFF001D0B,0xFF06331B,0xFF00FF65,0xFF00A83F,0xFFFFFFFF},
        {0xFFEDF4FF,0xFFFFFFFF,0xFFE2EDFF,0xFF1479EF,0xFF64A7FF,0xFF101D38},
        {0xFF160C2C,0xFF251449,0xFF36205D,0xFFC58AFF,0xFF8E43ED,0xFFFFFFFF},
        {0xFF100D06,0xFF211805,0xFF382A0D,0xFFFFD15A,0xFFC58B1D,0xFFFFF5D7},
        {0xFF200B18,0xFF381323,0xFF55202D,0xFFFF8559,0xFFFF3C72,0xFFFFFFFF},
        {0xFF001521,0xFF00283B,0xFF063B54,0xFF28D9FF,0xFF087BBA,0xFFFFFFFF},
        {0xFF050505,0xFF101010,0xFF202020,0xFFB6B6B6,0xFF656565,0xFFFFFFFF},
        {0xFF190609,0xFF2B0C12,0xFF48131D,0xFFFF5268,0xFFB51D38,0xFFFFFFFF},
        {0xFF041710,0xFF0A281C,0xFF123E2B,0xFF43E5A0,0xFF159B69,0xFFFFFFFF},
        {0xFF171B23,0xFF262D39,0xFF394454,0xFFD6E1F2,0xFF829BB9,0xFFFFFFFF},
        {0xFF071526,0xFF102342,0xFF1B3552,0xFF60F4D0,0xFF8C6DFF,0xFFFFFFFF},
        {0xFF210D19,0xFF321527,0xFF492038,0xFFFF80BD,0xFFD94390,0xFFFFFFFF},
        {0xFF08051C,0xFF130C31,0xFF24154B,0xFFA987FF,0xFF4D6BFF,0xFFFFFFFF}
    };

    public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(0xFF080D1B);
        getWindow().setNavigationBarColor(0xFF080D1B);
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) tts.setLanguage(new Locale("bn","BD"));
        });
        themeName = getPreferences(0).getString("theme", "Cyber Blue");
        showHome();
    }

    private TextView text(String s, int size, int color) {
        TextView v = new TextView(this); v.setText(s); v.setTextSize(size); v.setTextColor(color);
        v.setPadding(12,10,12,10); return v;
    }
    private GradientDrawable bg(int color, int stroke) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(24);
        d.setStroke(1, stroke); return d;
    }
    private void base(String title) {
        int[] c = palette();
        root = new LinearLayout(this); root.setOrientation(1); root.setBackgroundColor(c[0]);
        TextView head = text("✦ GOUSUL AI     ● "+title,20,c[3]); head.setBackgroundColor(c[1]); root.addView(head);
        ScrollView scroll = new ScrollView(this);
        content = new LinearLayout(this); content.setPadding(16,16,16,24); content.setOrientation(1);
        scroll.addView(content); root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout nav = new LinearLayout(this); nav.setBackgroundColor(c[1]);
        addNav(nav,"Home",()->showHome()); addNav(nav,"Features",()->showFeatures());
        addNav(nav,"Chat",()->showChat()); addNav(nav,"Settings",()->showSettings());
        root.addView(nav); setContentView(root);
    }
    private void addNav(LinearLayout nav,String label,Runnable r) {
        Button b = new Button(this); b.setText(label); b.setTextSize(11); b.setOnClickListener(v->r());
        nav.addView(b,new LinearLayout.LayoutParams(0,58,1));
    }
    private int[] palette() {
        int i=Arrays.asList(names).indexOf(themeName); if(i<0)i=0; return colors[i];
    }
    private void heading(String s) { content.addView(text(s,20,palette()[5])); }
    private void card(String emoji,String title,String desc,Runnable action) {
        TextView v=text(emoji+"  "+title+"\n"+desc,16,palette()[5]);
        v.setBackground(bg(palette()[1],palette()[3])); v.setOnClickListener(w->action.run());
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.setMargins(0,6,0,6); content.addView(v,lp);
    }
    private void showHome() {
        base("Your Personal Assistant");
        TextView hero=text("◉\nGOUSUL AI\nতোমার ব্যক্তিগত AI অ্যাসিস্ট্যান্ট",25,palette()[3]);
        hero.setGravity(17); hero.setBackground(bg(palette()[2],palette()[3])); content.addView(hero);
        Button voice=new Button(this); voice.setText("🎙 কথা বলো"); voice.setOnClickListener(v->startVoice()); content.addView(voice);
        heading("AI Features");
        card("🤖","AI Chat","প্রশ্ন ও উত্তর",()->showChat());
        card("🌐","Web Agent","ওয়েবসাইটে কাজ (অনুমতি সাপেক্ষে)",()->info("Web Agent","নিরাপদ ব্রাউজার অটোমেশন পরবর্তী মডিউলে যুক্ত হবে।"));
        card("✉️","Gmail Assistant","ইমেইল পড়া ও খসড়া",()->info("Gmail","Gmail OAuth সংযোগ ও ব্যবহারকারীর অনুমতি প্রয়োজন।"));
        card("🎬","Video AI","ভিডিও বিশ্লেষণ ও অনুবাদ",()->info("Video AI","ভিডিও আপলোড/অ্যাক্সেস ও বিশ্লেষণ সার্ভিস প্রয়োজন।"));
        card("🖼️","Image AI","ছবি বিশ্লেষণ",()->info("Image AI","ছবি বিশ্লেষণ API পরবর্তী মডিউলে যুক্ত হবে।"));
        card("📄","Documents","PDF ও ফাইল",()->info("Documents","ডকুমেন্ট রিডার পরবর্তী মডিউলে যুক্ত হবে।"));
        card("⏰","Reminders","রিমাইন্ডার",()->info("Reminders","Android notification permission প্রয়োজন।"));
    }
    private void showFeatures() {
        base("Features"); heading("সহকারী সুবিধা");
        String[][] fs={{"Phone Automation","শুধু Android অনুমোদিত কাজ"},{"Web Research","অনলাইন তথ্য অনুসন্ধান"},{"Video Translation","বাংলা, হিন্দি ও উর্দু অনুবাদ"},{"Offline Assistant","সময়, তারিখ ও সাধারণ কমান্ড"},{"Image Analyzer","ছবি বুঝে ব্যাখ্যা"},{"Document Reader","PDF ও ডকুমেন্ট পড়া"}};
        for(String[] f:fs) card("✦",f[0],f[1],()->info(f[0],"এই মডিউলটি এখনো সংযুক্ত হয়নি।"));
    }
    private void showChat() {
        base("AI Chat"); heading("আমাকে কিছু জিজ্ঞাসা করো");
        messages=new LinearLayout(this); messages.setOrientation(1); content.addView(messages);
        prompt=new EditText(this); prompt.setSingleLine(false); prompt.setHint("বাংলায় লিখো...");
        content.addView(prompt);
        Button send=new Button(this); send.setText("পাঠাও ➤"); send.setOnClickListener(v->sendChat()); content.addView(send);
        Button mic=new Button(this); mic.setText("🎙 ভয়েস ইনপুট"); mic.setOnClickListener(v->startVoice()); content.addView(mic);
        addMessage("GOUSUL AI","সার্ভার সংযুক্ত হলে আমি অনলাইনে উত্তর দিতে পারব।");
    }
    private void addMessage(String who,String msg) {
        if(messages==null)return;
        TextView t=text(who+": "+msg,15,palette()[5]); t.setBackground(bg(palette()[1],palette()[3]));
        messages.addView(t);
    }
    private void sendChat() {
        String msg=prompt.getText().toString().trim(); if(msg.isEmpty())return;
        addMessage("তুমি",msg); prompt.setText("");
        if(BACKEND_URL.contains("YOUR-BACKEND")) { addMessage("GOUSUL AI","অনলাইন AI চালু করতে Backend URL সেট করতে হবে।"); return; }
        addMessage("GOUSUL AI","উত্তর খোঁজা হচ্ছে...");
        new Thread(()->{
            String answer;
            try {
                HttpURLConnection c=(HttpURLConnection)new URL(BACKEND_URL).openConnection();
                c.setRequestMethod("POST"); c.setConnectTimeout(15000); c.setReadTimeout(30000);
                c.setDoOutput(true); c.setRequestProperty("Content-Type","application/json");
                JSONObject body=new JSONObject(); body.put("message",msg);
                try(OutputStream os=c.getOutputStream()){os.write(body.toString().getBytes("UTF-8"));}
                InputStream in=(c.getResponseCode()<400)?c.getInputStream():c.getErrorStream();
                ByteArrayOutputStream out=new ByteArrayOutputStream(); byte[] buf=new byte[2048]; int n;
                while((n=in.read(buf))>0)out.write(buf,0,n);
                JSONObject result=new JSONObject(out.toString("UTF-8")); answer=result.optString("reply","উত্তর পাওয়া যায়নি।");
                c.disconnect();
            } catch(Exception e){answer="সংযোগে সমস্যা হয়েছে। পরে আবার চেষ্টা করো।";}
            final String a=answer;
            runOnUiThread(()->{addMessage("GOUSUL AI",a); if(tts!=null)tts.speak(a,TextToSpeech.QUEUE_FLUSH,null,"reply");});
        }).start();
    }
    private void startVoice() {
        if(checkSelfPermission("android.permission.RECORD_AUDIO")!=PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{"android.permission.RECORD_AUDIO"},42); return;
        }
        try {
            Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,"bn-BD");
            startActivityForResult(i,43);
        } catch(Exception e){ new AlertDialog.Builder(this).setMessage("ভয়েস রিকগনিশন সার্ভিস পাওয়া যায়নি।").setPositiveButton("ঠিক আছে",null).show(); }
    }
    protected void onActivityResult(int req,int res,Intent data) {
        super.onActivityResult(req,res,data);
        if(req==43 && res==RESULT_OK && data!=null) {
            ArrayList<String> a=data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if(a!=null&&!a.isEmpty()){showChat(); prompt.setText(a.get(0));}
        }
    }
    private void showSettings() {
        base("Settings"); heading("🎨 থিম নির্বাচন");
        for(String name:names) {
            Button b=new Button(this); b.setText((themeName.equals(name)?"✓ ":"")+name);
            b.setOnClickListener(v->{themeName=name;getPreferences(0).edit().putString("theme",name).apply();showSettings();});
            content.addView(b);
        }
        heading("ভাষা"); content.addView(text("ডিফল্ট: বাংলা\nEnglish • हिन्दी • اردو",15,palette()[5]));
        heading("গুরুত্বপূর্ণ"); content.addView(text("Gmail, পেমেন্ট, আবেদন জমা বা বার্তা পাঠানোর আগে অনুমতি নেওয়া হবে।",14,palette()[5]));
    }
    private void info(String title,String message) {
        new AlertDialog.Builder(this).setTitle(title).setMessage(message).setPositiveButton("ঠিক আছে",null).show();
    }
    protected void onDestroy(){if(tts!=null){tts.stop();tts.shutdown();}super.onDestroy();}
}
