package com.torky.matariyaorders;









import org.json.JSONObject;
import java.net.URL;
import java.net.HttpURLConnection;
import java.io.InputStreamReader;
import java.io.BufferedReader;
import android.net.Uri;
import android.content.Intent;
import android.app.AlertDialog;
import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {
    private static final String APP_URL = "https://ahmedeltorky784-svg.github.io/matariya-orders-torky-elbalad/";
    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        webView = new WebView(this);
        setContentView(webView);

        
        checkTelegramUpdate();
WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);

        webView.setWebViewClient(new WebViewClient());
        webView.loadUrl("file:///android_asset/splash.html");

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (webView != null) {
                webView.loadUrl(APP_URL);
            }
        }, 2000);
    }

    // CHECK_TELEGRAM_UPDATE_TE
    private void checkTelegramUpdate() {
        new Thread(() -> {
            try {
                String urlStr = "https://raw.githubusercontent.com/ahmedeltorky784-svg/matariya-orders-torky-elbalad/main/version.json?t=" + System.currentTimeMillis();
                HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
                conn.setConnectTimeout(6000);
                conn.setReadTimeout(6000);
                BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
                br.close();

                JSONObject json = new JSONObject(sb.toString());
                int remoteCode = json.optInt("versionCode", 1);
                String versionName = json.optString("versionName", "جديد");
                String notes = json.optString("notes", "نسخة أحدث متاحة على القناة.");
                String tgUrl = json.optString("telegramUrl", "https://t.me/+p6S4bC1Cebg3N2I0");

                int localCode = getPackageManager().getPackageInfo(getPackageName(), 0).versionCode;
                if (remoteCode > localCode) {
                    runOnUiThread(() -> new AlertDialog.Builder(this)
                        .setTitle("تحديث جديد متاح (" + versionName + ")")
                        .setMessage(notes)
                        .setCancelable(false)
                        .setPositiveButton("Download", (d, w) -> {
                            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(tgUrl));
                            startActivity(i);
                        })
                        .setNegativeButton("لاحقاً", null)
                        .show());
                }
            } catch (Exception ignored) {}
        }).start();
    }

}
