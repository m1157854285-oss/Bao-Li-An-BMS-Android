package io.bmsride.monitor;

import java.util.*;

/** Pure Java calculation components. No BLE control, Android API, or persistence. */
public final class Rev8Math {
 private Rev8Math() {}
 public static final double NA=Double.NaN;
 public static boolean finite(double n){return Double.isFinite(n);}
 public static double ratio(double a,double b){return finite(a)&&finite(b)&&b>0?a/b:NA;}
 public static boolean adjacent(long a,long b){return a>=0&&b>a&&b-a<=3000;}
 public static double batteryPower(double v,double current){return finite(v)&&v>0&&finite(current)?Math.abs(v*current):NA;}
 public static double instantWhKm(double watts,double speed){return finite(watts)&&watts>=0&&finite(speed)&&speed>=3?watts/speed:NA;}
 public static double electricityCost(double batteryKwh,double tariff,double chargerEfficiency){return finite(batteryKwh)&&batteryKwh>=0&&finite(tariff)&&tariff>=0&&finite(chargerEfficiency)&&chargerEfficiency>0&&chargerEfficiency<=1?batteryKwh/chargerEfficiency*tariff:NA;}
 public static double costPer100Km(double cost,double km){return ratio(cost*100,km);}
 public static double soh(double capacity,double nominal){return finite(capacity)&&capacity>0&&finite(nominal)&&nominal>0?100*capacity/nominal:NA;}
 public static double median(Collection<Double> values){ArrayList<Double> a=new ArrayList<>();for(double v:values)if(finite(v))a.add(v);if(a.isEmpty())return NA;Collections.sort(a);int n=a.size();return (n%2==0)?(a.get(n/2-1)+a.get(n/2))/2:a.get(n/2);}
 public static boolean validTemperature(double t){return finite(t)&&t>=-50&&t<=120;}
 /** Sample timestamp is monotonic milliseconds. Negative current means discharge. */
 public static final class BatterySample {
  public final long at;public final double v,a,soc,temp;public final double[] cells;
  public BatterySample(long at,double v,double a,double soc,double temp,double[] cells){this.at=at;this.v=v;this.a=a;this.soc=soc;this.temp=temp;this.cells=cells==null?new double[0]:cells.clone();}
  public boolean valid(){if(at<0||!finite(v)||v<=0||!finite(a)||!finite(soc)||soc<0||soc>100)return false;if(cells.length==0||cells.length>64)return false;double sum=0;for(double x:cells){if(!finite(x)||x<.5||x>5)return false;sum+=x;}return Math.abs(sum-v)<=1;}
 }
 public static final class CapacityObservation {
  public final double ah,socDrop,temperature,throughputAh;public final long durationMs;
  CapacityObservation(double ah,double drop,double temp,double throughput,long duration){this.ah=ah;socDrop=drop;temperature=temp;throughputAh=throughput;durationMs=duration;}
 }
 /** Continuous discharge only. Samples missing, charging, SOC jumps or temp changes break the window.
  * Output is BMS-SOC-based estimate, not a measured complete discharge capacity. */
 public static final class CapacityLearner {
  private BatterySample first,last;private double ah;
  public void gap(){first=last=null;ah=0;}
  public CapacityObservation add(BatterySample b){
   if(b==null||!b.valid()||!validTemperature(b.temp)||b.temp<10||b.temp>40||b.a>0.1){gap();return null;}
   if(first==null){first=last=b;return null;}
   double drop=last.soc-b.soc;
   if(!adjacent(last.at,b.at)||b.cells.length!=first.cells.length||Math.abs(b.temp-first.temp)>5||drop<0||drop>2){gap();first=last=b;return null;}
   ah+=(Math.max(0,-last.a)+Math.max(0,-b.a))/2*(b.at-last.at)/3600000d;last=b;
   double totalDrop=first.soc-b.soc;
   if(totalDrop<30||b.at-first.at<600000)return null;
   double estimate=ratio(ah,totalDrop/100);CapacityObservation out=estimate>0?new CapacityObservation(estimate,totalDrop,(first.temp+b.temp)/2,ah,b.at-first.at):null;
   gap();first=last=b;return out;
  }
 }
 /** Only show an estimate when at least three comparable observations exist. */
 public static double learnedCapacity(Collection<CapacityObservation> observations,double referenceTemp){ArrayList<Double> a=new ArrayList<>();for(CapacityObservation x:observations)if(Math.abs(x.temperature-referenceTemp)<=5&&x.socDrop>=30&&x.ah>0)a.add(x.ah);return a.size()>=3?median(a):NA;}
 /** Dynamic pack/cell equivalent resistance in milliohms. Positive load step, near-simultaneous samples. */
 public static double dynamicMilliOhms(BatterySample before,BatterySample after,int cell){
  if(before==null||after==null||!before.valid()||!after.valid()||!adjacent(before.at,after.at)||before.cells.length!=after.cells.length||!validTemperature(before.temp)||!validTemperature(after.temp)||Math.abs(before.temp-after.temp)>1||Math.abs(before.soc-after.soc)>1||before.a>0||after.a>=0)return NA;
  double deltaA=before.a-after.a;if(deltaA<5)return NA;
  if(cell>=before.cells.length||cell< -1)return NA;double deltaV=cell<0?before.v-after.v:before.cells[cell]-after.cells[cell];
  return deltaV>=0?1000*deltaV/deltaA:NA;
 }
 public static final class CellStats {
  private final double[] low,high,sum;private final long[] count,minCount;private long samples;
  public CellStats(int n){if(n<1||n>64)throw new IllegalArgumentException("cell count");low=new double[n];high=new double[n];sum=new double[n];count=new long[n];minCount=new long[n];Arrays.fill(low,Double.POSITIVE_INFINITY);Arrays.fill(high,Double.NEGATIVE_INFINITY);}
  public void add(double[] cells){if(cells==null||cells.length!=low.length)return;double mn=Double.POSITIVE_INFINITY,mx=Double.NEGATIVE_INFINITY;for(double v:cells){if(!finite(v)||v<.5||v>5)return;mn=Math.min(mn,v);mx=Math.max(mx,v);}samples++;for(int i=0;i<cells.length;i++){double v=cells[i];low[i]=Math.min(low[i],v);high[i]=Math.max(high[i],v);sum[i]+=v;count[i]++;if(mx>mn&&v==mn)minCount[i]++;}}
  public double min(int i){return count[i]>0?low[i]:NA;}public double max(int i){return count[i]>0?high[i]:NA;}public double mean(int i){return ratio(sum[i],count[i]);}public double lowestFrequency(int i){return ratio(100d*minCount[i],samples);}public long samples(){return samples;}
 }
 /** Distance-weighted positive battery discharge Wh/km; accepts only matched valid segments. */
 public static final class EnergyWindows {
  static final double[] BOUNDS={0,15,25,35,45,55,Double.POSITIVE_INFINITY};
  private final double[] wh=new double[6],km=new double[6];private final ArrayDeque<double[]> recent=new ArrayDeque<>();private double rollingWh,rollingKm,totalWh,totalKm;
  public void gap(){recent.clear();rollingWh=rollingKm=0;}
  public void add(double speed,double distanceKm,double energyWh){if(!finite(speed)||speed<1||!finite(distanceKm)||distanceKm<=0||distanceKm>.2||!finite(energyWh)||energyWh<0){gap();return;}int b=0;while(b<5&&speed>=BOUNDS[b+1])b++;km[b]+=distanceKm;wh[b]+=energyWh;totalKm+=distanceKm;totalWh+=energyWh;recent.addLast(new double[]{distanceKm,energyWh});rollingKm+=distanceKm;rollingWh+=energyWh;while(rollingKm>1+1e-9){double[] x=recent.peekFirst();double excess=rollingKm-1,remove=Math.min(excess,x[0]),energy=x[1]*remove/x[0];rollingKm-=remove;rollingWh-=energy;if(remove>=x[0]-1e-12)recent.removeFirst();else{x[0]-=remove;x[1]-=energy;}}}
  public double binKm(int bin){return km[bin];}public double binWhKm(int bin){return km[bin]>=.5?ratio(wh[bin],km[bin]):NA;}public double nearOneKm(){return rollingKm>=.999999?ratio(rollingWh,rollingKm):NA;}public double average(){return totalKm>=.1?ratio(totalWh,totalKm):NA;}
 }
 /** Elevation estimates use horizontal distance and only trusted vertical accuracy. */
 public static final class Elevation {
  private long last=-1;private double altitude=NA,base=NA,dist,ascent,slope=NA;private final ArrayDeque<Double> recent=new ArrayDeque<>();
  public void gap(){last=-1;altitude=base=slope=NA;dist=0;recent.clear();}
  public void add(long at,double h,double verticalAccuracy,double distanceMeters){if(!finite(h)||!finite(verticalAccuracy)||verticalAccuracy<=0||verticalAccuracy>10||!finite(distanceMeters)||distanceMeters<0||distanceMeters>100){gap();return;}if(!adjacent(last,at)){gap();}last=at;recent.addLast(h);if(recent.size()>5)recent.removeFirst();if(recent.size()<3)return;altitude=median(recent);if(!finite(base)){base=altitude;dist=0;return;}dist+=distanceMeters;if(dist>=30){double dh=altitude-base;slope=100*dh/dist;if(Math.abs(slope)>30){slope=NA;}else if(dh>Math.max(3,verticalAccuracy))ascent+=dh;base=altitude;dist=0;}}
  public double altitude(){return altitude;}public double ascent(){return ascent;}public double slope(){return slope;}
 }
 /** Auto end after uninterrupted valid stationary samples, or confirmed disconnect duration.
  * Missing GPS alone must not count as stationary. Caller owns final save and reset. */
 public static final class EndDetector {
  private long stopped=-1,disconnected=-1,last=-1;private boolean latched;
  public void reset(){stopped=disconnected=last=-1;latched=false;}
  public boolean add(long now,boolean activeRide,boolean connected,boolean gpsValid,double speed,long limitMs){if(!activeRide||limitMs<1000){reset();return false;}if(!adjacent(last,now)){stopped=disconnected=-1;}last=now;if(!connected){if(disconnected<0)disconnected=now;}else disconnected=-1;if(gpsValid&&finite(speed)&&speed>=0&&speed<1){if(stopped<0)stopped=now;}else stopped=-1;boolean hit=(stopped>=0&&now-stopped>=limitMs)||(disconnected>=0&&now-disconnected>=limitMs);if(hit&&!latched){latched=true;return true;}return false;}
 }
 /** One target notification per confirmed charge session; session recognition external. */
 public static final class ChargeTarget {
  private boolean sent;public void reset(){sent=false;}public boolean add(boolean confirmedCharging,double soc,int target){if(!confirmedCharging||!finite(soc)||soc<0||soc>100||target<50||target>100||sent||soc<target)return false;sent=true;return true;}
 }
 /** Hysteresis/debounce is handled upstream. Invalid observations leave state unknown. */
 public static final class EventTracker {
  private final Map<String,Long> active=new HashMap<>();
  public long observe(String type,long at,Boolean abnormal){if(abnormal==null)return -1;if(abnormal){active.putIfAbsent(type,at);return -1;}Long start=active.remove(type);return start==null||at<start?-1:at-start;}
 }
 public static String batteryQuality(BatterySample s,long now){if(s==null)return "NO_DATA";if(now<s.at||now-s.at>5000)return "STALE";return s.valid()?"VALID":"INVALID";}
 public static double coverage(double matchedKm,double totalKm){if(!finite(matchedKm)||matchedKm<0||!finite(totalKm)||totalKm<=0||matchedKm>totalKm+1e-6)return NA;return Math.min(100,100*matchedKm/totalKm);}
 /** No interpretation without exact, validated firmware mapping. */
 public static String[] protectionLabels(long bits,Map<Integer,String> confirmed){ArrayList<String> out=new ArrayList<>();for(int i=0;i<64;i++)if((bits&(1L<<i))!=0)out.add(confirmed!=null&&confirmed.containsKey(i)?confirmed.get(i):"未知保护位 "+i);return out.toArray(new String[0]);}
}
