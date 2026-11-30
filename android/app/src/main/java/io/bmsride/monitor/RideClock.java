package io.bmsride.monitor;
import java.util.Locale;
/** Monotonic elapsed time for GPS sessions, including stops while GPS is running. */
final class RideClock {
 private long total, started=-1;
 void start(long at){if(started<0)started=at;}
 void pause(long at){if(started>=0){total+=Math.max(0,at-started);started=-1;}}
 void reset(long at){total=0;if(started>=0)started=at;}
 long elapsed(long at){return total+(started>=0?Math.max(0,at-started):0);}
 static String format(long ms){long s=Math.max(0,ms)/1000;return String.format(Locale.US,"%02d:%02d:%02d",s/3600,s/60%60,s%60);}
}
