package io.bmsride.monitor;
import java.util.ArrayList;
import java.util.List;
/** Recorded points in original order; breaks are never bridged. No stored coordinate is changed. */
final class HistoryRoute {
 static final class Point {final double lat,lon;Point(double lat,double lon){this.lat=lat;this.lon=lon;}}
 final List<List<Point>> segments=new ArrayList<>();
 private List<Point> current; private Point previous; private long previousAt;
 int count; double meters;
 void add(double lat,double lon,boolean cut){add(lat,lon,cut,0);}
 void add(double lat,double lon,boolean cut,long at){
  if(!MapProjection.valid(lat,lon)){current=null;previous=null;previousAt=0;return;}
  Point p=new Point(lat,lon);
  double distance=previous==null?0:distance(previous,p);
  if(previous!=null&&previousAt>0&&at>0){
   long dt=at-previousAt;
   // A backwards clock or implausible GPS jump is a discontinuity, not a road.
   // A long stop in the same vicinity is not automatically a break.
   if(dt<=0||(dt>30000&&distance>100)||distance>Math.max(100,dt*.05))cut=true;
  }
  if(cut||current==null){current=new ArrayList<>();segments.add(current);}else meters+=distance;
  current.add(p);count++;previous=p;previousAt=at;
 }
 Point last(){return previousValid();}
 private Point previousValid(){if(segments.isEmpty())return null;List<Point> s=segments.get(segments.size()-1);return s.get(s.size()-1);}
 static double distance(Point a,Point b){
  double dLat=Math.toRadians(b.lat-a.lat),dLon=Math.toRadians(b.lon-a.lon);
  double h=Math.pow(Math.sin(dLat/2),2)+Math.cos(Math.toRadians(a.lat))*Math.cos(Math.toRadians(b.lat))*Math.pow(Math.sin(dLon/2),2);
  return 12742000*Math.asin(Math.sqrt(Math.min(1,Math.max(0,h))));
 }
}
