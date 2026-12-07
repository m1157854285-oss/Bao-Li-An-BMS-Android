package io.bmsride.monitor;
import android.app.*;import android.content.*;import android.os.*;import android.location.*;import org.json.*;import java.util.*;
@SuppressWarnings("MissingPermission") public class MonitorService extends Service implements Ble.Listener,LocationListener {
 Rev7Engine rev7;
 final Handler h=new Handler(Looper.getMainLooper()); final Local binder=new Local(); Ble ble; Protocol.Battery battery; String status="未连接"; long gpsAt=0,gpsSessionStart=0; final RideClock rideClock=new RideClock(); double speed=Double.NaN,acc=Double.NaN; SharedPreferences ridePrefs; Odometer mileage; AutoGps autoGps; boolean gpsListening=false,autoSession=false; final GpsFilter gpsFilter=new GpsFilter(); LocationManager loc; final TripEnergy energy=new TripEnergy(); final RangeEstimate rangeEstimate=new RangeEstimate(); String rangeDevice=""; boolean gps=false; double capacityOverride=Double.NaN; final TripHistory history=new TripHistory(); 
 public class Local extends Binder{MonitorService service(){return MonitorService.this;}}
 public IBinder onBind(Intent i){return binder;}
 public void onCreate(){super.onCreate();ridePrefs=getSharedPreferences("bms",MODE_PRIVATE);mileage=new Odometer(Double.longBitsToDouble(ridePrefs.getLong("total_km_bits",0L)));autoGps=new AutoGps(ridePrefs.getBoolean("auto_gps",false));capacityOverride=getSharedPreferences("bms",MODE_PRIVATE).getFloat("capacity",Float.NaN);ble=new Ble(this,this);loc=getSystemService(LocationManager.class);NotificationManager nm=getSystemService(NotificationManager.class);nm.createNotificationChannel(new NotificationChannel("monitor","BMS 监测",NotificationManager.IMPORTANCE_LOW));rev7=new Rev7Engine(this);h.post(loop);h.post(poll);}
 public int onStartCommand(Intent i,int flags,int id){Notification n=new Notification.Builder(this,"monitor").setSmallIcon(android.R.drawable.ic_menu_compass).setContentTitle("保锂安").setContentText("正在监测 · 点击打开").setContentIntent(PendingIntent.getActivity(this,0,new Intent(this,MainActivity.class),PendingIntent.FLAG_IMMUTABLE)).build();startForeground(1,n);ble.autoConnectLast();return START_NOT_STICKY;}
 public void status(String s){status=s;}
 public void data(Protocol.Battery b){battery=b;if(rev7!=null)rev7.linkData(b!=null);if(b==null){energy.breakInterval();if(autoGps!=null){autoGps.connection(false);if(autoSession)stopGps();}}}
 boolean autoLink(){return ble!=null&&ble.connected&&ble.dataFrames>0;}
 void setAutoGps(boolean enabled){autoGps.setEnabled(enabled);ridePrefs.edit().putBoolean("auto_gps",enabled).apply();reconcileAutoGps();}
 void reconcileAutoGps(){autoGps.connection(autoLink());if(autoSession&&(!autoGps.enabled()||!autoGps.connected()))stopGps();if(!gpsListening&&autoGps.shouldArm())startListening(true);}
 void startListening(boolean automatic){
  if(gpsListening)return;
  try{invalidateGps();autoSession=automatic;gpsSessionStart=SystemClock.elapsedRealtime();gpsListening=true;loc.requestLocationUpdates(LocationManager.GPS_PROVIDER,0L,0f,this);rev7.startGnss();if(!automatic)beginRide(gpsSessionStart);}
  catch(RuntimeException e){stopGps();if(automatic)autoGps.manualPause();status="GPS 不可用: "+e.getMessage();}
 }
 void beginRide(long now){gps=true;rideClock.start(now);}
 void enableGps(){if(gps)return;if(gpsListening){autoSession=false;invalidateGps();gpsSessionStart=SystemClock.elapsedRealtime();beginRide(gpsSessionStart);}else startListening(false);}
 void invalidateGps(){speed=Double.NaN;acc=Double.NaN;gpsAt=0;gpsFilter.reset();energy.breakInterval();autoGps.resetMotion();}
 void migrateLegacyMileage(String input){
  if(gpsListening||gps||mileage.trip()>0)throw new IllegalStateException("请先暂停GPS并重置单次里程");
  double target=LegacyMileage.absolute(mileage.total(),input);
  if(!ridePrefs.edit().putLong("total_km_bits",Double.doubleToRawLongBits(target)).commit())throw new IllegalStateException("保存失败，请勿删除旧版数据");
  mileage=new Odometer(target);
 }
 void persistMileage(){ridePrefs.edit().putLong("total_km_bits",Double.doubleToRawLongBits(mileage.total())).apply();}
 void stopGps(){rideClock.pause(SystemClock.elapsedRealtime());gps=false;gpsListening=false;autoSession=false;try{loc.removeUpdates(this);}catch(RuntimeException ignored){}invalidateGps();persistMileage();if(rev7!=null){rev7.stopped();rev7.saveRide(snapshot());}}
 void disableGps(){autoGps.manualPause();stopGps();}
 String autoGpsStatus(){if(!autoGps.enabled())return "关闭";if(gps)return "骑行记录中";if(autoGps.held())return "已暂停 · 可手动开始";if(!autoGps.connected())return "等待电池连接";return "等待有效移动";}
 public void onLocationChanged(Location l){
  long now=SystemClock.elapsedRealtime(),at=l.getElapsedRealtimeNanos()/1000000L;
  if(!gpsListening||!LocationManager.GPS_PROVIDER.equals(l.getProvider())||at<=0||at<gpsSessionStart||at>now)return;
  if(autoSession&&!autoLink()){reconcileAutoGps();return;}
 rev7.raw(l,at);
  double accuracy=l.hasAccuracy()?l.getAccuracy():Double.NaN,mps=l.hasSpeed()?l.getSpeed():Double.NaN,sa=l.hasSpeedAccuracy()?l.getSpeedAccuracyMetersPerSecond():Double.NaN;
  if(gps)history.observeSpeed(GpsFilter.peak(at,now,gpsSessionStart,accuracy,mps,sa));
  if(now-at>GpsFilter.MAX_AGE_MS||at<=gpsAt)return;
  GpsFilter.Result r=gpsFilter.add(at,accuracy,mps,sa);if(!Double.isFinite(r.kmh)){invalidateGps();return;}
  gpsAt=at;
  if(!gps){if(!autoSession||!autoGps.moving(at,r.kmh,sa))return;gpsSessionStart=at;beginRide(now);energy.breakInterval();}
  else if(rev7.motion(l,at,r.kmh)&&mileage.addMeters(r.meters))persistMileage();
  speed=r.kmh;acc=l.getAccuracy();history.observeSpeed(speed);rev7.point(l,at,r.kmh);
 }
 @Override public void onLocationChanged(java.util.List<Location> locations){for(Location l:locations)onLocationChanged(l);}
 public void onProviderEnabled(String p){}public void onProviderDisabled(String p){if(LocationManager.GPS_PROVIDER.equals(p))invalidateGps();}public void onStatusChanged(String p,int s,Bundle b){}
 void resetTrip(){snapshot();rev7.reset();history.clear();energy.clear();mileage.resetTrip();persistMileage();gpsSessionStart=SystemClock.elapsedRealtime();rideClock.reset(gpsSessionStart);invalidateGps();}
 void setCapacity(double ah){capacityOverride=ah;getSharedPreferences("bms",MODE_PRIVATE).edit().putFloat("capacity",(float)ah).apply();}
 static Object num(double x){return Double.isFinite(x)?x:JSONObject.NULL;}
 JSONObject snapshot(){long now=System.currentTimeMillis();Protocol.Battery b=battery;boolean valid=b!=null&&now>=b.time&&now-b.time<=5000;boolean g=gps&&gpsAt>0&&SystemClock.elapsedRealtime()>=gpsAt&&SystemClock.elapsedRealtime()-gpsAt<=GpsFilter.MAX_AGE_MS&&Double.isFinite(speed);double eff=energy.efficiency();double ah=valid?(Double.isFinite(b.ah)?b.ah:capacityOverride*b.soc/100):Double.NaN;String active=ble.g==null?"":ble.g.getDevice().getAddress();if(!active.isEmpty()&&!active.equals(rangeDevice)){if(!rangeDevice.isEmpty()){rangeEstimate.clear();energy.clear();eff=Double.NaN;}rangeDevice=active;}double range=rangeEstimate.update(valid?b.voltage:Double.NaN,ah,eff);try{JSONObject j=new JSONObject();j.put("bmsValid",valid).put("gpsValid",g).put("rideMs",rideClock.elapsed(SystemClock.elapsedRealtime())).put("cycles",valid&&b.cycles>=0?b.cycles:JSONObject.NULL).put("soc",valid?num(b.soc):JSONObject.NULL).put("voltage",valid?num(b.voltage):JSONObject.NULL).put("current",valid?num(b.current):JSONObject.NULL).put("power",valid?num(b.voltage*b.current):JSONObject.NULL).put("ah",num(ah)).put("mos",valid?num(b.mos):JSONObject.NULL).put("delta",valid?num(b.delta()):JSONObject.NULL).put("speed",g?num(speed):JSONObject.NULL).put("km",num(mileage.trip())).put("totalKm",num(mileage.total())).put("autoGps",autoGps.enabled()).put("autoGpsStatus",autoGpsStatus()).put("gpsWaiting",gpsListening&&!gps).put("eff",num(eff)).put("range",num(range)).put("rangeCurrent",rangeEstimate.current()).put("accuracy",g?num(acc):JSONObject.NULL);JSONArray a=new JSONArray();if(valid)for(double c:b.cells)a.put(c);j.put("cells",a).put("maxSpeed",num(history.maxSpeed()));JSONArray ts=new JSONArray();if(valid)for(double t:b.temps)ts.put(num(t));j.put("temps",ts).put("mosFlags",valid&&b.mosFlags>=0?b.mosFlags:JSONObject.NULL).put("alarm",valid&&b.alarm!=null?b.alarm:JSONObject.NULL).put("protection",valid&&b.protection!=null?b.protection:JSONObject.NULL).put("fault",valid&&b.fault!=null?b.fault:JSONObject.NULL);if(rev7!=null)rev7.enrich(j);return j;}catch(Exception ex){return new JSONObject();}}
 final Runnable poll=new Runnable(){public void run(){ble.tick();reconcileAutoGps();if(rev7!=null)rev7.poll();h.postDelayed(this,500);}};
 final Runnable loop=new Runnable(){public void run(){long now=System.currentTimeMillis(),at=SystemClock.elapsedRealtime();boolean gv=gps&&gpsAt>0&&at>=gpsAt&&at-gpsAt<=GpsFilter.MAX_AGE_MS&&Double.isFinite(speed);boolean bv=battery!=null&&now>=battery.time&&now-battery.time<=5000;double watts=bv?Math.max(0,-battery.voltage*battery.current):Double.NaN;energy.add(at,mileage.trip(),gv&&!rev7.autoPaused?watts:Double.NaN);JSONObject sample=snapshot();rev7.update(sample);history.add(at,sample.optDouble("speed",Double.NaN),gv&&bv?sample.optDouble("eff",Double.NaN):Double.NaN);h.postDelayed(this,1000);}};
 public void onDestroy(){h.removeCallbacksAndMessages(null);stopGps();ble.close();if(rev7!=null)rev7.close();super.onDestroy();}
}
