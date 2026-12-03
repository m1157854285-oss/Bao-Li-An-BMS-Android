package io.bmsride.monitor;
public class OdometerTest {
 static void check(boolean x){if(!x)throw new AssertionError();}
 static void near(double a,double b){check(Math.abs(a-b)<1e-9);}
 public static void main(String[] args){
  Odometer o=new Odometer(0);check(o.addMeters(1250));near(o.trip(),1.25);near(o.total(),1.25);o.resetTrip();near(o.trip(),0);near(o.total(),1.25);o.resetTrip();near(o.total(),1.25);
  o.addMeters(750);o.addMeters(500);near(o.trip(),1.25);near(o.total(),2.5);check(!o.addMeters(Double.NaN)&&!o.addMeters(-1)&&!o.addMeters(0));near(o.total(),2.5);
  long saved=Double.doubleToRawLongBits(o.total());Odometer reloaded=new Odometer(Double.longBitsToDouble(saved));near(reloaded.trip(),0);near(reloaded.total(),2.5);reloaded.addMeters(100);near(reloaded.total(),2.6);near(reloaded.trip(),.1);near(new Odometer(Double.NaN).total(),0);
  System.out.println("PASS lifetime/trip distance increments / repeated resets / saved double roundtrip / invalid distance rejection");
 }
}
