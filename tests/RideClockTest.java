package io.bmsride.monitor;
public class RideClockTest {
 static void check(boolean x){if(!x)throw new AssertionError();}
 public static void main(String[] args){RideClock c=new RideClock();check(c.elapsed(1000)==0);c.start(1000);c.start(2000);check(c.elapsed(3500)==2500);c.pause(4000);c.pause(8000);check(c.elapsed(9000)==3000);c.start(10000);check(c.elapsed(12000)==5000);c.reset(12000);check(c.elapsed(13000)==1000);c.pause(15000);c.reset(20000);check(c.elapsed(30000)==0);check(RideClock.format(3661000).equals("01:01:01"));System.out.println("PASS start/pause/resume/reset/format ride time");}
}
