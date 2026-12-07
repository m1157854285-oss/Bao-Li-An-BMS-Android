package io.bmsride.monitor;
/** Pure Java conservative parking candidate tracker. No location permission or vehicle control. */
final class ParkingLogic {
 static final class Point {
  final double lat,lon,accuracy; final long elapsed,wall;
  Point(double lat,double lon,double accuracy,long elapsed,long wall){this.lat=lat;this.lon=lon;this.accuracy=accuracy;this.elapsed=elapsed;this.wall=wall;}
  boolean valid(){return Double.isFinite(lat)&&Math.abs(lat)<=90&&Double.isFinite(lon)&&Math.abs(lon)<=180&&Double.isFinite(accuracy)&&accuracy>=0&&accuracy<=25&&elapsed>0&&wall>0;}
 }
 static double distance(Point a,Point b){double p=Math.toRadians(b.lat-a.lat),q=Math.toRadians(b.lon-a.lon);double h=Math.sin(p/2)*Math.sin(p/2)+Math.cos(Math.toRadians(a.lat))*Math.cos(Math.toRadians(b.lat))*Math.sin(q/2)*Math.sin(q/2);return 6371000*2*Math.asin(Math.sqrt(Math.max(0,Math.min(1,h))));}
 private String device=""; private boolean ridden; private Point first,last,best; private int count;
 void clear(){first=last=best=null;count=0;}
 void reset(){clear();ridden=false;device="";}
 void observe(String dev,Point p,double speed,double amps,boolean bmsFresh,boolean riding,long now){
  if(dev==null||dev.isEmpty()||!dev.equals(device)){reset();device=dev==null?"":dev;}
  if(!riding||!bmsFresh||device.isEmpty()||p==null||!p.valid()||now<p.elapsed||now-p.elapsed>5000||!Double.isFinite(speed)||speed<0||!Double.isFinite(amps)){clear();return;}
  if(speed>=2){ridden=true;clear();return;}
  if(!ridden||speed>=1||Math.abs(amps)>=1||p.accuracy>10){clear();return;}
  if(last!=null&&p.elapsed<=last.elapsed)return;
  if(first==null||last==null||p.elapsed-last.elapsed>5000||distance(first,p)>15){first=best=p;count=0;}
  last=p;count++;if(p.accuracy<=best.accuracy)best=p;
 }
 Point confirm(String dev,long now){if(!device.equals(dev)||!ridden||first==null||last==null||best==null||count<3||last.elapsed-first.elapsed<10000||now<last.elapsed||now-last.elapsed>15000)return null;Point p=best;reset();return p;}
}
