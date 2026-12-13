package io.bmsride.monitor;
final class HistoryPlanTest {
 private static int n;
 private static void check(boolean ok){if(!ok)throw new AssertionError("Check "+(n+1));n++;}
 private static HistoryRoute straight(double lat,double lon){HistoryRoute r=new HistoryRoute();for(int i=0;i<=20;i++)r.add(lat+i*.0001,lon,false,1000+i*2000);return r;}
 public static void main(String[] args){
  HistoryRoute a=straight(31.2,121.5);HistoryPlan p=new HistoryPlan(a,.23);
  check(p.fullAllowed&&p.defaultMode()==1);check(a.segments.size()==1);check(p.track.start.lat==31.2&&Math.abs(p.track.end.lat-31.202)<1e-9);check(p.parts.size()==1);
  check(AmapWebTrack.planUrl(p.track.start,p.track.end,AmapWebUrls.Mode.E_BIKE).contains("ride_type=elebike"));
  check(p.track.areaUrl().startsWith("https://www.amap.com/ssr/embed/view?"));
  check(Math.abs(p.track.displayCenter.lon-p.track.center.lon)>.001);check(a.segments.get(0).get(0).lon==121.5);
  HistoryPlan another=new HistoryPlan(straight(23.1,113.2),.23);check(another.track.start.lon!=p.track.start.lon);check(!another.track.areaUrl().equals(p.track.areaUrl()));
  HistoryRoute loop=new HistoryRoute();for(int i=0;i<=20;i++)loop.add(31.2+i*.0001,121.5,false);for(int i=19;i>=0;i--)loop.add(31.2+i*.0001,121.5,false);HistoryPlan ring=new HistoryPlan(loop,.44);
  check(!ring.fullAllowed&&ring.defaultMode()==0);check(ring.parts.size()>=2);check(ring.parts.get(0).start.lat==31.2);check(ring.parts.get(ring.parts.size()-1).end.lat==31.2);
  for(HistoryPlan.Part part:ring.parts)check(AmapWebTrack.canPlan(part.start,part.end));
  HistoryRoute detour=new HistoryRoute();detour.add(31.2,121.5,false);detour.add(31.21,121.5,false);detour.add(31.21,121.501,false);detour.add(31.2,121.501,false);HistoryPlan d=new HistoryPlan(detour,detour.meters/1000);
  check(!d.fullAllowed&&d.reason.contains("绕行"));check(d.parts.size()>1);
  HistoryRoute gap=new HistoryRoute();gap.add(31.2,121.5,false,1000);gap.add(31.2001,121.5,false,3000);gap.add(31.21,121.5,false,65000);gap.add(31.2102,121.5,false,67000);HistoryPlan g=new HistoryPlan(gap,gap.meters/1000);
  check(gap.segments.size()==2);check(gap.meters<50);check(g.defaultMode()==0&&g.reason.contains("断点"));check(g.parts.size()==2);check(g.parts.get(0).end.lat==31.2001&&g.parts.get(1).start.lat==31.21);
  HistoryRoute jump=new HistoryRoute();jump.add(31.2,121.5,false,1000);jump.add(31.3,121.5,false,3000);check(jump.segments.size()==2&&jump.meters==0);check(new HistoryPlan(jump,10).parts.isEmpty());
  HistoryRoute stop=new HistoryRoute();stop.add(31.2,121.5,false,1000);stop.add(31.2001,121.5,false,80000);check(stop.segments.size()==1);stop.add(31.2002,121.5,false,2000);check(stop.segments.size()==2);
  HistoryRoute invalid=new HistoryRoute();invalid.add(31.2,121.5,false);invalid.add(Double.NaN,121,false);invalid.add(31.3,121.6,false);invalid.add(99,0,false);check(invalid.segments.size()==2);check(invalid.last().lat==31.3&&invalid.last().lon==121.6);
  HistoryRoute single=new HistoryRoute();single.add(31.2,121.5,false);HistoryPlan one=new HistoryPlan(single,1);check(one.defaultMode()==0&&one.parts.isEmpty());
  check(new HistoryPlan(a,10).reason.contains("里程"));check(new HistoryPlan(a,Double.NaN).defaultMode()==1);
  HistoryRoute longTrack=new HistoryRoute();for(int i=0;i<=200;i++)longTrack.add(31.2+i*.0001,121.5,false);HistoryPlan longPlan=new HistoryPlan(longTrack,longTrack.meters/1000);check(longPlan.defaultMode()==1&&longPlan.parts.size()>1);for(int i=1;i<longPlan.parts.size();i++)check(longPlan.parts.get(i-1).end.lat==longPlan.parts.get(i).start.lat);
  HistoryRoute us=straight(39.7,-104.9);HistoryPlan outside=new HistoryPlan(us,.23);check(Math.abs(outside.track.displayCenter.lon-outside.track.center.lon)<1e-9);
  HistoryRoute cross=new HistoryRoute();cross.add(10,179.9,false);cross.add(10,-179.9,false);check(Math.abs(AmapWebTrack.from(cross).displayCenter.lon)>179);
  try{new HistoryPlan(new HistoryRoute(),0);throw new AssertionError("Empty route accepted");}catch(IllegalArgumentException ex){n++;}
  System.out.println("HistoryPlan PASS "+n+" checks: direct entry, exact points, loop, detour, gap, jump, record distance, segment continuity, viewport");
 }
}
