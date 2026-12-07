package io.bmsride.monitor;
public class Rev9MathTest {
 static int n;static void ok(boolean x){n++;if(!x)throw new AssertionError("check "+n);}static void eq(double a,double b){ok(Math.abs(a-b)<1e-6);}static void na(double a){ok(Double.isNaN(a));}
 public static void main(String[] args){
 eq(Rev9Math.remainingWh(30,66),1980);na(Rev9Math.remainingWh(-1,66));na(Rev9Math.remainingWh(30,Double.NaN));eq(Rev9Math.equivalentCycles(100,40),2.5);na(Rev9Math.equivalentCycles(100,0));
 eq(Rev9Math.roundTripKm(2000,400,20,30),32);eq(Rev9Math.roundTripKm(100,400,20,30),0);na(Rev9Math.roundTripKm(100,0,0,20));eq(Rev9Math.targetWh(50,18),900);eq(Rev9Math.arrivalEnergyPercent(2000,2500,50,18),44);ok(Rev9Math.targetWithinReserve(2000,400,50,18));ok(!Rev9Math.targetWithinReserve(1000,400,50,18));ok(Rev9Math.targetWithinReserve(1000,400,50,0)==null);
 ok(Rev9Math.loadAdvice(18,2.9,.13,.2,20,3,.1,.2)==Rev9Math.LoadAdvice.WATCH);ok(Rev9Math.loadAdvice(18,3.2,.03,.02,20,3,.1,.2)==Rev9Math.LoadAdvice.NO_INDICATOR);ok(Rev9Math.loadAdvice(18,Double.NaN,.03,.02,20,3,.1,.2)==Rev9Math.LoadAdvice.UNKNOWN);
 Rev9Math.Recovery r=new Rev9Math.Recovery();r.begin(0,60);for(int i=1;i<=60;i++)r.add(i*1000,60+i*.1,0);eq(r.voltage(1),61);eq(r.recovered60V(),6);ok(r.complete());r.begin(0,60);r.add(1000,61,3);r.add(60000,66,0);na(r.recovered60V());
 Rev9Math.TemperatureTrend tr=new Rev9Math.TemperatureTrend();for(int i=0;i<=60;i++)tr.add(i*1000,20+i/60d*2);eq(tr.perMinute(),2);tr.add(70000,24);na(tr.perMinute());
 Rev9Math.DischargeCounter c=new Rev9Math.DischargeCounter(2);c.add(0,-36);c.add(1000,-36);eq(c.ah(),2.01);c.add(10000,-36);eq(c.ah(),2.01);c.add(11000,2);eq(c.ah(),2.01);c.gap();c.add(12000,-36);eq(c.ah(),2.01);
 Rev9Math.SeasonalEfficiency s=new Rev9Math.SeasonalEfficiency();s.addRideBin(25,100,5);na(s.whKm(25));s.addRideBin(25,200,10);s.addRideBin(29,100,5);eq(s.whKm(25),20);na(s.whKm(5));ok(Rev9Math.SeasonalEfficiency.bin(40)==4);
 Rev9Math.Acceleration ac=new Rev9Math.Acceleration();ac.add(0,0,1);ac.add(1000,5,1);ac.add(2000,15,1);ac.add(3000,25,1);eq(ac.secondsTo(10),1.5);eq(ac.secondsTo(20),2.5);na(ac.secondsTo(30));ac.gap();ac.add(9000,35,1);na(ac.secondsTo(40));
 Rev9Math.PowerDistribution pd=new Rev9Math.PowerDistribution();pd.add(0,100);pd.add(1000,100);pd.add(2000,600);pd.add(3000,600);eq(pd.millis(1),1000);eq(pd.unclassifiedMillis(),1000);eq(pd.percent(3),50);pd.add(10000,600);eq(pd.millis(3),1000);
 Rev9Math.ChargerStats ch=new Rev9Math.ChargerStats();ch.add(0,70,5,true);ch.add(1000,70,5,true);eq(ch.averageW(),350);eq(ch.ah(),5d/3600);eq(ch.currentStdA(),0);ch.add(2000,70,5,false);ch.add(3000,70,5,true);eq(ch.wh(),350d/3600);
 ok(Rev9Math.phase(70,5,73,5,true,true)==Rev9Math.Phase.CC_ESTIMATE);ok(Rev9Math.phase(72.8,2,73,5,true,true)==Rev9Math.Phase.CV_ESTIMATE);ok(Rev9Math.phase(72.8,.1,73,5,true,true)==Rev9Math.Phase.LOW_CURRENT);ok(Rev9Math.phase(72.8,.1,73,5,true,false)==Rev9Math.Phase.UNKNOWN);
 eq(Rev9Math.deltaImprovementMv(.1,.02,true),80);na(Rev9Math.deltaImprovementMv(.1,.02,false));eq(Rev9Math.restingSocDrop(80,78,20,22,3600000,true),2);na(Rev9Math.restingSocDrop(80,78,20,30,3600000,true));
 ok(Rev9Math.mode(true,true,20,5,true,true)==Rev9Math.Mode.RIDING);ok(Rev9Math.mode(true,true,0,5,true,true)==Rev9Math.Mode.CHARGING);ok(Rev9Math.mode(true,false,Double.NaN,5,true,false)==Rev9Math.Mode.UNKNOWN);ok(Rev9Math.mode(false,true,0,0,false,true)==Rev9Math.Mode.DISCONNECTED);
 ok(Rev9Math.quality(true,false,false,1000,5000)==Rev9Math.Quality.LIVE);ok(Rev9Math.quality(true,true,false,1000,5000)==Rev9Math.Quality.ESTIMATED);ok(Rev9Math.quality(true,false,false,6000,5000)==Rev9Math.Quality.STALE);ok(Rev9Math.quality(true,false,true,6000,5000)==Rev9Math.Quality.HISTORICAL);ok(Rev9Math.quality(false,false,false,1000,5000)==Rev9Math.Quality.UNKNOWN);
 ok(Rev9Math.capability(false,true,false)==Rev9Math.Capability.UNKNOWN);ok(Rev9Math.capability(true,true,false)==Rev9Math.Capability.VERIFIED_SUPPORTED);ok(Rev9Math.capability(true,false,true)==Rev9Math.Capability.VERIFIED_UNSUPPORTED);ok(Rev9Math.capability(true,false,false)==Rev9Math.Capability.UNKNOWN);
 System.out.println("PASS "+n+" assertions");}
}
