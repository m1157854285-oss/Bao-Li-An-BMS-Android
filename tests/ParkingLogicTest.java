package io.bmsride.monitor;
public class ParkingLogicTest {
 static int n; static void check(boolean b){n++;if(!b)throw new AssertionError("test "+n);}
 static ParkingLogic.Point p(long at,double lat,double acc){return new ParkingLogic.Point(lat,116.4,acc,at,1700000000000L+at);}
 static void move(ParkingLogic x){x.observe("A",p(1000,39.9,5),12,-5,true,true,1000);}
 static void stop(ParkingLogic x){for(long t=2000;t<=12000;t+=2000)x.observe("A",p(t,39.9,5),0,.2,true,true,t);}
 public static void main(String[] a){ParkingLogic x=new ParkingLogic();stop(x);check(x.confirm("A",12000)==null);x.reset();move(x);stop(x);check(x.confirm("B",12000)==null);check(x.confirm("A",12000)!=null);check(x.confirm("A",12000)==null);move(x);stop(x);check(x.confirm("A",30000)==null);x.reset();move(x);stop(x);x.observe("A",p(13000,39.9,5),4,0,true,true,13000);check(x.confirm("A",14000)==null);x.reset();move(x);stop(x);x.observe("A",p(13000,39.9,5),0,5,true,true,13000);check(x.confirm("A",14000)==null);check(ParkingLogic.distance(p(1000,39.9,5),p(2000,39.901,5))>100);check(!p(1000,99,5).valid());System.out.println("ParkingLogic PASS "+n);}
}
