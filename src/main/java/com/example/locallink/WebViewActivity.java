package com.example.locallink;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.ProgressBar;

import androidx.appcompat.app.AppCompatActivity;

public class WebViewActivity extends AppCompatActivity {

    private WebView web;
    private EditText urlBar;
    private ProgressBar bar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_webview);
        setTitle("Web Browser");

        web = findViewById(R.id.web);
        urlBar = findViewById(R.id.urlBar);
        bar = findViewById(R.id.bar);

        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);

        // keeps links opening inside the app and updates the address bar
        web.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                urlBar.setText(url);
            }
        });

        // drives the loading bar
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int progress) {
                bar.setProgress(progress);
                bar.setVisibility(progress == 100 ? View.GONE : View.VISIBLE);
            }
        });

        // first page loaded; replace with your own website if you have one
        web.loadUrl("https://github.com/neuralforge-ai/LocalLink");

        // typing a URL and pressing Go/Enter
        urlBar.setOnEditorActionListener((v, actionId, event) -> {
            String u = urlBar.getText().toString().trim();
            if (u.isEmpty()) return true;
            if (!u.startsWith("http")) u = "https://" + u;
            web.loadUrl(u);
            return true;
        });
    }

    // back button goes to the previous web page first
    @Override
    public void onBackPressed() {
        if (web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }
}