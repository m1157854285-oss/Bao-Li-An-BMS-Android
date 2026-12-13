package io.bmsride.monitor;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.webkit.*;
import android.widget.*;
import org.json.JSONArray;

/** Official no-key AMap web page. Actual GPS remains in the offline history view. */
public final class AmapHistoryActivity extends Activity {
 private static final String PRIVACY="https://lbs.amap.com/pages/privacy/";
 private static final int BG=0xff0a121f,CARD=0xff17283b,FG=0xffedf2fa,MUT=0xffa2b3c8,BLUE=0xff38bdf8;
 private final Handler handler=new Handler(Looper.getMainLooper());
 private FrameLayout host; private TextView status,caption; private WebView web;
 private AmapWebTrack.Point start,end,center; private int zoom,count,mode=0;
 private boolean consented,failed; private String url;
 private final Runnable timeout=()->{if(web!=null)status.setText("网页加载超时或仍在加载。可重试、浏览器打开或返回离线轨迹。");};
 static void open(Activity a,JSONArray path){
  try{
   HistoryRoute route=new HistoryRoute();
   if(path!=null)for(int i=0;i<path.length();i++){JSONArray p=path.optJSONArray(i);route.add(p==null?Double.NaN:p.optDouble(0),p==null?Double.NaN:p.optDouble(1),p==null||p.optBoolean(4));}
   AmapWebTrack t=AmapWebTrack.from(route);
   // Pass only the two endpoints and map viewport, never a whole recorded track.
   a.startActivity(new Intent(a,AmapHistoryActivity.class).putExtra("points",new double[]{t.start.lat,t.start.lon,t.end.lat,t.end.lon,t.center.lat,t.center.lon}).putExtra("zoom",t.zoom).putExtra("count",t.count));
  }catch(Exception ex){Toast.makeText(a,"没有有效 GPS 坐标或无法打开地图，请查看离线轨迹",Toast.LENGTH_LONG).show();}
 }
 @Override protected void onCreate(Bundle state){super.onCreate(state);getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
  LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(10),dp(6),dp(10),dp(6));root.setBackgroundColor(BG);setContentView(root);
  LinearLayout bar=new LinearLayout(this);bar.setGravity(Gravity.CENTER_VERTICAL);bar.addView(button("‹ 返回",this::finish));TextView title=text("高德网页地图 · 免 Key",17,FG);title.setGravity(Gravity.CENTER);bar.addView(title,new LinearLayout.LayoutParams(0,-2,1));root.addView(bar);
  caption=text("原始 GPS 轨迹保留在骑行详情；规划路线不是实测轨迹。",12,MUT);caption.setPadding(dp(3),dp(5),dp(3),dp(5));root.addView(caption);
  LinearLayout modes=new LinearLayout(this);String[] names={"区域地图","电动车","自行车","步行"};for(int i=0;i<names.length;i++){final int n=i;addWeighted(modes,button(names[i],()->select(n)));}root.addView(modes);
  status=text("读取历史坐标…",12,MUT);status.setPadding(dp(3),dp(5),dp(3),dp(5));root.addView(status);
  host=new FrameLayout(this);host.setBackgroundColor(CARD);root.addView(host,new LinearLayout.LayoutParams(-1,0,1));
  LinearLayout controls=new LinearLayout(this);addWeighted(controls,button("加载 / 重试",()->request(false)));addWeighted(controls,button("浏览器打开",()->request(true)));root.addView(controls);
  try{double[] p=getIntent().getDoubleArrayExtra("points");if(p==null||p.length!=6)throw new IllegalArgumentException();start=new AmapWebTrack.Point(p[0],p[1]);end=new AmapWebTrack.Point(p[2],p[3]);center=new AmapWebTrack.Point(p[4],p[5]);zoom=getIntent().getIntExtra("zoom",14);count=getIntent().getIntExtra("count",0);if(count<=0)throw new IllegalArgumentException();}
  catch(Exception ex){start=null;status.setText("没有有效 GPS 坐标，请返回骑行详情。");return;}
  mode=state==null?0:state.getInt("mode",0);if(mode<0||mode>3||(mode!=0&&!AmapWebTrack.canPlan(start,end)))mode=0;
  request(false);
 }
 @Override protected void onSaveInstanceState(Bundle out){super.onSaveInstanceState(out);out.putInt("mode",mode);}
 private int dp(int d){return Math.round(d*getResources().getDisplayMetrics().density);}
 private TextView text(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);return t;}
 private TextView button(String label,Runnable click){TextView t=text(label,13,BLUE);t.setGravity(Gravity.CENTER);t.setPadding(dp(4),dp(9),dp(4),dp(9));t.setMinHeight(dp(44));GradientDrawable bg=new GradientDrawable();bg.setColor(CARD);bg.setCornerRadius(dp(9));t.setBackground(bg);t.setOnClickListener(v->click.run());return t;}
 private void addWeighted(LinearLayout row,View v){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(dp(2),dp(4),dp(2),0);row.addView(v,lp);}
 private void select(int n){if(start==null)return;if(n!=0&&!AmapWebTrack.canPlan(start,end)){Toast.makeText(this,"起终点重合或相距不足10米，无法代表完整环线，请查看原始GPS轨迹。",Toast.LENGTH_LONG).show();return;}mode=n;request(false);}
 private String modeLabel(){return new String[]{"区域地图","电动车规划","自行车规划","步行规划"}[mode];}
 private void request(boolean external){
  if(start==null)return;
  try{url=mode==0?AmapWebTrack.mapUrl(center,zoom):AmapWebTrack.planUrl(start,end,new AmapWebUrls.Mode[]{AmapWebUrls.Mode.E_BIKE,AmapWebUrls.Mode.E_BIKE,AmapWebUrls.Mode.BICYCLE,AmapWebUrls.Mode.WALK}[mode]);}
  catch(Exception ex){status.setText("无法生成网页地址，请返回离线轨迹。");return;}
  caption.setText(modeLabel()+" · "+(mode==0?"仅查看历史区域道路，不绘制实测线。":"高德重新算路，非历史实测路线。"));
  if(consented){load(external);return;}
  new AlertDialog.Builder(this).setTitle("高德网页地图隐私说明").setMessage("联网查看区域地图将向高德发送历史区域中心坐标；路线规划将发送历史起点、终点坐标。网页还可能处理 IP、设备及网络信息。原始GPS轨迹、BMS数据及历史数据库不上传，本页不申请实时定位权限。坐标仅做近似显示转换，需核对地点。\n\n拒绝后仍可查看本地离线轨迹。\n隐私政策："+PRIVACY)
   .setNegativeButton("不同意",(d,w)->status.setText("未同意联网，返回可查看原始GPS轨迹。"))
   .setNeutralButton("隐私政策",(d,w)->browser(PRIVACY))
   .setPositiveButton("同意并打开",(d,w)->{consented=true;load(external);}).show();
 }
 private void browser(String address){try{Intent i=new Intent(Intent.ACTION_VIEW,Uri.parse(address));i.addCategory(Intent.CATEGORY_BROWSABLE);startActivity(Intent.createChooser(i,"选择浏览器"));}catch(Exception ex){status.setText("无法打开浏览器，请返回离线轨迹。");}}
 private static boolean allowed(Uri uri){if(!"https".equalsIgnoreCase(uri.getScheme()))return false;String h=uri.getHost();return "www.amap.com".equalsIgnoreCase(h)||"m.amap.com".equalsIgnoreCase(h)||"map.amap.com".equalsIgnoreCase(h)||"uri.amap.com".equalsIgnoreCase(h);}
 private void load(boolean external){
  if(external){browser(url);return;}
  dispose();failed=false;status.setText("正在加载"+modeLabel()+"…（可返回离线轨迹）");
  try{
   WebView active=new WebView(this);web=active;host.addView(active,new FrameLayout.LayoutParams(-1,-1));
   WebSettings s=active.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);s.setGeolocationEnabled(false);s.setJavaScriptCanOpenWindowsAutomatically(false);s.setSupportMultipleWindows(false);s.setSafeBrowsingEnabled(true);
   active.setWebChromeClient(new WebChromeClient(){@Override public void onGeolocationPermissionsShowPrompt(String origin,GeolocationPermissions.Callback callback){callback.invoke(origin,false,false);}@Override public void onPermissionRequest(PermissionRequest request){request.deny();}});
   active.setWebViewClient(new WebViewClient(){
    @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){if(!r.isForMainFrame())return !"https".equalsIgnoreCase(r.getUrl().getScheme());return !allowed(r.getUrl());}
    @Override public boolean shouldOverrideUrlLoading(WebView v,String u){return !allowed(Uri.parse(u));}
    @Override public void onPageStarted(WebView v,String u,android.graphics.Bitmap icon){if(web!=v)return;failed=false;handler.removeCallbacks(timeout);handler.postDelayed(timeout,25000);status.setText("正在加载"+modeLabel()+"…");}
    @Override public void onPageFinished(WebView v,String u){if(web!=v||failed)return;handler.removeCallbacks(timeout);status.setText(modeLabel()+" · "+count+" 个历史有效点（未上传轨迹）。若白屏可用浏览器打开。");}
    @Override public void onReceivedError(WebView v,WebResourceRequest r,WebResourceError e){if(r.isForMainFrame())error(v);}
    @Override public void onReceivedHttpError(WebView v,WebResourceRequest r,WebResourceResponse response){if(r.isForMainFrame())error(v);}
    @Override public void onReceivedSslError(WebView v,SslErrorHandler h,android.net.http.SslError e){h.cancel();error(v);}
    @Override public boolean onRenderProcessGone(WebView v,RenderProcessGoneDetail d){if(web==v){dispose();status.setText("网页进程已退出，请重试或浏览器打开。");}return true;}
   });
   handler.postDelayed(timeout,25000);active.loadUrl(url);
  }catch(Exception|LinkageError ex){dispose();status.setText("网页组件不可用，请浏览器打开或返回离线轨迹。");}
 }
 private void error(WebView v){if(web!=v)return;failed=true;handler.removeCallbacks(timeout);status.setText("网页加载失败，请检查网络、重试或浏览器打开；离线记录不受影响。");}
 private void dispose(){handler.removeCallbacks(timeout);if(web!=null){WebView old=web;web=null;host.removeView(old);old.stopLoading();old.destroy();}}
 @Override protected void onPause(){if(web!=null)web.onPause();super.onPause();}
 @Override protected void onResume(){super.onResume();if(web!=null)web.onResume();}
 @Override protected void onDestroy(){dispose();super.onDestroy();}
}
