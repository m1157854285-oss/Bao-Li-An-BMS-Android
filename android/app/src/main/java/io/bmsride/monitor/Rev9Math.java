package io.bmsride.monitor;

import java.util.*;

/** Rev9 pure Java prototypes. No Android, BLE writes, or persistent storage. */
public final class Rev9Math {
 private Rev9Math(){}
 public static final double NA=Double.NaN;
 static boolean f(double x){return Double.isFinite(x);}
 static boolean nonneg(double x){return f(x)&&x>=0;}
 static boolean positive(double x){return f(x)&&x>0;}
 static boolean soc(double x){return f(x)&&x>=0&&x<=100;}
 static boolean near(long a,long b){return a>=0&&b>a&&b-a<=3000;}
 static double mean(double a,double b){return (a+b)/2;}
 // 51: learned mean discharge voltage for comparable remaining SOC range; not instantaneous loaded voltage.
 public static double remainingWh(double remainingAh,double learnedMeanV){return nonneg(remainingAh)&&positive(learnedMeanV)?remainingAh*learnedMeanV:NA;}
 public static double equivalentCycles(double dischargeAh,double referenceAh){return nonneg(dischargeAh)&&positive(referenceAh)?dischargeAh/referenceAh:NA;}
 // 56: reserveWh must refer to same battery model; outbound and return can have different efficiency.
 public static double roundTripKm(double remainingWh,double reserveWh,double outwardWhKm,double returnWhKm){return nonneg(remainingWh)&&nonneg(reserveWh)&&positive(outwardWhKm)&&positive(returnWhKm)?Math.max(0,remainingWh-reserveWh)/(outwardWhKm+returnWhKm):NA;}
 public static double targetWh(double km,double whKm){return nonneg(km)&&positive(whKm)?km*whKm:NA;}
 // Energy fraction, explicitly not BMS SOC (LFP energy/SOC relation is not necessarily linear).
 public static double arrivalEnergyPercent(double remainingWh,double fullWh,double km,double whKm){double used=targetWh(km,whKm);return nonneg(remainingWh)&&positive(fullWh)&&remainingWh<=fullWh&&nonneg(used)?100*Math.max(0,remainingWh-used)/fullWh:NA;}
 public static Boolean targetWithinReserve(double remainingWh,double reserveWh,double km,double whKm){double used=targetWh(km,whKm);return nonneg(remainingWh)&&nonneg(reserveWh)&&nonneg(used)?remainingWh>=used+reserveWh:null;}
 // 52: configurable advisory thresholds, not protection limits. Caller must pass aligned fresh data.
 public enum LoadAdvice { UNKNOWN, NO_INDICATOR, WATCH }
 public static LoadAdvice loadAdvice(double soc,double minCell,double delta,double sag,double lowSoc,double lowCell,double maxDelta,double maxSag){if(!soc(soc)||!soc(lowSoc)||!positive(minCell)||!positive(lowCell)||!nonneg(delta)||!nonneg(sag)||!positive(maxDelta)||!positive(maxSag))return LoadAdvice.UNKNOWN;return soc<=lowSoc&&(minCell<=lowCell||delta>=maxDelta||sag>=maxSag)?LoadAdvice.WATCH:LoadAdvice.NO_INDICATOR;}
 // 53: one completed load-release window. Caller verifies same pack and starts at a real load-release event.
 public static final class Recovery {
  static final int[] SECONDS={0,10,20,30,60}; private final double[] v=new double[5];private long start=-1,last=-1;private boolean active;
  public Recovery(){Arrays.fill(v,NA);}
  public void begin(long at,double loadedV){Arrays.fill(v,NA);start=last=at;active=at>=0&&positive(loadedV);if(active)v[0]=loadedV;}
  public void add(long at,double volts,double current){if(!active)return;if(!near(last,at)||!positive(volts)||!f(current)||Math.abs(current)>0.5){active=false;return;}last=at;long elapsed=at-start;for(int i=1;i<SECONDS.length;i++)if(!f(v[i])&&elapsed>=SECONDS[i]*1000L&&elapsed<=SECONDS[i]*1000L+2000)v[i]=volts;if(elapsed>=62000)active=false;}
  public double voltage(int index){return v[index];}public double recovered60V(){return f(v[4])&&f(v[0])?v[4]-v[0]:NA;}public boolean complete(){return f(v[4]);}
 }
 // 54: least-squares slope over real timestamps; require 60s and <=3s gaps, independent per sensor.
 public static final class TemperatureTrend {
  private final ArrayDeque<double[]> q=new ArrayDeque<>();private long last=-1;
  public void gap(){q.clear();last=-1;}
  public void add(long t,double c){if(!f(c)||c< -50||c>120||t<0){gap();return;}if(!near(last,t))gap();last=t;q.add(new double[]{t,c});while(!q.isEmpty()&&t-q.peek()[0]>120000)q.remove();}
  public double perMinute(){if(q.size()<10||last-q.peek()[0]<60000)return NA;double base=q.peek()[0],sx=0,sy=0,sxx=0,sxy=0;for(double[] a:q){double x=(a[0]-base)/60000d;sx+=x;sy+=a[1];sxx+=x*x;sxy+=x*a[1];}int n=q.size();double d=n*sxx-sx*sx;return d>0?(n*sxy-sx*sy)/d:NA;}
 }
 // 55: integrate discharge, never bridge missing samples or device changes. Restore persisted total on construction.
 public static final class DischargeCounter {
  private double ah;private long last=-1;private double prev;
  public DischargeCounter(double restoredAh){if(!nonneg(restoredAh))throw new IllegalArgumentException("Ah");ah=restoredAh;}
  public void gap(){last=-1;}
  public void add(long at,double amps){if(at<0||!f(amps)){gap();return;}if(near(last,at)&&prev<=0&&amps<=0)ah+=mean(-prev,-amps)*(at-last)/3600000d;last=at;prev=amps;}
  public double ah(){return ah;}
 }
 // 58: historical bin based on battery temperature, not ambient temperature. Only matched valid segments.
 public static final class SeasonalEfficiency {
  private final double[] wh=new double[6],km=new double[6];private final int[] trips=new int[6];
  public static int bin(double c){if(!f(c)||c< -50||c>120)return -1;return c<0?0:c<10?1:c<20?2:c<30?3:c<=40?4:5;}
  /** One unique finalized ride/bin per call; integration must deduplicate ride IDs and exclude missing coverage. */
  public void addRideBin(double temp,double energyWh,double distanceKm){int i=bin(temp);if(i<0||!positive(energyWh)||!positive(distanceKm))return;wh[i]+=energyWh;km[i]+=distanceKm;trips[i]++;}
  public double whKm(double temp){int i=bin(temp);return i>=0&&trips[i]>=3&&km[i]>=10?wh[i]/km[i]:NA;}
 }
 // 60: natural acceleration only, from a valid stationary sample; no extrapolation through gaps.
 public static final class Acceleration {
  private final double[] seconds=new double[4];private long last=-1,start=-1;private double lastSpeed;private boolean active;
  public Acceleration(){Arrays.fill(seconds,NA);}
  public void gap(){active=false;last=start=-1;}
  public void add(long t,double speed,double speedAccuracyKmh){if(t<0||!nonneg(speed)||!nonneg(speedAccuracyKmh)||speedAccuracyKmh>2){gap();return;}if(!near(last,t)){active=false;last=-1;}if(speed<=1){active=false;start=t;Arrays.fill(seconds,NA);}else if(last>=0&&lastSpeed<=1){active=true;start=last;}if(active){if(speed<lastSpeed-2||t-start>60000){active=false;}else if(speed>lastSpeed){for(int i=0;i<4;i++){double target=10*(i+1);if(!f(seconds[i])&&lastSpeed<target&&speed>=target){double cross=last+(t-last)*(target-lastSpeed)/(speed-lastSpeed);seconds[i]=(cross-start)/1000d;}}}}last=t;lastSpeed=speed;}
  public double secondsTo(int speed){return speed>=10&&speed<=40&&speed%10==0?seconds[speed/10-1]:NA;}
 }
 // 61: only valid interval with both endpoints in same bin. Different-bin intervals reported as unclassified.
 public static final class PowerDistribution {
  private final long[] ms=new long[5];private long last=-1,unknown;private int prior=-1;
  static int bin(double w){return !nonneg(w)?-1:w<20?0:w<250?1:w<500?2:w<1000?3:4;}
  public void gap(){last=-1;prior=-1;}
  public void add(long t,double dischargeW){int b=bin(dischargeW);if(near(last,t)){if(b>=0&&b==prior)ms[b]+=t-last;else unknown+=t-last;}last=t;prior=b;}
  public long millis(int bin){return ms[bin];}public long unclassifiedMillis(){return unknown;}public double percent(int i){long total=0;for(long t:ms)total+=t;return total>0?100d*ms[i]/total:NA;}
 }
 // 63: time-weighted battery-side charging statistics, not mains input or actual charger internals.
 public static final class ChargerStats {
  private long last=-1,ms;private double v,a,wh,ah,peak=NA,amp2;
  public void gap(){last=-1;}
  public void add(long t,double volts,double amps,boolean confirmedCharge){if(!confirmedCharge||!positive(volts)||!positive(amps)||t<0){gap();return;}double p=volts*amps;if(near(last,t)){long d=t-last;ms+=d;wh+=mean(v*a,p)*d/3600000d;ah+=mean(a,amps)*d/3600000d;amp2+=mean(a*a,amps*amps)*d/3600000d;}peak=f(peak)?Math.max(peak,p):p;last=t;v=volts;a=amps;}
  public double wh(){return wh;}public double ah(){return ah;}public double peakW(){return peak;}public double averageW(){return ms>0?wh*3600000/ms:NA;}public double meanA(){return ms>0?ah*3600000/ms:NA;}public double currentStdA(){double m=meanA();return ms>0?Math.sqrt(Math.max(0,amp2*3600000/ms-m*m)):NA;}
 }
 // 64: phase estimate from verified charging and configured charger target voltage. Require stable recent samples.
 public enum Phase { UNKNOWN, CC_ESTIMATE, CV_ESTIMATE, LOW_CURRENT }
 public static Phase phase(double volts,double amps,double targetV,double referenceA,boolean confirmedCharge,boolean stableWindow){if(!confirmedCharge||!stableWindow||!positive(volts)||!positive(targetV)||!nonneg(amps)||!positive(referenceA)||volts>targetV*1.02)return Phase.UNKNOWN;if(volts>=targetV*.99&&amps<=referenceA*.05)return Phase.LOW_CURRENT;if(volts>=targetV*.99&&amps<referenceA*.85)return Phase.CV_ESTIMATE;if(volts<targetV*.99&&amps>=referenceA*.85&&amps<=referenceA*1.15)return Phase.CC_ESTIMATE;return Phase.UNKNOWN;}
 // 65: comparison in mV, not proof of cell health; only complete charge sessions with verified samples.
 public static double deltaImprovementMv(double startDelta,double endDelta,boolean complete){return complete&&nonneg(startDelta)&&nonneg(endDelta)?1000*(startDelta-endDelta):NA;}
 // 66: SOC difference, not measured leakage. Caller verifies same pack, no known ride/charge and similar temperature.
 public static double restingSocDrop(double startSoc,double endSoc,double startTemp,double endTemp,long elapsedMs,boolean comparable){return comparable&&soc(startSoc)&&soc(endSoc)&&f(startTemp)&&f(endTemp)&&Math.abs(startTemp-endTemp)<=5&&elapsedMs>=3600000?startSoc-endSoc:NA;}
 // 71: state classifier; persistent debounce/session decisions remain service responsibilities.
 public enum Mode { DISCONNECTED, UNKNOWN, RIDING, CHARGING, RESTING }
 public static Mode mode(boolean bmsFresh,boolean gpsFresh,double speed,double amps,boolean sustainedCharge,boolean confirmedStationary){if(!bmsFresh)return Mode.DISCONNECTED;if(gpsFresh&&nonneg(speed)&&speed>=2)return Mode.RIDING;if(!f(amps))return Mode.UNKNOWN;if(sustainedCharge&&confirmedStationary&&amps>.3)return Mode.CHARGING;if(confirmedStationary&&Math.abs(amps)<=.5)return Mode.RESTING;return Mode.UNKNOWN;}
 // 82/83: freshness and evidence separate; an unverified field never becomes supported by mere presence.
 public enum Quality { LIVE, ESTIMATED, HISTORICAL, STALE, UNKNOWN }
 public static Quality quality(boolean valid,boolean estimated,boolean historical,long ageMs,long maxAgeMs){if(!valid||ageMs<0||maxAgeMs<0)return Quality.UNKNOWN;if(historical)return Quality.HISTORICAL;if(ageMs>maxAgeMs)return Quality.STALE;return estimated?Quality.ESTIMATED:Quality.LIVE;}
 public enum Capability { UNKNOWN, VERIFIED_SUPPORTED, VERIFIED_UNSUPPORTED }
 public static Capability capability(boolean layoutVerified,boolean validResponse,boolean documentedUnsupported){if(!layoutVerified)return Capability.UNKNOWN;if(validResponse&&!documentedUnsupported)return Capability.VERIFIED_SUPPORTED;if(documentedUnsupported&&!validResponse)return Capability.VERIFIED_UNSUPPORTED;return Capability.UNKNOWN;}
}
