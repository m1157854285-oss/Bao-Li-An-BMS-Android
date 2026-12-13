package io.bmsride.monitor;
import java.util.ArrayList;
import java.util.List;
/** Preserve recorded breaks; invalid samples terminate a segment. No road snapping. */
final class HistoryRoute {
 static final class Point {final double lat,lon;Point(double lat,double lon){this.lat=lat;this.lon=lon;}}
 final List<List<Point>> segments=new ArrayList<>();
 private List<Point> current; int count;
 void add(double lat,double lon,boolean cut){
  if(!MapProjection.valid(lat,lon)){current=null;return;}
  if(cut||current==null){current=new ArrayList<>();segments.add(current);}
  current.add(new Point(lat,lon));count++;
 }
}
