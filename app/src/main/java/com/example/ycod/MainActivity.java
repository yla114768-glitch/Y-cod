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
import android.widget.ScrollView;
import android.widget.TextView;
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
    LinearLayout root, newPage;
    EditText projName, projPkg, fMain, fXml, fManifest, fGradle;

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

    // ===== صفحة المشروع الجديد =====

    void putFile(String api, String token, String path, String text) throws Exception {
        String get = http("GET", api + "/contents/" + path, token, null);
        JSONObject put = new JSONObject();
        put.put("message", "Add " + path + " from Y-cod");
        put.put("content", Base64.encodeToString(
            text.getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP));
        if (get.startsWith("200:")) {
            put.put("sha", new JSONObject(get.substring(4)).getString("sha"));
        }
        String res = http("PUT", api + "/contents/" + path, token, put.toString());
        if (!res.startsWith("200:") && !res.startsWith("201:")) {
            throw new Exception("فشل رفع " + path + ": "
                + res.substring(0, Math.min(150, res.length())));
        }
    }

    void buildNewProject() {
        String token = tokenBox.getText().toString().trim();
        String name = projName.getText().toString().trim().replace(" ", "-");
        String pkg = projPkg.getText().toString().trim();
        if (token.isEmpty()) { toast("حط مفتاح GitHub في الصفحة الرئيسية الأول"); return; }
        if (name.isEmpty() || pkg.isEmpty()) { toast("اكتب اسم المشروع واسم الحزمة"); return; }
        String main = fMain.getText().toString().replace("com.example.myapp", pkg);
        String xml = fXml.getText().toString();
        String manifest = fManifest.getText().toString().replace("com.example.myapp", pkg);
        String gradle = fGradle.getText().toString().replace("com.example.myapp", pkg);
        prefs.edit().putString("token", token).apply();
        toast("بيعمل المشروع على GitHub...");
        new Thread(() -> {
            try {
                String me = http("GET", "https://api.github.com/user", token, null);
                if (!me.startsWith("200:")) { toast("المفتاح غلط أو منتهي"); return; }
                String owner = new JSONObject(me.substring(4)).getString("login");
                JSONObject create = new JSONObject();
                create.put("name", name);
                create.put("private", false);
                create.put("auto_init", true);
                String res = http("POST", "https://api.github.com/user/repos", token, create.toString());
                if (!res.startsWith("201:") && !res.startsWith("422:")) {
                    toast("معرفش يعمل الريبو: " + res.substring(0, Math.min(150, res.length())));
                    return;
                }
                Thread.sleep(3000);
                String api = "https://api.github.com/repos/" + owner + "/" + name;
                String pkgPath = pkg.replace(".", "/");

                putFile(api, token, "settings.gradle",
                    "pluginManagement { repositories { google(); mavenCentral(); gradlePluginPortal() } }\n"
                    + "dependencyResolutionManagement { repositories { google(); mavenCentral() } }\n"
                    + "rootProject.name = \"" + name + "\"\ninclude ':app'\n");
                putFile(api, token, "build.gradle",
                    "plugins { id 'com.android.application' version '8.5.2' apply false }\n");
                putFile(api, token, "app/build.gradle", gradle);
                putFile(api, token, "app/src/main/AndroidManifest.xml", manifest);
                putFile(api, token, "app/src/main/java/" + pkgPath + "/MainActivity.java", main);
                putFile(api, token, "app/src/main/res/layout/activity_main.xml", xml);
                putFile(api, token, ".github/workflows/build.yml",
                    "name: Build APK\non:\n  push:\n    branches: [main]\n  workflow_dispatch:\n"
                    + "jobs:\n  build:\n    runs-on: ubuntu-latest\n    steps:\n"
                    + "      - uses: actions/checkout@v4\n"
                    + "      - uses: actions/setup-java@v4\n        with:\n          distribution: temurin\n          java-version: '17'\n"
                    + "      - uses: gradle/actions/setup-gradle@v3\n        with:\n          gradle-version: '8.7'\n"
                    + "      - run: gradle assembleDebug\n"
                    + "      - uses: actions/upload-artifact@v4\n        with:\n          name: app\n          path: app/build/outputs/apk/debug/app-debug.apk\n");

                toast("الملفات اترفعت ✅ GitHub بيبني، استنى شوية");
                long runId = -1;
                for (int i = 0; i < 60; i++) {
                    Thread.sleep(10000);
                    String runs = http("GET", api + "/actions/runs?per_page=1", token, null);
                    if (!runs.startsWith("200:")) continue;
                    JSONArray arr = new JSONObject(runs.substring(4)).getJSONArray("workflow_runs");
                    if (arr.length() == 0) continue;
                    JSONObject run = arr.getJSONObject(0);
                    runId = run.getLong("id");
                    if (run.getString("status").equals("completed")) {
                        if (!run.optString("conclusion", "").equals("success")) {
                            toast("البناء فشل ❌ افتح github.com/" + owner + "/" + name + "/actions");
                            return;
                        }
                        break;
                    }
                    if (i == 59) { toast("البناء طول أوي، جرب تاني"); return; }
                }
                toast("البناء خلص ✅ بينزل الـ APK");
                String arts = http("GET", api + "/actions/runs/" + runId + "/artifacts", token, null);
                JSONArray artifacts = new JSONObject(arts.substring(4)).getJSONArray("artifacts");
                if (artifacts.length() == 0) { toast("مفيش APK في البناء ده"); return; }
                String dl = artifacts.getJSONObject(0).getString("archive_download_url");
                HttpURLConnection con = (HttpURLConnection) new URL(dl).openConnection();
                con.setRequestProperty("Authorization", "Bearer " + token);
                con.setInstanceFollowRedirects(true);
                ZipInputStream zip = new ZipInputStream(con.getInputStream());
                File apk = null; ZipEntry entry;
                while ((entry = zip.getNextEntry()) != null) {
                    if (entry.getName().endsWith(".apk")) {
                        apk = new File(getExternalFilesDir(null), name + ".apk");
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

    EditText fileBox(LinearLayout parent, String label, String text) {
        TextView t = new TextView(this);
        t.setText(label);
        t.setTextSize(17);
        parent.addView(t);
        EditText e = new EditText(this);
        e.setText(text);
        e.setGravity(android.view.Gravity.TOP | android.view.Gravity.LEFT);
        e.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        e.setMinLines(8);
        parent.addView(e);
        return e;
    }

    void makeNewPage() {
        newPage = new LinearLayout(this);
        newPage.setOrientation(LinearLayout.VERTICAL);
        newPage.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        newPage.setVisibility(View.GONE);

        LinearLayout inner = new LinearLayout(this);
        inner.setOrientation(LinearLayout.VERTICAL);
        inner.setPadding(24, 24, 24, 24);

        TextView title = new TextView(this);
        title.setText("مشروع أندرويد جديد 📱");
        title.setTextSize(22);
        inner.addView(title);

        projName = smallBox("اسم المشروع (بالإنجليزي)", "MyApp");
        projPkg = smallBox("اسم الحزمة", "com.example.myapp");
        inner.addView(projName);
        inner.addView(projPkg);

        fMain = fileBox(inner, "MainActivity.java",
            "package com.example.myapp;\n\n"
            + "import android.app.Activity;\nimport android.os.Bundle;\n"
            + "import android.widget.Button;\nimport android.widget.Toast;\n\n"
            + "public class MainActivity extends Activity {\n"
            + "    @Override protected void onCreate(Bundle b) {\n"
            + "        super.onCreate(b);\n"
            + "        setContentView(R.layout.activity_main);\n"
            + "        Button btn = findViewById(R.id.btn);\n"
            + "        btn.setOnClickListener(v ->\n"
            + "            Toast.makeText(this, \"أهلا بيك\", Toast.LENGTH_SHORT).show());\n"
            + "    }\n}\n");

        fXml = fileBox(inner, "activity_main.xml",
            "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n"
            + "<LinearLayout xmlns:android=\"http://schemas.android.com/apk/res/android\"\n"
            + "    android:layout_width=\"match_parent\"\n"
            + "    android:layout_height=\"match_parent\"\n"
            + "    android:orientation=\"vertical\"\n"
            + "    android:gravity=\"center\"\n"
            + "    android:padding=\"24dp\">\n\n"
            + "    <TextView\n        android:layout_width=\"wrap_content\"\n"
            + "        android:layout_height=\"wrap_content\"\n"
            + "        android:text=\"تطبيقي الجديد\"\n        android:textSize=\"26sp\" />\n\n"
            + "    <Button\n        android:id=\"@+id/btn\"\n"
            + "        android:layout_width=\"wrap_content\"\n"
            + "        android:layout_height=\"wrap_content\"\n"
            + "        android:text=\"دوس هنا\" />\n</LinearLayout>\n");

        fManifest = fileBox(inner, "AndroidManifest.xml",
            "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n"
            + "<manifest xmlns:android=\"http://schemas.android.com/apk/res/android\">\n"
            + "    <uses-permission android:name=\"android.permission.INTERNET\" />\n"
            + "    <application android:label=\"MyApp\" android:theme=\"@android:style/Theme.Material.Light\">\n"
            + "        <activity android:name=\".MainActivity\" android:exported=\"true\">\n"
            + "            <intent-filter>\n"
            + "                <action android:name=\"android.intent.action.MAIN\" />\n"
            + "                <category android:name=\"android.intent.category.LAUNCHER\" />\n"
            + "            </intent-filter>\n        </activity>\n"
            + "    </application>\n</manifest>\n");

        fGradle = fileBox(inner, "build.gradle (بتاع التطبيق)",
            "plugins { id 'com.android.application' }\n\n"
            + "android {\n    namespace 'com.example.myapp'\n    compileSdk 34\n"
            + "    defaultConfig {\n        applicationId 'com.example.myapp'\n"
            + "        minSdk 24\n        targetSdk 34\n        versionCode 1\n"
            + "        versionName '1.0'\n    }\n"
            + "    compileOptions {\n        sourceCompatibility JavaVersion.VERSION_17\n"
            + "        targetCompatibility JavaVersion.VERSION_17\n    }\n}\n");

        Button buildNew = new Button(this);
        buildNew.setText("ابني المشروع ونزل APK 🚀");
        buildNew.setOnClickListener(v -> buildNewProject());
        inner.addView(buildNew);

        Button close = new Button(this);
        close.setText("رجوع للصفحة الرئيسية");
        close.setOnClickListener(v -> {
            newPage.setVisibility(View.GONE);
            root.setVisibility(View.VISIBLE);
        });
        inner.addView(close);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(inner);
        newPage.addView(scroll, new LinearLayout.LayoutParams(-1, -1));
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

        root = new LinearLayout(this);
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
        Button newProj = new Button(this); newProj.setText("مشروع جديد ➕");
        bar.addView(run); bar.addView(save); bar.addView(back); bar.addView(build);
        root.addView(bar);
        root.addView(newProj);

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

        makeNewPage();
        LinearLayout all = new LinearLayout(this);
        all.setOrientation(LinearLayout.VERTICAL);
        all.addView(root, new LinearLayout.LayoutParams(-1, -1));
        all.addView(newPage, new LinearLayout.LayoutParams(-1, -1));
        setContentView(all);

        newProj.setOnClickListener(v -> {
            root.setVisibility(View.GONE);
            newPage.setVisibility(View.VISIBLE);
        });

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
