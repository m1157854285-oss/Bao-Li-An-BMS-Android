package io.bmsride.monitor;
import java.util.*;
/** Pure calculations: no Android or BLE dependencies. */
final class RideMath {
 static boolean finite(double x){return Double.isFinite(x);}
 static double div(double a,double b){return finite(a)&&finite(b)&&b>0?a/b:Double.NaN;}
 static double wh(double v,double a,long ms){return finite(v)&&finite(a)&&ms>0&&ms<=3000?Math.max(0,-v*a)*ms/3600000d:0;}
 static double ah(double a,long ms){return finite(a)&&ms>0&&ms<=3000?Math.max(0,-a)*ms/3600000d:0;}
 static double range(double v,double ah,double eff){return v>0&&ah>=0&&eff>0&&finite(v)&&finite(ah)&&finite(eff)?v*ah/eff:Double.NaN;}
 static double combine(double current,double coveredKm,double historic){boolean c=finite(current)&&current>0&&coveredKm>=0.5,h=finite(historic)&&historic>0;if(!c)return h?historic:Double.NaN;if(!h)return current;double w=Math.min(.8,coveredKm/(coveredKm+5));return current*w+historic*(1-w);}
 static String duration(long ms){long t=Math.max(0,ms)/1000;return String.format(Locale.US,"%02d:%02d:%02d",t/3600,t/60%60,t%60);}
 static String number(double n,int dp){return finite(n)?String.format(Locale.US,"%."+dp+"f",n):"—";}
 static class Stats {
  long prev=-1,movingMs,stoppedMs; double wh,ah,peakW=Double.NaN,peakA=Double.NaN,firstSoc=Double.NaN,lastSoc=Double.NaN,coveredKm,prevKm=Double.NaN; boolean prevValid,prevMoving,prevGps; double pv,pa;
  void sample(long at,boolean riding,boolean gps,boolean battery,double speed,double km,double v,double a,double soc){
   boolean ok=riding&&gps&&battery&&finite(v)&&finite(a)&&finite(km);long dt=prev<0?0:at-prev;
   if(riding&&gps&&dt>0&&dt<=3000&&prevGps){if(prevMoving)movingMs+=dt;else stoppedMs+=dt;}
   if(ok){if(!finite(firstSoc)&&finite(soc))firstSoc=soc;if(finite(soc))lastSoc=soc;peakW=finite(peakW)?Math.max(peakW,Math.max(0,-v*a)):Math.max(0,-v*a);peakA=finite(peakA)?Math.max(peakA,Math.max(0,-a)):Math.max(0,-a);if(prevValid&&finite(prevKm)&&dt>0&&dt<=3000&&km>=prevKm){wh+=wh((pv+v)/2,(pa+a)/2,dt);ah+=ah((pa+a)/2,dt);coveredKm+=km-prevKm;}}
   prev=at;prevValid=ok;prevGps=riding&&gps;prevMoving=gps&&speed>=2;prevKm=ok?km:Double.NaN;pv=v;pa=a;
  }
  void gap(){prev=-1;prevValid=false;prevGps=false;prevKm=Double.NaN;}
 }
}
