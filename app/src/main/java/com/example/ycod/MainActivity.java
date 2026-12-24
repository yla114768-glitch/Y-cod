package com.example.ycod;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.os.StrictMode;
import android.util.Base64;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class MainActivity extends Activity {
    EditText code, tokenBox, repoBox, pathBox;
    WebView web;
    SharedPreferences prefs;

    String sample = "<html><body style='background:#222;color:#fff;text-align:center;font-family:sans-serif'>"
        + "<h2>حط كودك هنا ودوس تشغيل</h2></body></html>";

    boolean isAndroid(String c) {
        return c.contains("extends Activity") || c.contains("extends AppCompatActivity")
            || c.contains("LinearLayout") || c.contains("ConstraintLayout")
            || c.contains("android:layout") || c.contains("setContentView")
            || c.contains("package com.") || c.contains("<TextView")
            || c.contains("<Button") || c.contains("<EditText");
    }

    String androidPreview(String userCode) {
        String encoded = Base64.encodeToString(
            userCode.getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP);
        return "<!DOCTYPE html><html lang='ar' dir='rtl'><head><meta charset='UTF-8'>"
        + "<meta name='viewport' content='width=device-width,initial-scale=1'>"
        + "<style>body{margin:0;font-family:sans-serif;background:#0f172a;padding:12px}"
        + "#phone{max-width:340px;margin:auto;background:#fff;color:#111;border-radius:28px;padding:14px;border:8px solid #334155;min-height:520px}"
        + "#bar{background:#7c3aed;color:#fff;padding:14px;border-radius:14px;font-size:19px;font-weight:bold;text-align:center;margin-bottom:14px}"
        + ".v{display:block;width:100%;margin:10px 0;padding:13px;border-radius:12px;font-size:17px;text-align:center;box-sizing:border-box}"
        + "button.v{background:#db2777;color:#fff;border:0;font-weight:bold}"
        + "input.v{border:2px solid #cbd5e1;text-align:right}div.v{background:#f1f5f9}"
        + "#log{background:#020617;color:#4ade80;padding:10px;border-radius:10px;font-size:14px;white-space:pre-wrap;direction:ltr;text-align:left}"
        + "</style></head><body><div id='phone'><div id='bar'>تطبيق أندرويد 📱</div><div id='views'></div><div id='log'></div></div>"
        + "<script>let c=decodeURIComponent(escape(atob('" + encoded + "')));let views=[],m;"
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
        + "if(!views.length)views.push(['text','الكود مفيهوش شاشة باينة']);"
        + "let box=document.getElementById('views');"
        + "views.forEach(function(v){let el;"
        + "if(v[0]==='button'){el=document.createElement('button');el.textContent=v[1];"
        + "el.onclick=function(){alert(toasts[0]||('دوست على: '+v[1]));};}"
        + "else if(v[0]==='input'){el=document.createElement('input');el.placeholder=v[1];}"
        + "else{el=document.createElement('div');el.textContent=v[1];}"
        + "el.className='v';box.appendChild(el);});"
        + "document.getElementById('log').textContent='Views: '+views.length+'\\n'"
        + "+'Click listeners: '+((c.match(/setOnClickListener/g)||[]).length)+'\\n'"
        + "+'Toasts: '+(toasts.join(' | ')||'none');"
        + "</script></body></html>";
    }

    void toast(String s) {
        runOnUiThread(() -> Toast.makeText(this, s, Toast.LENGTH_LONG).show());
    }

    String http(String method, String url, String token, String body) throws Exception {
        HttpURLConnection con = (HttpURLConnection) new URL(url).openConnection();
        con.setRequestMethod(method);
        con.setRequestProperty("Authorization", "Bearer " + token);
        con.setRequestProperty("Accept", "application/vnd.github+json");
        con.setConnectTimeout(20000);
        con.setReadTimeout(60000);
        if (body != null) {
            con.setDoOutput(true);
            con.setRequestProperty("Content-Type", "application/json");
            con.getOutputStream().write(body.getBytes(StandardCharsets.UTF_8));
        }
        int status = con.getResponseCode();
        InputStream in = status >= 400 ? con.getErrorStream() : con.getInputStream();
        if (in == null) return status + ":";
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[8192]; int n;
        while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        return status + ":" + out.toString("UTF-8");
    }

    void buildOnGithub() {
        String token = tokenBox.getText().toString().trim();
        String repo = repoBox.getText().toString().trim();
        String path = pathBox.getText().toString().trim();
        String text = code.getText().toString();
        if (token.isEmpty()) { toast("حط مفتاح GitHub الأول"); return; }
        prefs.edit().putString("token", token).putString("repo", repo)
            .putString("path", path).apply();
        toast("بيبعت الكود لGitHub...");
        new Thread(() -> {
            try {
                String api = "https://api.github.com/repos/" + repo;
                String get = http("GET", api + "/contents/" + path, token, null);
                String sha = null;
                if (get.startsWith("200:")) {
                    sha = new JSONObject(get.substring(4)).optString("sha", null);
                }
                JSONObject put = new JSONObject();
                put.put("message", "Update from Y-cod");
                put.put("content", Base64.encodeToString(
                    text.getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP));
                if (sha != null) put.put("sha", sha);
                String res = http("PUT", api + "/contents/" + path, token, put.toString());
                if (!res.startsWith("200:") && !res.startsWith("201:")) {
                    toast("GitHub رفض الكود: " + res.substring(0, Math.min(200, res.length())));
                    return;
                }
                toast("الكود وصل ✅ GitHub بيبني التطبيق، استنى شوية");
                long runId = -1;
                for (int i = 0; i < 60; i++) {
                    Thread.sleep(10000);
                    String runs = http("GET", api + "/actions/runs?per_page=1", token, null);
                    if (!runs.startsWith("200:")) continue;
                    JSONArray arr = new JSONObject(runs.substring(4))
                        .getJSONArray("workflow_runs");
                    if (arr.length() == 0) continue;
                    JSONObject run = arr.getJSONObject(0);
                    runId = run.getLong("id");
                    String status = run.getString("status");
                    String conclusion = run.optString("conclusion", "");
                    if (status.equals("completed")) {
                        if (!conclusion.equals("success")) {
                            toast("البناء فشل ❌ افتح Actions شوف الخطأ");
                            return;
                        }
                        break;
                    }
                    if (i == 59) { toast("البناء طول أوي، جرب تاني"); return; }
                }
                toast("البناء خلص ✅ بينزل الـ APK دلوقتي");
                String arts = http("GET", api + "/actions/runs/" + runId + "/artifacts", token, null);
                JSONArray artifacts = new JSONObject(arts.substring(4)).getJSONArray("artifacts");
                if (artifacts.length() == 0) { toast("مفيش APK في البناء ده"); return; }
                String dl = artifacts.getJSONObject(0).getString("archive_download_url");
                HttpURLConnection con = (HttpURLConnection) new URL(dl).openConnection();
                con.setRequestProperty("Authorization", "Bearer " + token);
                con.setInstanceFollowRedirects(true);
                ZipInputStream zip = new ZipInputStream(con.getInputStream());
                File apk = null;
                ZipEntry entry;
                while ((entry = zip.getNextEntry()) != null) {
                    if (entry.getName().endsWith(".apk")) {
                        apk = new File(getExternalFilesDir(null), "app.apk");
                        FileOutputStream fos = new FileOutputStream(apk);
                        byte[] buf = new byte[8192]; int n;
                        while ((n = zip.read(buf)) > 0) fos.write(buf, 0, n);
                        fos.close();
                    }
                }
                zip.close();
                if (apk == null) { toast("الملف المنزل مفيهوش APK"); return; }
                File finalApk = apk;
                runOnUiThread(() -> {
                    Toast.makeText(this, "الـ APK نزل ✅", Toast.LENGTH_LONG).show();
                    Intent intent = new Intent(Intent.ACTION_VIEW);
                    intent.setDataAndType(Uri.fromFile(finalApk),
                        "application/vnd.android.package-archive");
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                });
            } catch (Exception e) {
                toast("خطأ: " + e.getMessage());
            }
        }).start();
    }

    EditText smallBox(String hint, String value) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setText(value);
        e.setSingleLine(true);
        e.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        return e;
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        StrictMode.setVmPolicy(new StrictMode.VmPolicy.Builder().build());
        prefs = getSharedPreferences("ycod", MODE_PRIVATE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        tokenBox = smallBox("مفتاح GitHub", prefs.getString("token", ""));
        repoBox = smallBox("الريبو", prefs.getString("repo", "yla114768-glitch/Y-ai-pri"));
        pathBox = smallBox("مسار الملف", prefs.getString("path", "app/src/main/assets/index.html"));
        root.addView(tokenBox);
        root.addView(repoBox);
        root.addView(pathBox);

        LinearLayout bar = new LinearLayout(this);
        Button run = new Button(this); run.setText("تشغيل ▶");
        Button save = new Button(this); save.setText("حفظ ملف");
        Button back = new Button(this); back.setText("رجوع");
        Button build = new Button(this); build.setText("ابني ونزل APK 🚀");
        bar.addView(run); bar.addView(save); bar.addView(back); bar.addView(build);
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
            web.loadDataWithBaseURL(null,
                isAndroid(text) ? androidPreview(text) : text,
                "text/html", "UTF-8", null);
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
                String name = pathBox.getText().toString();
                name = name.substring(name.lastIndexOf('/') + 1);
                if (name.isEmpty()) name = isAndroid(text) ? "MainActivity.java" : "index.html";
                File f = new File(dir, name);
                FileOutputStream out = new FileOutputStream(f);
                out.write(text.getBytes("UTF-8"));
                out.close();
                Toast.makeText(this, "اتحفظ من غير نت: " + f.getAbsolutePath(),
                    Toast.LENGTH_LONG).show();
            } catch (Exception e) {
                Toast.makeText(this, "خطأ: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

        build.setOnClickListener(v -> buildOnGithub());
    }
}
