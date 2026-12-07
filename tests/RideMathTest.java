package io.bmsride.monitor;
public class RideMathTest {
 static void ck(boolean x){if(!x)throw new AssertionError();}
 public static void main(String[] args){ck(Math.abs(RideMath.wh(60,-10,1000)-1d/6)<1e-9);ck(RideMath.wh(60,10,1000)==0);ck(RideMath.wh(60,-10,4000)==0);ck(RideMath.range(60,30,18)==100);ck(RideMath.combine(20,0,15)==15);ck(Double.isNaN(RideMath.combine(20,0,Double.NaN)));ck(RideMath.duration(3661000).equals("01:01:01"));RideMath.Stats s=new RideMath.Stats();s.sample(1000,true,true,true,10,0,60,-10,80);s.sample(2000,true,true,true,10,.003,60,-10,79);ck(s.wh>0&&s.coveredKm==.003&&s.peakW==600);s.gap();s.sample(8000,true,true,true,10,.01,60,-10,78);ck(s.coveredKm==.003);System.out.println("RideMathTest PASS");}
}
