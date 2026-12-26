package bd.karkhana.shell;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.print.PrintAttributes;
import android.print.PrintManager;
import android.provider.MediaStore;
import android.util.Base64;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import org.json.JSONObject;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class MainActivity extends Activity {
    private static final String HOST = "appassets.androidplatform.net";
    private static final int PICK = 1;
    private WebView web;
    private WebView printer;
    private ValueCallback<Uri[]> chooser;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        setContentView(web);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setAllowFileAccess(false);
        web.addJavascriptInterface(new Bridge(), "SchoolKhataNative");
        web.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
                return HOST.equals(r.getUrl().getHost()) ? asset(r.getUrl().getPath()) : null;
            }
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                if (HOST.equals(r.getUrl().getHost())) return false;
                try { startActivity(new Intent(Intent.ACTION_VIEW, r.getUrl())); } catch (Exception e) { toast("লিংকটি খোলা যায়নি"); }
                return true;
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> callback, FileChooserParams p) {
                if (chooser != null) chooser.onReceiveValue(null);
                chooser = callback;
                String[] types = p.getAcceptTypes();
                boolean image = types.length > 0 && types[0].startsWith("image/");
                Intent i = new Intent(Intent.ACTION_GET_CONTENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType(image ? "image/*" : "*/*");
                i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, p.getMode() == FileChooserParams.MODE_OPEN_MULTIPLE);
                try { startActivityForResult(i, PICK); } catch (Exception e) { chooser = null; return false; }
                return true;
            }
        });
        web.loadUrl("https://" + HOST + "/" + getString(getResources().getIdentifier("start_page", "string", "bd.karkhana.shell")));
    }

    private WebResourceResponse asset(String path) {
        String name = path.substring(1);
        try {
            InputStream in = getAssets().open(name);
            String mime = name.endsWith(".html") ? "text/html" : name.endsWith(".js") ? "text/javascript"
                    : name.endsWith(".svg") ? "image/svg+xml" : name.endsWith(".png") ? "image/png" : "application/json";
            if (name.endsWith(".html")) {
                String html = read(in).replaceFirst("<head>", "<head><script>" + read(getAssets().open("shim.js")) + "</script>");
                in = new ByteArrayInputStream(html.getBytes("UTF-8"));
            }
            return new WebResourceResponse(mime, "UTF-8", in);
        } catch (IOException e) {
            return new WebResourceResponse("text/plain", "UTF-8", new ByteArrayInputStream(new byte[0]));
        }
    }

    private static String read(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        for (int n; (n = in.read(buf)) > 0; ) out.write(buf, 0, n);
        in.close();
        return out.toString("UTF-8");
    }

    private void toast(String text) {
        Toast.makeText(this, text, Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        if (request != PICK || chooser == null) return;
        Uri[] uris = null;
        if (result == RESULT_OK && data != null) {
            if (data.getClipData() != null) {
                uris = new Uri[data.getClipData().getItemCount()];
                for (int i = 0; i < uris.length; i++) uris[i] = data.getClipData().getItemAt(i).getUri();
            } else if (data.getData() != null) {
                uris = new Uri[]{data.getData()};
            }
        }
        chooser.onReceiveValue(uris);
        chooser = null;
    }

    @Override
    public void onBackPressed() {
        web.evaluateJavascript("(function(){var b=document.getElementById('back');if(b&&b.offsetParent){b.click();return true}return false})()",
                new ValueCallback<String>() {
                    @Override
                    public void onReceiveValue(String used) {
                        if (!"true".equals(used)) finish();
                    }
                });
    }

    private void print(final String json) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                try {
                    final JSONObject o = new JSONObject(json);
                    final String name = o.optString("filename", "document.pdf");
                    printer = new WebView(MainActivity.this);
                    printer.setWebViewClient(new WebViewClient() {
                        @Override
                        public void onPageFinished(WebView v, String url) {
                            PrintAttributes.MediaSize size = PrintAttributes.MediaSize.ISO_A4;
                            if ("landscape".equals(o.optString("orientation"))) size = size.asLandscape();
                            PrintManager pm = (PrintManager) getSystemService(PRINT_SERVICE);
                            pm.print(name, v.createPrintDocumentAdapter(name), new PrintAttributes.Builder().setMediaSize(size).build());
                        }
                    });
                    printer.loadDataWithBaseURL("https://" + HOST + "/", o.getString("html"), "text/html", "UTF-8", null);
                } catch (Exception e) {
                    toast("প্রিন্ট করা যায়নি");
                }
            }
        });
    }

    class Bridge {
        @JavascriptInterface
        public void printHtml(String json) { print(json); }

        @JavascriptInterface
        public void savePdf(String json) { print(json); }

        @JavascriptInterface
        public void saveFile(String name, String base64, String mime) {
            String message;
            try {
                ContentValues v = new ContentValues();
                v.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
                v.put(MediaStore.MediaColumns.MIME_TYPE, mime);
                v.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
                OutputStream out = getContentResolver().openOutputStream(uri);
                out.write(Base64.decode(base64, Base64.DEFAULT));
                out.close();
                message = "Downloads ফোল্ডারে সেভ হয়েছে: " + name;
            } catch (Exception e) {
                message = "ফাইল সেভ হয়নি";
            }
            final String text = message;
            runOnUiThread(new Runnable() {
                @Override
                public void run() { toast(text); }
            });
        }
    }
}
