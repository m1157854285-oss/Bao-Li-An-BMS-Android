package io.bmsride.monitor;
/** Opt-in automatic ride start; manual pause wins until next connection or re-enable. */
final class AutoGps {
 private boolean enabled, connected, held;
 private long movingAt=-1;
 AutoGps(boolean enabled){this.enabled=enabled;}
 boolean enabled(){return enabled;}
 boolean connected(){return connected;}
 boolean held(){return held;}
 void setEnabled(boolean value){if(enabled!=value){enabled=value;held=false;resetMotion();}}
 void connection(boolean value){if(connected!=value){connected=value;held=false;resetMotion();}}
 void manualPause(){held=true;resetMotion();}
 boolean shouldArm(){return enabled&&connected&&!held;}
 void resetMotion(){movingAt=-1;}
 boolean moving(long at,double kmh,double speedAccuracy){
  if(!shouldArm()||!Double.isFinite(kmh)||kmh<2.0||(Double.isFinite(speedAccuracy)&&(speedAccuracy<0||speedAccuracy>1.0))){resetMotion();return false;}
  if(movingAt>=0&&at<=movingAt)return false;
  boolean trigger=movingAt>=0&&at-movingAt<=GpsFilter.MAX_AGE_MS;
  movingAt=at;return trigger;
 }
}
