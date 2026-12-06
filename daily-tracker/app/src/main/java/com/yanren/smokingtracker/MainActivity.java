package com.yanren.smokingtracker;
import android.app.Activity;
import android.os.Bundle;
import android.annotation.SuppressLint;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebChromeClient;
import android.webkit.JavascriptInterface;
import android.view.View;
import android.view.WindowManager;
import android.os.Build;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.provider.MediaStore;
import android.widget.Toast;
import java.io.OutputStream;
public class MainActivity extends Activity {
 private WebView webView;
 @SuppressLint({"SetJavaScriptEnabled","JavascriptInterface"})
 @Override public void onCreate(Bundle state) {
  super.onCreate(state);
  getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,WindowManager.LayoutParams.FLAG_FULLSCREEN);
  webView=new WebView(this); webView.setOverScrollMode(View.OVER_SCROLL_NEVER);
  webView.getSettings().setJavaScriptEnabled(true); webView.getSettings().setDomStorageEnabled(true);
  webView.getSettings().setAllowFileAccess(true); webView.getSettings().setAllowContentAccess(true);
  webView.addJavascriptInterface(new CsvBridge(this),"Android");
  webView.setWebViewClient(new WebViewClient()); webView.setWebChromeClient(new WebChromeClient());
  setContentView(webView); webView.loadUrl("file:///android_asset/index.html");
 }
 @Override public void onBackPressed(){if(webView!=null&&webView.canGoBack())webView.goBack();else super.onBackPressed();}
 public static class CsvBridge {
  private final Context context; CsvBridge(Context c){context=c;}
  @JavascriptInterface public void saveCsv(String csv){
   try{
    ContentValues v=new ContentValues(); v.put(MediaStore.Downloads.DISPLAY_NAME,"吸烟记录.csv"); v.put(MediaStore.Downloads.MIME_TYPE,"text/csv");
    if(Build.VERSION.SDK_INT>=29)v.put(MediaStore.Downloads.IS_PENDING,1);
    Uri u=context.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI,v); if(u==null)throw new Exception("无法创建下载文件");
    OutputStream o=context.getContentResolver().openOutputStream(u); o.write(("\uFEFF"+csv).getBytes("UTF-8")); o.close();
    if(Build.VERSION.SDK_INT>=29){ContentValues d=new ContentValues();d.put(MediaStore.Downloads.IS_PENDING,0);context.getContentResolver().update(u,d,null,null);}
    Toast.makeText(context,"已保存到下载目录",Toast.LENGTH_LONG).show();
   }catch(Exception e){Toast.makeText(context,"导出失败："+e.getMessage(),Toast.LENGTH_LONG).show();}
  }
 }
}
