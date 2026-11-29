package ir.hsedatacenter.toolbox;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.print.PrintAttributes;
import android.print.PrintManager;
import android.webkit.*;
import android.widget.*;
import android.view.View;
import android.graphics.Color;

public class MainActivity extends Activity {
    private static final String HOME = "https://www.hsedatacenter.ir/tools/";
    private WebView web;
    private LinearLayout error;
    private ProgressBar progress;
    private boolean allowed(Uri u) {
        return u != null && "https".equals(u.getScheme()) && "www.hsedatacenter.ir".equals(u.getHost()) && (u.getPort()==-1 || u.getPort()==443) && u.getUserInfo()==null && u.getPath()!=null && u.getPath().startsWith("/tools/") && !u.getPath().contains("..");
    }
    private void printReport() {
        if (!allowed(Uri.parse(web.getUrl()==null?"":web.getUrl()))) return;
        web.evaluateJavascript("!!document.querySelector('.rw-report')", result -> {
            if (!"true".equals(result)) { Toast.makeText(this,"ابتدا گزارش ارزیابی را آماده کنید.",Toast.LENGTH_LONG).show(); return; }
            try {
                PrintManager pm=(PrintManager)getSystemService(PRINT_SERVICE);
                pm.print("HSE Tools - Risk assessment",web.createPrintDocumentAdapter("HSE-Risk"),new PrintAttributes.Builder().setMediaSize(PrintAttributes.MediaSize.ISO_A4.asLandscape()).setColorMode(PrintAttributes.COLOR_MODE_COLOR).build());
            } catch(Exception e) { Toast.makeText(this,"سرویس چاپ در دسترس نیست.",Toast.LENGTH_LONG).show(); }
        });
    }
    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        LinearLayout layout=new LinearLayout(this); layout.setOrientation(LinearLayout.VERTICAL); layout.setFitsSystemWindows(true); layout.setBackgroundColor(Color.WHITE); setContentView(layout);
        progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal); layout.addView(progress,new LinearLayout.LayoutParams(-1,8));
        error=new LinearLayout(this);error.setOrientation(1);error.setPadding(24,24,24,24);
        TextView label=new TextView(this);label.setText("اتصال به سامانه برقرار نشد. اینترنت را بررسی کنید.");error.addView(label);
        Button retry=new Button(this);retry.setText("تلاش مجدد");retry.setOnClickListener(v->{error.setVisibility(View.GONE);web.setVisibility(View.VISIBLE);web.loadUrl(HOME);});error.addView(retry);layout.addView(error);error.setVisibility(View.GONE);
        web=new WebView(this);layout.addView(web,new LinearLayout.LayoutParams(-1,0,1));
        WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);s.setCacheMode(WebSettings.LOAD_NO_CACHE);s.setUserAgentString(s.getUserAgentString()+" HSEToolsAndroid/1.4");s.setSupportMultipleWindows(false);
        CookieManager.getInstance().setAcceptCookie(true);CookieManager.getInstance().setAcceptThirdPartyCookies(web,false);
        web.setWebChromeClient(new WebChromeClient(){@Override public void onProgressChanged(WebView v,int p){progress.setProgress(p);progress.setVisibility(p==100?View.GONE:View.VISIBLE);}});
        web.setWebViewClient(new WebViewClient(){
            @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){
                Uri u=r.getUrl(); if(!r.isForMainFrame()) return !allowed(u);
                if(allowed(u)){if("/tools/".equals(u.getPath())&&"1".equals(u.getQueryParameter("native_print"))){printReport();return true;}return false;}
                if("https".equals(u.getScheme())){try{startActivity(new Intent(Intent.ACTION_VIEW,u));}catch(Exception ignored){}}return true;
            }
            @Override public void onReceivedError(WebView v,WebResourceRequest r,WebResourceError e){if(r.isForMainFrame()){error.setVisibility(View.VISIBLE);web.setVisibility(View.GONE);}}
            @Override public void onReceivedHttpError(WebView v,WebResourceRequest r,WebResourceResponse e){if(r.isForMainFrame()&&e.getStatusCode()>=500){error.setVisibility(View.VISIBLE);web.setVisibility(View.GONE);}}
            @Override public void onPageFinished(WebView v,String url){CookieManager.getInstance().flush();}
        });
        if(saved==null||web.restoreState(saved)==null)web.loadUrl(HOME);
    }
    @Override protected void onSaveInstanceState(Bundle out){web.saveState(out);super.onSaveInstanceState(out);}
    @Override protected void onPause(){CookieManager.getInstance().flush();super.onPause();}
    @Override public void onBackPressed(){if(web.canGoBack())web.goBack();else super.onBackPressed();}
    @Override protected void onDestroy(){web.destroy();super.onDestroy();}
}