package com.example.ycod;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;

public class MainActivity extends Activity {
    EditText code;
    WebView web;

    String sample = "<html><body style='margin:0;background:#222;color:#fff;text-align:center;font-family:sans-serif'>"
        + "<h2>دوس على الدايرة</h2><p id='s'>النقاط: 0</p>"
        + "<canvas id='c' width='360' height='480'></canvas><script>"
        + "let x=180,y=240,score=0;let c=document.getElementById('c'),g=c.getContext('2d');"
        + "function draw(){g.clearRect(0,0,360,480);g.fillStyle='cyan';g.beginPath();g.arc(x,y,40,0,7);g.fill();}"
        + "c.onclick=function(e){let r=c.getBoundingClientRect();let mx=e.clientX-r.left,my=e.clientY-r.top;"
        + "if(Math.hypot(mx-x,my-y)<40){score++;document.getElementById('s').innerText='النقاط: '+score;"
        + "x=50+Math.random()*260;y=50+Math.random()*380;draw();}};draw();"
        + "</script></body></html>";

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        LinearLayout bar = new LinearLayout(this);
        Button run = new Button(this); run.setText("تشغيل ▶");
        Button save = new Button(this); save.setText("حفظ كملف");
        Button back = new Button(this); back.setText("رجوع للكود");
        bar.addView(run); bar.addView(save); bar.addView(back);
        root.addView(bar);

        code = new EditText(this);
        code.setText(sample);
        code.setGravity(android.view.Gravity.TOP | android.view.Gravity.LEFT);
        code.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        root.addView(code, new LinearLayout.LayoutParams(-1, 0, 1));

        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        web.setVisibility(View.GONE);
        root.addView(web, new LinearLayout.LayoutParams(-1, 0, 1));

        setContentView(root);

        run.setOnClickListener(v -> {
            code.setVisibility(View.GONE);
            web.setVisibility(View.VISIBLE);
            web.loadDataWithBaseURL(null, code.getText().toString(), "text/html", "UTF-8", null);
        });

        back.setOnClickListener(v -> {
            web.setVisibility(View.GONE);
            code.setVisibility(View.VISIBLE);
        });

        save.setOnClickListener(v -> {
            try {
                File dir = new File(getExternalFilesDir(null), "YCodeRunner");
                if (!dir.exists()) dir.mkdirs();
                File f = new File(dir, "index.html");
                FileOutputStream out = new FileOutputStream(f);
                out.write(code.getText().toString().getBytes("UTF-8"));
                out.close();
                Toast.makeText(this, "اتحفظ: " + f.getAbsolutePath(), Toast.LENGTH_LONG).show();
            } catch (Exception e) {
                Toast.makeText(this, "خطأ: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
