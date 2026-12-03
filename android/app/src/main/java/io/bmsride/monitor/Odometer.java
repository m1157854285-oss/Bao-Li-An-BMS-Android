package io.bmsride.monitor;
/** Lifetime distance is updated once per accepted distance increment, never at trip reset. */
final class Odometer {
 private double total, trip;
 Odometer(double saved){total=Double.isFinite(saved)&&saved>=0?saved:0;}
 boolean addMeters(double meters){if(!Double.isFinite(meters)||meters<=0)return false;double km=meters/1000.0;if(!Double.isFinite(total+km)||!Double.isFinite(trip+km))return false;total+=km;trip+=km;return true;}
 double total(){return total;}
 double trip(){return trip;}
 void resetTrip(){trip=0;}
}
