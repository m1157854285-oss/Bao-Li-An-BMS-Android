package io.bmsride.monitor;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.RemoteViews;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Native RemoteViews widget: compact and expanded using the same cached service sample. */
public class RideWidget extends AppWidgetProvider {
 private static final int GREEN=0xff54df9d, AMBER=0xffffc66d, RED=0xffff8b8b, MUTED=0xff9aadc4;
 static void publish(Context c,JSONObject j){
  c.getSharedPreferences("widget",0).edit().putString("data",j.toString()).putLong("at",System.currentTimeMillis()).putBoolean("stopped",false).apply();
  refresh(c);
 }
 static void stopped(Context c){
  c.getSharedPreferences("widget",0).edit().putBoolean("stopped",true).apply();refresh(c);
 }
 static void refresh(Context c){
  AppWidgetManager m=AppWidgetManager.getInstance(c);
  int[] ids=m.getAppWidgetIds(new ComponentName(c,RideWidget.class));
  if(ids.length>0)refresh(c,m,ids);
 }
 private static void refresh(Context c,AppWidgetManager m,int[] ids){
  SharedPreferences p=c.getSharedPreferences("widget",0);
  JSONObject j;try{j=new JSONObject(p.getString("data","{}"));}catch(Exception ex){j=new JSONObject();}
  long at=p.getLong("at",0),now=System.currentTimeMillis();
  boolean fresh=WidgetDisplay.fresh(at,now,p.getBoolean("stopped",false));
  for(int id:ids){
   Bundle o=m.getAppWidgetOptions(id);
   int minW=o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH,180),minH=o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT,100);
   int maxW=o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH,minW),maxH=o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT,minH);
   boolean landscape=WidgetDisplay.expanded(maxW,minH),portrait=WidgetDisplay.expanded(minW,maxH);
   RemoteViews v=render(c,j,at,fresh,portrait);
   if(landscape!=portrait)v=new RemoteViews(render(c,j,at,fresh,landscape),v);
   m.updateAppWidget(id,v);
  }
 }
 private static RemoteViews render(Context c,JSONObject j,long at,boolean fresh,boolean expanded){
  boolean bms=fresh&&j.optBoolean("bmsValid"),gps=fresh&&j.optBoolean("gpsValid");
  double soc=WidgetDisplay.soc(bms,j.optDouble("soc"));
  // A retained estimate may still be useful, but must be labeled separately.
  double range=WidgetDisplay.nonnegative(bms,j.optDouble("range"));
  double speed=WidgetDisplay.nonnegative(gps,j.optDouble("speed"));
  float low=c.getSharedPreferences("rev7",0).getFloat("low_soc",20);
  int socColor=Double.isFinite(soc)?(soc<=low?RED:GREEN):MUTED;
  RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.ride_widget);
  v.setTextViewText(R.id.widget_status,WidgetDisplay.status(at,fresh,bms));
  v.setTextColor(R.id.widget_status,bms?GREEN:fresh?AMBER:MUTED);
  v.setTextViewText(R.id.widget_soc,WidgetDisplay.metric(soc,1,"%"));
  v.setTextColor(R.id.widget_soc,socColor);
  v.setProgressBar(R.id.widget_soc_bar,1000,WidgetDisplay.progress(soc),false);
  v.setTextViewText(R.id.widget_range_label,Double.isFinite(range)&&!j.optBoolean("rangeCurrent")?"上次续航":"预计续航");
  v.setTextViewText(R.id.widget_range,WidgetDisplay.metric(range,0," km"));
  v.setTextViewText(R.id.widget_speed,"车速 "+WidgetDisplay.metric(speed,0," km/h"));
  v.setTextViewText(R.id.widget_time,at>0?"采样 "+sampleTime(at):"暂无采样");
  v.setViewVisibility(R.id.widget_more,expanded?View.VISIBLE:View.GONE);
  v.setTextViewText(R.id.widget_voltage,WidgetDisplay.metric(WidgetDisplay.nonnegative(bms,j.optDouble("voltage")),1," V"));
  v.setTextViewText(R.id.widget_current,WidgetDisplay.metric(WidgetDisplay.value(bms,j.optDouble("current")),1," A"));
  v.setTextViewText(R.id.widget_power,WidgetDisplay.metric(Math.abs(WidgetDisplay.value(bms,j.optDouble("power"))),0," W"));
  double delta=WidgetDisplay.nonnegative(bms,j.optDouble("delta"));
  v.setTextViewText(R.id.widget_delta,WidgetDisplay.metric(delta,3," V"));
  v.setTextColor(R.id.widget_delta,Double.isFinite(delta)&&delta>=c.getSharedPreferences("rev7",0).getFloat("delta",.1f)-.0000001?RED:0xffedf2fa);
  v.setTextViewText(R.id.widget_trip,WidgetDisplay.metric(WidgetDisplay.nonnegative(fresh,j.optDouble("km")),1," km"));
  v.setTextViewText(R.id.widget_total,WidgetDisplay.metric(WidgetDisplay.nonnegative(at>0,j.optDouble("totalKm")),1," km"));
  Intent open=new Intent(c,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP);
  v.setOnClickPendingIntent(R.id.widget_root,PendingIntent.getActivity(c,32,open,PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT));
  return v;
 }
 private static String sampleTime(long at){
  SimpleDateFormat day=new SimpleDateFormat("yyyy-MM-dd",Locale.CHINA);Date d=new Date(at);
  return new SimpleDateFormat(day.format(d).equals(day.format(new Date()))?"HH:mm:ss":"MM-dd HH:mm",Locale.CHINA).format(d);
 }
 @Override public void onUpdate(Context c,AppWidgetManager m,int[] ids){refresh(c,m,ids);}
 @Override public void onAppWidgetOptionsChanged(Context c,AppWidgetManager m,int id,Bundle options){refresh(c,m,new int[]{id});}
}
