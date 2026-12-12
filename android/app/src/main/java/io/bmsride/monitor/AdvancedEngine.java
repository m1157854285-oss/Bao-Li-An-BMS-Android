package io.bmsride.monitor;
import android.location.Location;
import org.json.*;
import java.io.*;
import java.util.*;
/** Only retained history, charge, alerts and dashboard measurements run in the service. */
final class AdvancedEngine {
 final Rev7Engine e;
 String device="",rideId="",chargeId="";
 long positiveSince=-1,lastBackupCheck;
 double previousTemp=Double.NaN,priorAltKm=Double.NaN,chargeStartDelta=Double.NaN,chargeMaxTemp=Double.NaN,chargeEndDelta=Double.NaN,chargeMaxDelta=Double.NaN,cellSag=Double.NaN;
 boolean charging,wasConnected;
 Rev8Math.BatterySample prev;
 Rev8Math.CapacityLearner capacity;
 Rev8Math.Elevation elevation;
 Rev9Math.ChargerStats charger;
 final Map<String,JSONObject> events=new HashMap<>();
 AdvancedEngine(Rev7Engine e){this.e=e;switchDevice("unassigned");}
 static double d(JSONObject j,String k){return j.optDouble(k,Double.NaN);}
 static Object n(double v){return Rev7Engine.n(v);}
 static double[] arr(JSONArray a){if(a==null)return new double[0];double[] v=new double[a.length()];for(int i=0;i<v.length;i++)v[i]=a.optDouble(i);return v;}
 static double max(double a,double b){return Double.isFinite(a)?Double.isFinite(b)?Math.max(a,b):a:b;}
 void put(String kind,JSONObject j){e.db.put(UUID.randomUUID().toString(),kind,device,System.currentTimeMillis(),j);}
 void switchDevice(String dev){device=dev;wasConnected=false;prev=null;capacity=new Rev8Math.CapacityLearner();cellSag=previousTemp=Double.NaN;positiveSince=-1;charging=false;chargeId="";charger=null;events.clear();resetRide();}
 void resetRide(){elevation=new Rev8Math.Elevation();rideId=e.id;priorAltKm=Double.NaN;}
 void location(Location l,long at,double kmh){if(!e.s.gps||e.autoPaused)return;double k=e.s.mileage.trip();double m=Double.isFinite(priorAltKm)?(k-priorAltKm)*1000:0;priorAltKm=k;elevation.add(at,l.hasAltitude()?l.getAltitude():Double.NaN,l.hasVerticalAccuracy()?l.getVerticalAccuracyMeters():Double.NaN,m);}
 void event(String type,Boolean active,JSONObject sample,long wall)throws JSONException{if(active==null)return;JSONObject j=events.get(type);if(active&&j==null){j=new JSONObject().put("type",type).put("start",wall).put("active",true).put("snapshot",new JSONObject(sample.toString())).put("id",UUID.randomUUID().toString());events.put(type,j);e.db.put(j.getString("id"),"event",device,wall,j);}else if(!active&&j!=null){j.put("active",false).put("end",wall).put("duration",Math.max(0,wall-j.optLong("start")));e.db.put(j.getString("id"),"event",device,j.optLong("start"),j);events.remove(type);}}
 void update(JSONObject j,long t){try{
  boolean b=j.optBoolean("bmsValid"),g=j.optBoolean("gpsValid"),ride=e.s.gps&&!e.autoPaused;
  String dev=e.scope();if(!dev.equals(device))switchDevice(dev);if(!e.id.equals(rideId))resetRide();long wall=System.currentTimeMillis();
  double v=d(j,"voltage"),a=d(j,"current"),soc=d(j,"soc"),speed=d(j,"speed");double[] cs=arr(j.optJSONArray("cells")),ts=arr(j.optJSONArray("temps"));double temp=ts.length>0?ts[0]:Double.NaN;boolean valid=b&&Double.isFinite(v)&&Double.isFinite(a);
  // Capacity CSV export and low-SOC alerts are still exposed. Do not delete their input calculations.
  if(valid){Rev8Math.BatterySample s=new Rev8Math.BatterySample(t,v,a,soc,temp,cs);if(s.valid()){Rev8Math.CapacityObservation obs=capacity.add(s);if(obs!=null)put("capacity",new JSONObject().put("ah",obs.ah).put("temp",obs.temperature).put("drop",obs.socDrop));if(prev!=null)for(int i=0;i<cs.length;i++){double r=Rev8Math.dynamicMilliOhms(prev,s,i);if(Double.isFinite(r))cellSag=max(cellSag,prev.cells[i]-cs[i]);}prev=s;}else{prev=null;capacity.gap();}if(!wasConnected)put("timeline",new JSONObject().put("type","连接电池").put("soc",n(soc)));previousTemp=temp;}
  else{capacity.gap();prev=null;if(wasConnected)put("timeline",new JSONObject().put("type","连接中断"));}
  boolean stationary=g&&speed<1;if(valid&&a>.3&&(!ride||stationary)&&(stationary||!e.s.gpsListening)){if(positiveSince<0)positiveSince=t;}else positiveSince=-1;charging=positiveSince>=0&&t-positiveSince>=30000;
  if(!Objects.equals(chargeId,e.chargeId==null?"":e.chargeId)){chargeId=e.chargeId==null?"":e.chargeId;charger=new Rev9Math.ChargerStats();chargeStartDelta=d(j,"delta");chargeMaxTemp=chargeMaxDelta=chargeEndDelta=Double.NaN;}if(charger==null)charger=new Rev9Math.ChargerStats();if(charging){charger.add(t,v,a,true);chargeEndDelta=d(j,"delta");chargeMaxDelta=max(chargeMaxDelta,chargeEndDelta);for(double x:ts)chargeMaxTemp=max(chargeMaxTemp,x);}else charger.gap();
  double min=Double.NaN;for(double x:cs)min=Double.isFinite(min)?Math.min(min,x):x;boolean watch=valid&&soc<=20&&(min<3.0||d(j,"delta")>=.1||cellSag>=.15);event("低电量负载关注",valid?watch:null,j,wall);event("压差提醒",valid?d(j,"delta")>=e.setting("delta",.1f):null,j,wall);double high=Double.NaN,low=Double.NaN;for(double x:ts)if(Double.isFinite(x)){high=max(high,x);low=Double.isFinite(low)?Math.min(low,x):x;}event("温度提醒",Double.isFinite(high)?high>40||low<0:null,j,wall);event("低电量",valid?soc<=e.setting("low_soc",20):null,j,wall);event("连接中断",!valid&&e.hadValid&&e.disconnectedAt>0&&t-e.disconnectedAt>15000?Boolean.TRUE:valid?Boolean.FALSE:null,j,wall);if(watch&&e.enabled("alerts",true))e.alert("load","低电量负载表现需关注",t);
  wasConnected=valid;
  // Keep existing safety backups, but stop retired curve/sample writes, parking, target and auto-end tasks.
  if(t-lastBackupCheck>=60000){lastBackupCheck=t;if(e.enabled("auto_backup",true)&&wall-e.p.getLong("backup_wall",0)>=86400000L)backupAsync();}
 }catch(Exception ex){e.failure="历史与充电统计: "+ex.getClass().getSimpleName()+": "+ex.getMessage();}}
 void backupAsync(){long wall=System.currentTimeMillis();e.p.edit().putLong("backup_wall",wall).apply();new Thread(()->{try{File dir=new File(e.s.getFilesDir(),"backups");dir.mkdirs();File f=new File(dir,"backup-"+wall+".json");JSONObject b=e.backupObject();try(FileOutputStream os=new FileOutputStream(f)){os.write(b.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));}File[] list=dir.listFiles();if(list!=null){Arrays.sort(list,Comparator.comparing(File::getName).reversed());for(int i=7;i<list.length;i++)list[i].delete();}}catch(Exception ex){e.p.edit().remove("backup_wall").apply();}},"bms-backup").start();}
 void enrichRide(JSONObject j)throws JSONException{j.put("ascent",n(elevation.ascent())).put("temp",n(previousTemp));}
 void enrichCharge(JSONObject j)throws JSONException{j.put("startDelta",n(chargeStartDelta)).put("endDelta",n(chargeEndDelta)).put("maxDelta",n(chargeMaxDelta)).put("maxTemp",n(chargeMaxTemp));if(charger!=null)j.put("meanW",n(charger.averageW())).put("meanA",n(charger.meanA())).put("stdA",n(charger.currentStdA()));}
}
