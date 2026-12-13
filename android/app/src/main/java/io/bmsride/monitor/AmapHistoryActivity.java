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
import org.json.JSONObject;
import java.util.Locale;

/** Direct, official no-key web map for the exact selected ride. */
public final class AmapHistoryActivity extends Activity {
 static final String NOTICE="点击详情与道路地图即请求高德联网，发送历史区域中心或规划起终点；可选择离线详情，不发送坐标。";
 private static final String PRIVACY="https://lbs.amap.com/pages/privacy/";
 private static final int BG=0xff0a121f,CARD=0xff17283b,FG=0xffedf2fa,MUT=0xffa2b3c8,BLUE=0xff38bdf8;
 private final Handler handler=new Handler(Looper.getMainLooper());
 private FrameLayout host; private TextView status,caption,summary,partLabel; private WebView web;
 private final TextView[] modeButtons=new TextView[5];
 private LinearLayout partControls,webControls; private TextView previous,next,toggle;
 private HistoryRoute route; private HistoryPlan plan; private int mode,partIndex; private boolean segmented,failed; private String url;
 private final Runnable timeout=()->{if(web!=null)status.setText("网页加载超时或仍在加载。可重试、浏览器打开或切换实测轨迹。");};
 static void open(Activity a,JSONObject ride){
  String id=ride==null?"":ride.optString("id","");
  if(id.isEmpty()){Toast.makeText(a,"这条记录缺少行程编号，请刷新历史后重试。",Toast.LENGTH_LONG).show();return;}
  // Only the ID travels through the Intent. Large paths remain in the local database.
  a.startActivity(new Intent(a,AmapHistoryActivity.class).putExtra("ride_id",id));
 }
 @Override protected void onCreate(Bundle state){super.onCreate(state);getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
  LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(8),dp(4),dp(8),dp(4));root.setBackgroundColor(BG);setContentView(root);
  LinearLayout bar=new LinearLayout(this);bar.setGravity(Gravity.CENTER_VERTICAL);bar.addView(button("‹ 返回",this::finish));TextView title=text("骑行详情 · 高德地图",17,FG);title.setGravity(Gravity.CENTER);bar.addView(title,new LinearLayout.LayoutParams(0,-2,1));bar.addView(button("隐私说明",this::privacy));root.addView(bar);
  summary=text("读取所选历史行程…",13,FG);summary.setPadding(dp(3),dp(5),dp(3),dp(2));root.addView(summary);
  LinearLayout modes=new LinearLayout(this);String[] names={"区域地图","电动车","自行车","步行","实测轨迹"};for(int i=0;i<names.length;i++){final int n=i;modeButtons[i]=button(names[i],()->select(n));addWeighted(modes,modeButtons[i]);}root.addView(modes);
  caption=text("",12,MUT);caption.setPadding(dp(3),dp(5),dp(3),dp(3));root.addView(caption);
  partControls=new LinearLayout(this);partControls.setGravity(Gravity.CENTER_VERTICAL);previous=button("‹ 上一段",()->step(-1));next=button("下一段 ›",()->step(1));toggle=button("分段规划",this::toggleParts);partLabel=text("",12,FG);partLabel.setGravity(Gravity.CENTER);addWeighted(partControls,previous);partControls.addView(partLabel,new LinearLayout.LayoutParams(0,-2,1));addWeighted(partControls,next);addWeighted(partControls,toggle);root.addView(partControls);
  status=text("",12,MUT);status.setPadding(dp(3),dp(3),dp(3),dp(3));root.addView(status);
  host=new FrameLayout(this);host.setBackgroundColor(CARD);root.addView(host,new LinearLayout.LayoutParams(-1,0,1));
  webControls=new LinearLayout(this);addWeighted(webControls,button("加载 / 重试",()->request(false)));addWeighted(webControls,button("浏览器打开",()->request(true)));root.addView(webControls);
  try{
   JSONObject ride;Rev7Store db=new Rev7Store(this);try{ride=db.findRide(getIntent().getStringExtra("ride_id"));}finally{db.close();}
   if(ride==null)throw new IllegalArgumentException("missing ride");
   double km=ride.optDouble("km");String kmLabel=Double.isFinite(km)?String.format(Locale.CHINA,"%.2f km",km):"—";
   summary.setText(DetailUi.time(ride.optLong("at"))+"  ·  "+kmLabel+"  ·  "+RideMath.duration(ride.optLong("rideMs")));
   route=HistoryRouteJson.read(ride.optJSONArray("path"));if(route.count==0){mode=4;request(false);return;}
   plan=new HistoryPlan(route,km);
   mode=state==null?plan.defaultMode():state.getInt("mode",plan.defaultMode());
   if(mode<0||mode>4)mode=plan.defaultMode();
   segmented=state!=null&&state.getBoolean("segmented");if(!plan.fullAllowed)segmented=true;
   partIndex=state==null?0:Math.max(0,Math.min(plan.parts.size()-1,state.getInt("part",0)));
   if(isPlan()&&!canUsePlan())mode=0;
   request(false);
  }catch(Exception ex){route=null;plan=null;summary.setText("无法读取所选历史记录");mode=4;request(false);}
 }
 @Override protected void onSaveInstanceState(Bundle out){super.onSaveInstanceState(out);out.putInt("mode",mode);out.putBoolean("segmented",segmented);out.putInt("part",partIndex);}
 private int dp(int d){return Math.round(d*getResources().getDisplayMetrics().density);}
 private TextView text(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);return t;}
 private GradientDrawable surface(int color){GradientDrawable bg=new GradientDrawable();bg.setColor(color);bg.setCornerRadius(dp(9));return bg;}
 private TextView button(String label,Runnable click){TextView t=text(label,13,BLUE);t.setGravity(Gravity.CENTER);t.setPadding(dp(3),dp(8),dp(3),dp(8));t.setMinHeight(dp(42));t.setBackground(surface(CARD));t.setOnClickListener(v->click.run());return t;}
 private void addWeighted(LinearLayout row,View v){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(dp(2),dp(3),dp(2),0);row.addView(v,lp);}
 private boolean isPlan(){return mode>=1&&mode<=3;}
 private boolean canUsePlan(){return plan!=null&&(plan.fullAllowed||!plan.parts.isEmpty());}
 private void select(int n){if(n!=4&&plan==null)return;if(n>=1&&n<=3&&!canUsePlan()){Toast.makeText(this,"没有可规划的有效起终点，请查看区域地图或实测轨迹。",Toast.LENGTH_SHORT).show();return;}if(mode==n)return;mode=n;if(plan!=null&&!plan.fullAllowed)segmented=true;request(false);}
 private void step(int delta){if(!isPlan()||plan==null||!segmented)return;int i=partIndex+delta;if(i>=0&&i<plan.parts.size()){partIndex=i;request(false);}}
 private void toggleParts(){if(plan==null||!plan.fullAllowed||plan.parts.isEmpty())return;segmented=!segmented;partIndex=0;request(false);}
 private String modeLabel(){return new String[]{"区域地图","电动车规划","自行车规划","步行规划","实测GPS轨迹"}[mode];}
 private void updateControls(){
  for(int i=0;i<modeButtons.length;i++){boolean enabled=i==4||(plan!=null&&(i==0||canUsePlan()));modeButtons[i].setEnabled(enabled);modeButtons[i].setAlpha(enabled?1f:.4f);modeButtons[i].setBackground(surface(i==mode?0xff164e63:CARD));}
  boolean planning=isPlan()&&canUsePlan();partControls.setVisibility(planning?View.VISIBLE:View.GONE);webControls.setVisibility(plan!=null&&mode!=4?View.VISIBLE:View.GONE);
  if(!planning)return;
  boolean parts=segmented&&!plan.parts.isEmpty();previous.setVisibility(parts?View.VISIBLE:View.GONE);next.setVisibility(parts?View.VISIBLE:View.GONE);
  previous.setEnabled(parts&&partIndex>0);previous.setAlpha(previous.isEnabled()?1f:.4f);next.setEnabled(parts&&partIndex+1<plan.parts.size());next.setAlpha(next.isEnabled()?1f:.4f);
  partLabel.setText(parts?"第 "+(partIndex+1)+"/"+plan.parts.size()+" 段":"整程起终点");toggle.setVisibility(plan.fullAllowed&&!plan.parts.isEmpty()?View.VISIBLE:View.GONE);toggle.setText(parts?"整程规划":"分段规划");
 }
 private void privacy(){new AlertDialog.Builder(this).setTitle("地图联网说明").setMessage("点击道路地图即请求高德联网。区域地图发送历史区域中心；规划发送所选整程或分段起终点。网页可能处理 IP、设备及网络信息。不上传完整 GPS 轨迹、BMS 数据或历史数据库；不申请实时定位。切换实测轨迹或从历史进入离线详情不需要联网。\n隐私政策："+PRIVACY).setNegativeButton("关闭",null).setPositiveButton("高德隐私政策",(d,w)->browser(PRIVACY)).show();}
 private void request(boolean external){
  updateControls();
  if(mode==4||plan==null){if(external)return;dispose();url=null;host.removeAllViews();caption.setText("实测 GPS · 不联网、不补造道路");if(route==null||route.count==0){status.setText("此行程没有可用的历史 GPS 坐标，无法显示地图。");return;}status.setText(route.segments.size()+" 个连续轨迹段 · 断点不连线");LinearLayout offline=new LinearLayout(this);offline.setOrientation(LinearLayout.VERTICAL);TextView localStatus=text("",12,MUT);HistoryMapView map=new HistoryMapView(this,route,localStatus,BG,0xff273950);offline.addView(map,new LinearLayout.LayoutParams(-1,0,1));offline.addView(localStatus);LinearLayout tools=new LinearLayout(this);addWeighted(tools,button("−",()->map.zoomBy(-1)));addWeighted(tools,button("＋",()->map.zoomBy(1)));addWeighted(tools,button("查看全程",map::fit));offline.addView(tools);host.addView(offline,new FrameLayout.LayoutParams(-1,-1));return;}
  try{
   if(mode==0){url=plan.track.areaUrl();caption.setText(plan.fullAllowed?"历史区域道路地图 · 实测轨迹可单独查看":plan.reason+" · 显示全程区域，可切换分段规划或实测轨迹");}
   else{
    AmapWebTrack.Point start=plan.track.start,end=plan.track.end;
    if(segmented&&!plan.parts.isEmpty()){HistoryPlan.Part p=plan.parts.get(partIndex);start=p.start;end=p.end;}
    url=AmapWebTrack.planUrl(start,end,new AmapWebUrls.Mode[]{AmapWebUrls.Mode.E_BIKE,AmapWebUrls.Mode.E_BIKE,AmapWebUrls.Mode.BICYCLE,AmapWebUrls.Mode.WALK}[mode]);
    caption.setText(modeLabel()+" · "+(segmented?"当前分段":"整程起终点")+"重新算路，非实测轨迹");
   }
  }catch(Exception ex){dispose();host.removeAllViews();url=null;status.setText("无法生成网页地址，请切换实测轨迹。");return;}
  load(external);
 }
 private void browser(String address){try{Intent i=new Intent(Intent.ACTION_VIEW,Uri.parse(address));i.addCategory(Intent.CATEGORY_BROWSABLE);startActivity(Intent.createChooser(i,"选择浏览器"));}catch(Exception ex){status.setText("无法打开浏览器，请返回离线轨迹。");}}
 private static boolean allowed(Uri uri){if(!"https".equalsIgnoreCase(uri.getScheme()))return false;String h=uri.getHost();return "www.amap.com".equalsIgnoreCase(h)||"m.amap.com".equalsIgnoreCase(h)||"map.amap.com".equalsIgnoreCase(h)||"uri.amap.com".equalsIgnoreCase(h);}
 private void load(boolean external){
  if(external){browser(url);return;}
  dispose();host.removeAllViews();failed=false;status.setText("正在加载"+modeLabel()+"…（可返回离线轨迹）");
  try{
   WebView active=new WebView(this);web=active;host.addView(active,new FrameLayout.LayoutParams(-1,-1));
   WebSettings s=active.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);s.setGeolocationEnabled(false);s.setJavaScriptCanOpenWindowsAutomatically(false);s.setSupportMultipleWindows(false);s.setSafeBrowsingEnabled(true);
   active.setWebChromeClient(new WebChromeClient(){@Override public void onGeolocationPermissionsShowPrompt(String origin,GeolocationPermissions.Callback callback){callback.invoke(origin,false,false);}@Override public void onPermissionRequest(PermissionRequest request){request.deny();}});
   active.setWebViewClient(new WebViewClient(){
    @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){if(!r.isForMainFrame())return !"https".equalsIgnoreCase(r.getUrl().getScheme());return !allowed(r.getUrl());}
    @Override public boolean shouldOverrideUrlLoading(WebView v,String u){return !allowed(Uri.parse(u));}
    @Override public void onPageStarted(WebView v,String u,android.graphics.Bitmap icon){if(web!=v)return;failed=false;handler.removeCallbacks(timeout);handler.postDelayed(timeout,25000);status.setText("正在加载"+modeLabel()+"…");}
    @Override public void onPageFinished(WebView v,String u){if(web!=v||failed)return;handler.removeCallbacks(timeout);status.setText(modeLabel()+" · "+route.count+" 个本机有效点。若白屏可用浏览器打开。");}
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
