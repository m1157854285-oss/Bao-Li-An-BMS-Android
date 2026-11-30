package io.bmsride.monitor;

/** Phone GPS speed, responsive at walking pace; suppress only near-zero noise. */
final class GpsFilter {
    static final long MAX_AGE_MS=5000, PEAK_MAX_AGE_MS=30000;
    // Speed accuracy is independent of horizontal position accuracy. A delayed or
    // position-imprecise fix can contribute a peak, but not current speed/distance.
    static double peak(long at,long now,long sessionStart,double accuracy,double mps,double speedAccuracy){
        if(at<sessionStart||at>now||now-at>PEAK_MAX_AGE_MS||!Double.isFinite(mps)||mps<0||mps>60)return Double.NaN;
        boolean precisePosition=Double.isFinite(accuracy)&&accuracy>0&&accuracy<=35;
        boolean preciseSpeed=Double.isFinite(speedAccuracy)&&speedAccuracy>=0&&speedAccuracy<=0.8&&Double.isFinite(accuracy)&&accuracy>0&&accuracy<=75;
        if(!precisePosition&&!preciseSpeed)return Double.NaN;
        if(now-at>MAX_AGE_MS&&!preciseSpeed)return Double.NaN;
        return mps<0.25?0:mps*3.6;
    }
    static final class Result {
        final double kmh, meters;
        Result(double kmh,double meters){this.kmh=kmh;this.meters=meters;}
    }
    private long lastAt=-1;
    private double lastMps;
    void reset(){lastAt=-1;lastMps=0;}
    Result add(long at,double accuracy,double mps,double speedAccuracy){
        if(at<0||!Double.isFinite(accuracy)||accuracy<=0||accuracy>35||!Double.isFinite(mps)||mps<0||mps>60){reset();return new Result(Double.NaN,0);}
        if(lastAt>=0&&at<=lastAt){return new Result(Double.NaN,0);}
        long dt=lastAt<0?0:at-lastAt;
        // No multi-sample start gate or hard speed-accuracy rejection.
        // The speed estimate is from the GNSS provider, not position drift.
        double effective=mps<0.25?0:mps;
        double distance=dt>0&&dt<=MAX_AGE_MS?(lastMps+effective)*0.5*dt/1000.0:0;
        lastAt=at;lastMps=effective;
        return new Result(effective*3.6,distance);
    }
}
