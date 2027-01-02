package io.github.gserfaty.newsbrief;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Message;
import android.util.Log;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;

/** Shows the hosted news brief full screen and opens articles in the phone's browser. */
public class MainActivity extends Activity {
    private static final String HOME = "https://serfatynews.streamlit.app/?embed=true";
    private static final String OFFLINE = "<meta name=viewport content='width=device-width'><body style='font:18px sans-serif;padding:32px'>"
            + "<p>Can't reach the news right now. Check your connection.</p><p><a href='" + HOME + "'>Try again</a></p>";
    // The page sits inside Streamlit's frames; close whichever side panel is open.
    private static final String CLOSE_PANEL = "(function close(d){var p=d.querySelector('dialog[open]');if(p){p.close();return true}"
            + "return [].some.call(d.querySelectorAll('iframe'),function(f){try{return close(f.contentDocument)}catch(e){return false}})})(document)";
    private WebView web;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);  // remembers the reader's choices
        settings.setSupportMultipleWindows(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        CookieManager.getInstance().setAcceptThirdPartyCookies(web, true);

        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                if (!request.isForMainFrame() || isApp(request.getUrl())) return false;
                openInBrowser(request.getUrl());
                return true;
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (!request.isForMainFrame()) return;
                Log.w("NewsBrief", "page failed: " + error.getErrorCode() + " " + error.getDescription() + " " + request.getUrl().getHost());
                view.loadDataWithBaseURL(null, OFFLINE, "text/html", "utf-8", null);
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onCreateWindow(WebView view, boolean isDialog, boolean isUserGesture, Message result) {
                if (!isUserGesture) return false;
                WebView popup = new WebView(MainActivity.this);  // only exists to learn the link's address
                popup.setWebViewClient(new WebViewClient() {
                    @Override
                    public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest request) {
                        openInBrowser(request.getUrl());
                        v.post(v::destroy);
                        return true;
                    }
                });
                ((WebView.WebViewTransport) result.obj).setWebView(popup);
                result.sendToTarget();
                return true;
            }
        });

        FrameLayout root = new FrameLayout(this);
        root.setFitsSystemWindows(true);  // keeps the page clear of the status and navigation bars
        root.addView(web);
        setContentView(root);
        web.loadUrl(HOME);
    }

    private static boolean isApp(Uri url) {
        String host = url.getHost();
        return "https".equals(url.getScheme()) && host != null
                && (host.equals("serfatynews.streamlit.app") || host.equals("share.streamlit.io"));
    }

    private void openInBrowser(Uri url) {
        if (!"https".equals(url.getScheme()) && !"http".equals(url.getScheme())) return;
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, url).addCategory(Intent.CATEGORY_BROWSABLE));
        } catch (ActivityNotFoundException ignored) {
            // no browser installed, so there is nowhere to open it
        }
    }

    @Override
    public void onBackPressed() {
        web.evaluateJavascript(CLOSE_PANEL, closed -> {
            if (!"true".equals(closed)) super.onBackPressed();
        });
    }
}
