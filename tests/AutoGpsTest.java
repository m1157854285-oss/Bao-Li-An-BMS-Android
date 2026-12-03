package io.bmsride.monitor;
public class AutoGpsTest {
 static void check(boolean x){if(!x)throw new AssertionError();}
 public static void main(String[] args){
  AutoGps a=new AutoGps(false);check(!a.shouldArm());a.connection(true);check(!a.shouldArm());a.setEnabled(true);check(a.shouldArm());
  check(!a.moving(1000,0.7,0.2));check(!a.moving(2000,3,0.2));check(!a.moving(3000,0,0.2));check(!a.moving(4000,4,0.2));check(!a.moving(4000,4,0.2));check(a.moving(5000,4,0.2));
  a.resetMotion();check(!a.moving(6000,4,0.2));check(!a.moving(12000,4,0.2));check(!a.moving(13000,4,2));check(!a.moving(14000,4,Double.NaN));check(a.moving(15000,4,Double.NaN));
  a.manualPause();check(a.held()&&!a.shouldArm());a.connection(true);check(!a.shouldArm());check(!a.moving(16000,20,0.1));a.connection(false);check(!a.shouldArm());a.connection(true);check(a.shouldArm());check(!a.moving(17000,20,0.1));check(a.moving(18000,20,0.1));
  a.manualPause();a.setEnabled(false);check(!a.shouldArm());a.setEnabled(true);check(a.shouldArm());check(!a.moving(19000,20,0.1));
  RideClock clock=new RideClock();check(clock.elapsed(1000)==0);if(a.moving(20000,20,0.1))clock.start(20000);check(clock.elapsed(21000)==1000);clock.pause(22000);check(clock.elapsed(40000)==2000);clock.start(41000);check(clock.elapsed(42000)==3000);
  System.out.println("PASS opt-in / connected gate / stationary noise / two distinct fixes / accuracy / pause and reconnect / ride clock");
 }
}
