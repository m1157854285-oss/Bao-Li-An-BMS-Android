package io.bmsride.monitor;
import android.location.Location;import android.os.SystemClock;import org.json.*;import java.util.UUID;
final class Rev10Parking {
 final Rev7Engine e; final ParkingLogic logic=new ParkingLogic(); double lastSoc=Double.NaN; String lastDevice="";
 Rev10Parking(Rev7Engine e){this.e=e;}
 static ParkingLogic.Point point(Location l){return l==null||!l.hasAccuracy()?null:new ParkingLogic.Point(l.getLatitude(),l.getLongitude(),l.getAccuracy(),l.getElapsedRealtimeNanos()/1000000L,l.getTime());}
 void observe(Location l){try{JSONObject j=e.s.snapshot();if(j.optBoolean("bmsValid")&&!e.active().isEmpty()){lastDevice=e.active();lastSoc=j.optDouble("soc");}logic.observe(e.active(),point(l),l.hasSpeed()?l.getSpeed()*3.6:Double.NaN,j.optDouble("current"),j.optBoolean("bmsValid"),e.s.gps,SystemClock.elapsedRealtime());}catch(Exception x){e.failure="停车定位: "+x.getMessage();}}
 void confirm(String why){try{ParkingLogic.Point p=logic.confirm(e.scope(),SystemClock.elapsedRealtime());if(p!=null)save(p,e.scope(),why,e.scope().equals(lastDevice)?lastSoc:Double.NaN);}catch(Exception x){e.failure="停车保存: "+x.getMessage();}}
 JSONObject save(ParkingLogic.Point p,String dev,String why,double soc)throws JSONException{if(p==null||!p.valid())throw new IllegalArgumentException("定位无效");JSONObject j=new JSONObject().put("lat",p.lat).put("lon",p.lon).put("accuracy",p.accuracy).put("reason",why).put("soc",Rev7Engine.n(soc)).put("floor","").put("note","").put("at",p.wall).put("device",dev).put("id",UUID.randomUUID().toString());e.db.put(j.getString("id"),"parking",dev,p.wall,j);return j;}
 String selectedDevice(){if(!e.scope().equals("unassigned"))return e.scope();JSONObject j=e.db.list("parking",null,1).optJSONObject(0);return j==null?"unassigned":j.optString("device","unassigned");}
 JSONObject latest(){return e.db.list("parking",selectedDevice(),1).optJSONObject(0);}
 void edit(JSONObject j,String floor,String note)throws JSONException{j.put("floor",floor).put("note",note);e.db.put(j.getString("id"),"parking",j.getString("device"),j.getLong("at"),j);}
}
