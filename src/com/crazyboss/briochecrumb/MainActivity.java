package com.crazyboss.briochecrumb;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ContentValues;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import java.io.OutputStream;
public class MainActivity extends Activity {
    private WebView web;
    private ValueCallback<Uri[]> fileCallback;
    private static final int FILE_REQ = 1001;
    private boolean openExternal(String url) {
        try {
            Intent i;
            if (url.startsWith("tel:")) i = new Intent(Intent.ACTION_DIAL, Uri.parse(url));
            else if (url.startsWith("sms:") || url.startsWith("smsto:") || url.startsWith("mailto:"))
                i = new Intent(Intent.ACTION_SENDTO, Uri.parse(url));
            else if (url.startsWith("intent:"))
                i = Intent.parseUri(url, Intent.URI_INTENT_SCHEME);
            else i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(i);
            return true;
        } catch (Exception e) { return false; }
    }
    private boolean openWhatsApp(String phone, String text) {
        // Sanitise: digits only, Indian 10-digit -> 91XXXXXXXXXX
        String digits = phone == null ? "" : phone.replaceAll("[^0-9]", "");
        if (digits.startsWith("0")) digits = digits.replaceFirst("^0+", "");
        if (digits.length() == 10) digits = "91" + digits;
        if (digits.length() != 12 || !digits.startsWith("91")) return false;
        String msg = text == null ? "" : text;
        if (msg.length() > 1500) msg = msg.substring(0, 1497) + "\u2026";
        // Uri.encode (not URLEncoder): spaces become %20, no double-encoding.
        String enc = Uri.encode(msg);
        String[] pkgs = {"com.whatsapp", "com.whatsapp.w4b"};
        // 1) Direct whatsapp://send intent to the app. The old wa.me VIEW intent
        //    forced into the WhatsApp package made WhatsApp resolve the web link
        //    internally and sit on a loading screen; whatsapp://send opens the
        //    chat directly with the message prefilled.
        for (String pkg : pkgs) {
            try {
                Intent i = new Intent(Intent.ACTION_VIEW,
                        Uri.parse("whatsapp://send?phone=" + digits + "&text=" + enc));
                i.setPackage(pkg);
                startActivity(i);
                return true;
            } catch (ActivityNotFoundException e) {
            } catch (Exception e) {}
        }
        // 2) ACTION_SEND straight to WhatsApp with the chat jid.
        for (String pkg : pkgs) {
            try {
                Intent i = new Intent(Intent.ACTION_SEND);
                i.setType("text/plain");
                i.setPackage(pkg);
                i.putExtra(Intent.EXTRA_TEXT, msg);
                i.putExtra("jid", digits + "@s.whatsapp.net");
                startActivity(i);
                return true;
            } catch (ActivityNotFoundException e) {
            } catch (Exception e) {}
        }
        // 3) wa.me without forcing a package (system picks the right handler).
        return openExternal("https://wa.me/" + digits + (msg.length() > 0 ? "?text=" + enc : ""));
    }
    private Uri saveToDownloads(String name, String content, String mime) {
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                ContentValues v = new ContentValues();
                v.put(MediaStore.Downloads.DISPLAY_NAME, name);
                v.put(MediaStore.Downloads.MIME_TYPE, mime);
                v.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
                if (uri == null) return null;
                OutputStream os = getContentResolver().openOutputStream(uri);
                if (os == null) return null;
                os.write(content.getBytes("UTF-8"));
                os.close();
                return uri;
            }
        } catch (Exception e) {}
        return null;
    }
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        web = new WebView(this);
        web.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setAllowFileAccess(true);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setBuiltInZoomControls(false);
        s.setTextZoom(100);
        s.setCacheMode(WebSettings.LOAD_NO_CACHE);
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest req) {
                String url = req.getUrl().toString();
                if (url.startsWith("file:///android_asset/")) return false;
                openExternal(url);
                return true;
            }
            @Override public boolean shouldOverrideUrlLoading(WebView v, String url) {
                if (url.startsWith("file:///android_asset/")) return false;
                openExternal(url);
                return true;
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams params) {
                if (fileCallback != null) fileCallback.onReceiveValue(null);
                fileCallback = cb;
                Intent i = new Intent(Intent.ACTION_GET_CONTENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                String[] types = params.getAcceptTypes();
                String type = "*/*";
                if (types != null) for (String t : types)
                    if (t != null && t.length() > 0) { type = t; break; }
                i.setType(type);
                i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE,
                        params.getMode() == FileChooserParams.MODE_OPEN_MULTIPLE);
                try { startActivityForResult(Intent.createChooser(i, "Select cake photos"), FILE_REQ); }
                catch (Exception e) { fileCallback = null; return false; }
                return true;
            }
        });
        web.addJavascriptInterface(new Object() {
            @JavascriptInterface public void shareText(String text) {
                try {
                    Intent i = new Intent(Intent.ACTION_SEND);
                    i.setType("text/plain");
                    i.putExtra(Intent.EXTRA_TEXT, text);
                    startActivity(Intent.createChooser(i, "Share"));
                } catch (Exception e) {}
            }
            @JavascriptInterface public boolean openUrl(String url) { return openExternal(url); }
            @JavascriptInterface public boolean openWhatsApp(String phone, String text) {
                return MainActivity.this.openWhatsApp(phone, text);
            }
            @JavascriptInterface public boolean callNumber(String phone) {
                return openExternal("tel:+91" + phone);
            }
            @JavascriptInterface public boolean saveCsv(String name, String content) {
                return saveToDownloads(name, content, "text/csv") != null;
            }
            @JavascriptInterface public boolean saveFile(String name, String content, String mime) {
                return saveToDownloads(name, content, mime) != null;
            }
            @JavascriptInterface public boolean shareFile(String name, String content, String mime) {
                Uri uri = saveToDownloads(name, content, mime);
                try {
                    Intent i = new Intent(Intent.ACTION_SEND);
                    i.setType(mime);
                    i.putExtra(Intent.EXTRA_SUBJECT, name);
                    if (uri != null) {
                        i.putExtra(Intent.EXTRA_STREAM, uri);
                        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    } else i.putExtra(Intent.EXTRA_TEXT, content);
                    startActivity(Intent.createChooser(i, "Share " + name));
                    return true;
                } catch (Exception e) { return uri != null; }
            }
            @JavascriptInterface public void shareCsv(String name, String content) {
                shareFile(name, content, "text/csv");
            }
            @JavascriptInterface public void exitApp() { finish(); }
        }, "AndroidBridge");
        setContentView(web);
        if (b == null) web.loadUrl("file:///android_asset/index.html");
        else web.restoreState(b);
    }
    @Override protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == FILE_REQ && fileCallback != null) {
            Uri[] uris = null;
            if (res == RESULT_OK && data != null) {
                if (data.getClipData() != null) {
                    int n = data.getClipData().getItemCount();
                    uris = new Uri[n];
                    for (int i = 0; i < n; i++) uris[i] = data.getClipData().getItemAt(i).getUri();
                } else if (data.getData() != null) uris = new Uri[]{data.getData()};
            }
            fileCallback.onReceiveValue(uris);
            fileCallback = null;
        }
    }
    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out); web.saveState(out);
    }
    @Override public void onBackPressed() {
        web.evaluateJavascript("(window.__back?window.__back():false)", value -> {
            if (!"true".equals(value)) finish();
        });
    }
}
