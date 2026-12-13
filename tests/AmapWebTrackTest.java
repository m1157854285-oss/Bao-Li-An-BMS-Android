package io.bmsride.monitor;
final class AmapWebTrackTest {
 private static int n;
 private static void check(boolean ok){if(!ok)throw new AssertionError("Check "+(n+1));n++;}
 private static void rejects(Runnable r){try{r.run();}catch(IllegalArgumentException ex){n++;return;}throw new AssertionError("Expected rejection");}
 public static void main(String[] args){
  HistoryRoute r=new HistoryRoute();r.add(Double.NaN,0,false);r.add(39.908823,116.397470,false);r.add(39.95,116.42,true);r.add(39.99,116.48,false);r.add(100,116,false);
  AmapWebTrack t=AmapWebTrack.from(r);
  check(t.count==3&&r.segments.size()==2);
  check(t.start.lat==39.908823&&t.end.lon==116.48);
  check(t.center.lon>116.39&&t.center.lon<116.49&&t.center.lat>39.908&&t.center.lat<39.99);
  check(t.zoom>=3&&t.zoom<=17);
  AmapWebTrack.Point p=AmapWebTrack.display(t.start);
  check(Math.abs(p.lat-39.910226)<.0001&&Math.abs(p.lon-116.403714)<.0001);
  check(t.start.lat==39.908823&&t.start.lon==116.397470);
  AmapWebTrack.Point us=new AmapWebTrack.Point(39.7,-104.9);check(AmapWebTrack.display(us)==us);
  check(AmapWebTrack.mapUrl(t.center,t.zoom).startsWith("https://www.amap.com/ssr/embed/view?"));
  check(AmapWebTrack.planUrl(t.start,t.end,AmapWebUrls.Mode.E_BIKE).contains("ride_type=elebike"));
  check(!AmapWebTrack.canPlan(t.start,t.start));
  check(!AmapWebTrack.canPlan(t.start,new AmapWebTrack.Point(t.start.lat+.00001,t.start.lon)));
  rejects(()->AmapWebTrack.planUrl(t.start,t.start,AmapWebUrls.Mode.WALK));
  rejects(()->AmapWebTrack.from(new HistoryRoute()));
  HistoryRoute single=new HistoryRoute();single.add(0,0,false);AmapWebTrack only=AmapWebTrack.from(single);check(only.count==1&&only.zoom==16&&!AmapWebTrack.canPlan(only.start,only.end));
  HistoryRoute wrap=new HistoryRoute();wrap.add(10,179.9,false);wrap.add(10,-179.9,false);check(Math.abs(AmapWebTrack.from(wrap).center.lon)>179);
  System.out.println("AmapWebTrack PASS "+n+" checks");
 }
}
