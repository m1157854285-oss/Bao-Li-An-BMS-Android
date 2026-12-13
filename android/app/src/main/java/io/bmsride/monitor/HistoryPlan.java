package io.bmsride.monitor;
import java.util.ArrayList;
import java.util.List;
/** Choose a safe overview for ambiguous records. Segment routes are estimates, never recorded paths. */
final class HistoryPlan {
 static final class Part {
  final AmapWebTrack.Point start,end; final double meters;
  Part(HistoryRoute.Point a,HistoryRoute.Point b,double meters){start=new AmapWebTrack.Point(a.lat,a.lon);end=new AmapWebTrack.Point(b.lat,b.lon);this.meters=meters;}
 }
 final AmapWebTrack track; final List<Part> parts=new ArrayList<>();
 final boolean fullAllowed; final String reason;
 HistoryPlan(HistoryRoute route,double recordedKm){
  track=AmapWebTrack.from(route);
  double direct=HistoryRoute.distance(new HistoryRoute.Point(track.start.lat,track.start.lon),new HistoryRoute.Point(track.end.lat,track.end.lon));
  if(!AmapWebTrack.canPlan(track.start,track.end))reason="起终点接近或环线";
  else if(route.segments.size()>1)reason="GPS存在断点";
  else if(Double.isFinite(recordedKm)&&recordedKm>0&&Math.abs(recordedKm*1000-route.meters)>Math.max(500,recordedKm*1000*.5))reason="轨迹长度与记录里程差异较大";
  else if(route.meters-direct>300&&route.meters>direct*1.8)reason="行程有较长绕行或折返";
  else reason="";
  fullAllowed=reason.isEmpty();
  for(List<HistoryRoute.Point> segment:route.segments)split(segment);
 }
 int defaultMode(){return fullAllowed?1:0;}
 private void append(HistoryRoute.Point a,HistoryRoute.Point b,double len){if(HistoryRoute.distance(a,b)>=10)parts.add(new Part(a,b,len));}
 private void split(List<HistoryRoute.Point> s){
  if(s.size()<2)return;
  HistoryRoute.Point anchor=s.get(0),prev=anchor;double len=0;
  for(int i=1;i<s.size();i++){
   HistoryRoute.Point p=s.get(i);double leg=HistoryRoute.distance(prev,p),next=len+leg,chord=HistoryRoute.distance(anchor,p);
   // Break before a long detour/backtrack, at an actual sample, or around 1.2 km.
   if((next>1200||(next>=150&&chord<next*.62))&&HistoryRoute.distance(anchor,prev)>=10){
    append(anchor,prev,len);anchor=prev;len=0;
   }
   len+=leg;prev=p;
  }
  append(anchor,prev,len);
 }
}
