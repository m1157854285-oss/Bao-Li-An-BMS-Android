package io.bmsride.monitor;
public class LegacyMileageTest {
 static void check(boolean value){if(!value)throw new AssertionError();}
 static void reject(double c,String v){try{LegacyMileage.absolute(c,v);throw new AssertionError("accepted invalid input");}catch(IllegalArgumentException ok){}}
 public static void main(String[] args){
 double total=LegacyMileage.absolute(0,"1286.35");check(total==1286.35);check(LegacyMileage.absolute(total,"1286.35")==total);
 Odometer o=new Odometer(total);o.addMeters(650);check(Math.abs(o.total()-1287)<1e-9);o.resetTrip();check(Math.abs(o.total()-1287)<1e-9);
 check(LegacyMileage.absolute(o.total(),"1300.25")==1300.25);reject(1287,"1286.35");reject(0,"-1");reject(0,"NaN");reject(0,"Infinity");reject(0,"1e9");reject(0,"100000001");reject(0,"");reject(0,"1.1234567");reject(Double.NaN,"20");
 System.out.println("PASS legacy odometer absolute migration / repeat-safe / trip reset / invalid input rejection");
 }
}
