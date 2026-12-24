package com.example.ycod;

import android.app.Activity;
import android.os.Bundle;
import android.util.Base64;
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

    boolean isAndroid(String c) {
        return c.contains("extends Activity")
            || c.contains("extends AppCompatActivity")
            || c.contains("LinearLayout")
            || c.contains("ConstraintLayout")
            || c.contains("android:layout")
            || c.contains("setContentView")
            || c.contains("package com.")
            || c.contains("<TextView")
            || c.contains("<Button")
            || c.contains("<EditText");
    }

    String androidPreview(String userCode) {
        String encoded = Base64.encodeToString(
            userCode.getBytes(java.nio.charset.StandardCharsets.UTF_8),
            Base64.NO_WRAP);
        return "<!DOCTYPE html><html lang='ar' dir='rtl'><head><meta charset='UTF-8'>"
        + "<meta name='viewport' content='width=device-width,initial-scale=1'>"
        + "<style>body{margin:0;font-family:sans-serif;background:#0f172a;padding:12px}"
        + "#phone{max-width:340px;margin:auto;background:#fff;color:#111;border-radius:28px;padding:14px;border:8px solid #334155;min-height:520px}"
        + "#bar{background:#7c3aed;color:#fff;padding:14px;border-radius:14px;font-size:19px;font-weight:bold;text-align:center;margin-bottom:14px}"
        + ".v{display:block;width:100%;margin:10px 0;padding:13px;border-radius:12px;font-size:17px;text-align:center;box-sizing:border-box}"
        + "button.v{background:#db2777;color:#fff;border:0;font-weight:bold}"
        + "input.v{border:2px solid #cbd5e1;text-align:right}"
        + "div.v{background:#f1f5f9}"
        + "#log{background:#020617;color:#4ade80;padding:10px;border-radius:10px;font-size:14px;white-space:pre-wrap;direction:ltr;text-align:left}"
        + "</style></head><body><div id='phone'><div id='bar'>تطبيق أندرويد 📱</div><div id='views'></div><div id='log'></div></div>"
        + "<script>"
        + "let c=decodeURIComponent(escape(atob('" + encoded + "')));"
        + "let views=[],m;"
        + "let tm=c.match(/setTitle\\s*\\(\\s*\"([^\"]+)\"/)||c.match(/android:label\\s*=\\s*\"([^\"]+)\"/);"
        + "if(tm)document.getElementById('bar').textContent=tm[1];"
        + "if(/loadUrl\\s*\\(\\s*\"[^\"]*index\\.html/.test(c))views.push(['text','🌐 التطبيق بيفتح صفحة HTML من assets/index.html']);"
        + "let xml=/<(TextView|Button|EditText|ImageView|CheckBox|Switch|ProgressBar)\\b([^>]*)>/g;"
        + "while((m=xml.exec(c))!==null){let t=(m[2].match(/android:text\\s*=\\s*\"([^\"]*)\"/)||[])[1]||'';"
        + "let h=(m[2].match(/android:hint\\s*=\\s*\"([^\"]*)\"/)||[])[1]||'';"
        + "if(m[1]==='Button')views.push(['button',t||'زرار']);"
        + "else if(m[1]==='EditText')views.push(['input',h||'اكتب هنا']);"
        + "else if(m[1]==='ImageView')views.push(['text','🖼️ صورة']);"
        + "else if(m[1]==='CheckBox')views.push(['text','☑️ '+(t||'اختيار')]);"
        + "else if(m[1]==='Switch')views.push(['text','🔘 '+(t||'تشغيل / إيقاف')]);"
        + "else if(m[1]==='ProgressBar')views.push(['text','⏳ جاري التحميل...']);"
        + "else views.push(['text',t||'نص']);}"
        + "let types={},jv=/(TextView|Button|EditText)\\s+(\\w+)\\s*=\\s*new\\s+\\1/g;"
        + "while((m=jv.exec(c))!==null)types[m[2]]=m[1];"
        + "let st=/(\\w+)\\.setText\\s*\\(\\s*\"([^\"]*)\"\\s*\\)/g;"
        + "while((m=st.exec(c))!==null)views.push([types[m[1]]==='Button'?'button':'text',m[2]]);"
        + "let sh=/(\\w+)\\.setHint\\s*\\(\\s*\"([^\"]*)\"\\s*\\)/g;"
        + "while((m=sh.exec(c))!==null)views.push(['input',m[2]]);"
        + "let toasts=[],tt=/Toast\\.makeText\\s*\\([^,]+,\\s*\"([^\"]+)\"/g;"
        + "while((m=tt.exec(c))!==null)toasts.push(m[1]);"
        + "if(!views.length)views.push(['text','الكود مفيهوش شاشة باينة، شكله كود تشغيل بس']);"
        + "let box=document.getElementById('views');"
        + "views.forEach(function(v){let el;"
        + "if(v[0]==='button'){el=document.createElement('button');el.textContent=v[1];"
        + "el.onclick=function(){alert(toasts[0]||('دوست على: '+v[1]));};}"
        + "else if(v[0]==='input'){el=document.createElement('input');el.placeholder=v[1];}"
        + "else{el=document.createElement('div');el.textContent=v[1];}"
        + "el.className='v';box.appendChild(el);});"
        + "document.getElementById('log').textContent="
        + "'Activities: '+((c.match(/extends\\s+(Activity|AppCompatActivity)/g)||[]).length)+'\\n'"
        + "+'Views: '+views.length+'\\n'"
        + "+'Click listeners: '+((c.match(/setOnClickListener/g)||[]).length)+'\\n'"
        + "+'Toasts: '+(toasts.join(' | ')||'none');"
        + "</script></body></html>";
    }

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
            String text = code.getText().toString();
            code.setVisibility(View.GONE);
            web.setVisibility(View.VISIBLE);
            String page = isAndroid(text) ? androidPreview(text) : text;
            web.loadDataWithBaseURL(null, page, "text/html", "UTF-8", null);
            Toast.makeText(this,
                isAndroid(text) ? "ده كود أندرويد 📱" : "ده كود HTML 🌐",
                Toast.LENGTH_SHORT).show();
        });

        back.setOnClickListener(v -> {
            web.setVisibility(View.GONE);
            code.setVisibility(View.VISIBLE);
        });

        save.setOnClickListener(v -> {
            try {
                File dir = new File(getExternalFilesDir(null), "YCodeRunner");
                if (!dir.exists()) dir.mkdirs();
                String text = code.getText().toString();
                File f = new File(dir, isAndroid(text) ? "MainActivity.java" : "index.html");
                FileOutputStream out = new FileOutputStream(f);
                out.write(text.getBytes("UTF-8"));
                out.close();
                Toast.makeText(this, "اتحفظ: " + f.getAbsolutePath(), Toast.LENGTH_LONG).show();
            } catch (Exception e) {
                Toast.makeText(this, "خطأ: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
