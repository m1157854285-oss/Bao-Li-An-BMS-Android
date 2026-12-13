package io.bmsride.monitor;

import java.util.List;

/** Derive display-only coordinates from saved WGS84 GPS; never edit the history. */
final class AmapWebTrack {
 static final class Point {
  final double lat,lon;
  Point(double lat,double lon){if(!MapProjection.valid(lat,lon))throw new IllegalArgumentException("Invalid GPS");this.lat=lat;this.lon=lon;}
 }
 final Point start,end,center;
 final int zoom,count;
 private AmapWebTrack(Point start,Point end,Point center,int zoom,int count){this.start=start;this.end=end;this.center=center;this.zoom=zoom;this.count=count;}
 static AmapWebTrack from(HistoryRoute route){
  Point first=null,last=null;double minX=Double.POSITIVE_INFINITY,maxX=Double.NEGATIVE_INFINITY,minY=minX,maxY=maxX,prevX=0;
  for(List<HistoryRoute.Point> seg:route.segments)for(HistoryRoute.Point p:seg){
   Point q=new Point(p.lat,p.lon);if(first==null)first=q;
   double x=MapProjection.x(q.lon),y=MapProjection.y(q.lat);if(last!=null)x=MapProjection.near(x,prevX);
   prevX=x;last=q;minX=Math.min(minX,x);maxX=Math.max(maxX,x);minY=Math.min(minY,y);maxY=Math.max(maxY,y);
  }
  if(first==null)throw new IllegalArgumentException("No valid GPS");
  double x=(minX+maxX)/2;x-=Math.floor(x);double lat=Math.toDegrees(Math.atan(Math.sinh(Math.PI*(1-2*(minY+maxY)/2))));
  Point center=new Point(lat,x*360-180);
  int z=route.count==1?16:Math.max(3,Math.min(17,MapProjection.fit(maxX-minX,maxY-minY,240,280,256)));
  return new AmapWebTrack(first,last,center,z,route.count);
 }
 static boolean canPlan(Point from,Point to){
  double dLat=Math.toRadians(to.lat-from.lat),dLon=Math.toRadians(to.lon-from.lon);
  double h=Math.pow(Math.sin(dLat/2),2)+Math.cos(Math.toRadians(from.lat))*Math.cos(Math.toRadians(to.lat))*Math.pow(Math.sin(dLon/2),2);
  return 12742000*Math.asin(Math.sqrt(Math.min(1,Math.max(0,h))))>=10;
 }
 // Approximate local WGS84 -> GCJ02 for the display URL only. The rectangular region
 // is a heuristic, not a precise legal/coverage boundary; overseas/edge areas may differ.
 static Point display(Point p){
  double lat=p.lat,lon=p.lon;
  if(lon<72.004||lon>137.8347||lat<0.8293||lat>55.8271)return p;
  double x=lon-105,y=lat-35,pi=Math.PI;
  double dLat=-100+2*x+3*y+.2*y*y+.1*x*y+.2*Math.sqrt(Math.abs(x));
  dLat+=(20*Math.sin(6*x*pi)+20*Math.sin(2*x*pi))*2/3;
  dLat+=(20*Math.sin(y*pi)+40*Math.sin(y*pi/3))*2/3;
  dLat+=(160*Math.sin(y*pi/12)+320*Math.sin(y*pi/30))*2/3;
  double dLon=300+x+2*y+.1*x*x+.1*x*y+.1*Math.sqrt(Math.abs(x));
  dLon+=(20*Math.sin(6*x*pi)+20*Math.sin(2*x*pi))*2/3;
  dLon+=(20*Math.sin(x*pi)+40*Math.sin(x*pi/3))*2/3;
  dLon+=(150*Math.sin(x*pi/12)+300*Math.sin(x*pi/30))*2/3;
  double r=Math.toRadians(lat),s=Math.sin(r),magic=1-.00669342162296594323*s*s,root=Math.sqrt(magic),a=6378245;
  dLat=dLat*180/((a*(1-.00669342162296594323))/(magic*root)*pi);
  dLon=dLon*180/(a/root*Math.cos(r)*pi);
  return new Point(lat+dLat,lon+dLon);
 }
 static String mapUrl(Point center,int zoom){Point p=display(center);return AmapWebUrls.map(p.lon,p.lat,zoom);}
 static String planUrl(Point from,Point to,AmapWebUrls.Mode mode){
  if(!canPlan(from,to))throw new IllegalArgumentException("Endpoints too close");
  Point a=display(from),b=display(to);return AmapWebUrls.route(a.lon,a.lat,b.lon,b.lat,mode);
 }
}
