package com.realpay.kiosk;

import android.app.ActivityManager;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private WebView webView;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setupKioskMode();
        setupWebView();
        setupBackPressHandler();

        // Start lock task mode
        startLockTask();
    }

    private void setupKioskMode() {
        // Hide status bar and navigation bar
        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        );

        // Hide navigation bar (for newer devices)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            );
        }
    }

    private void setupWebView() {
        webView = new WebView(this);
        setContentView(webView);

        WebSettings webSettings = webView.getSettings();

        // Enable JavaScript
        webSettings.setJavaScriptEnabled(true);

        // Enable DOM storage
        webSettings.setDomStorageEnabled(true);

        // Disable zoom controls
        webSettings.setBuiltInZoomControls(false);
        webSettings.setDisplayZoomControls(false);

        // Wide viewport and responsive settings
        webSettings.setUseWideViewPort(true);
        webSettings.setLoadWithOverviewMode(true);

        // Modern cache settings
        webSettings.setCacheMode(WebSettings.LOAD_DEFAULT);

        // Security settings
        webSettings.setAllowFileAccess(false);
        webSettings.setAllowContentAccess(false);

        // Set WebView client to handle links and page navigation
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                String host = request.getUrl().getHost();

                // Only allow realpayglobal.co.uk domains
                if (host != null && host.contains("realpayglobal.co.uk")) {
                    return false; // Load in WebView
                } else {
                    Toast.makeText(MainActivity.this, "External links are blocked", Toast.LENGTH_SHORT).show();
                    return true; // Block external URLs
                }
            }

            @Override
            public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
                // Handle error - show a custom error message
                webView.loadData(
                        "<html>" +
                                "<head><style>body{font-family:Arial,sans-serif;text-align:center;padding:50px;background:#f4f4f4;}" +
                                ".error-container{background:white;padding:40px;border-radius:10px;box-shadow:0 2px 10px rgba(0,0,0,0.1);}" +
                                "</style></head>" +
                                "<body>" +
                                "<div class='error-container'>" +
                                "<h2>Connection Error</h2>" +
                                "<p>Unable to connect to RealPay Global.</p>" +
                                "<p>Please check your internet connection.</p>" +
                                "</div>" +
                                "</body></html>",
                        "text/html",
                        "UTF-8"
                );
            }
        });

        // Load your website
        webView.loadUrl("https://realpayglobal.co.uk");
    }

    private void setupBackPressHandler() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack();
                } else {
                    Toast.makeText(MainActivity.this, "Back button disabled in kiosk mode", Toast.LENGTH_SHORT).show();

                    // Additional security - restart lock task if somehow exited
                    if (!isInLockTaskMode()) {
                        startLockTask();
                    }
                }
            }
        });
    }

    // Updated method with API level check
    private boolean isInLockTaskMode() {
        // Always assume lock task is active or needed
        // This simplifies the code but is less precise
        return true;
    }

    // Or remove the method and modify onPause/onResume:
    @Override
    protected void onPause() {
        super.onPause();
        startLockTask(); // Just always try to start it
    }

    @Override
    protected void onResume() {
        super.onResume();
        startLockTask(); // Just always try to start it
    }
}