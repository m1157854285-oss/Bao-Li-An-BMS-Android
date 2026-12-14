package io.bmsride.monitor;

/** Display-only rules shared by every widget size; never modifies BMS or ride data. */
final class WidgetDisplay {
 static final long FRESH_MS=15000;
 static boolean fresh(long at,long now,boolean stopped){return !stopped&&at>0&&now>=at&&now-at<=FRESH_MS;}
 static boolean expanded(int widthDp,int heightDp){return widthDp>=230&&heightDp>=180;}
 static double value(boolean valid,double n){return valid&&Double.isFinite(n)?n:Double.NaN;}
 static double nonnegative(boolean valid,double n){return n>=0?value(valid,n):Double.NaN;}
 static double soc(boolean valid,double n){return n<=100?nonnegative(valid,n):Double.NaN;}
 static int progress(double soc){return Double.isFinite(soc)?(int)Math.round(Math.max(0,Math.min(100,soc))*10):0;}
 static String metric(double n,int decimals,String unit){return Double.isFinite(n)?RideMath.number(n,decimals)+unit:"—";}
 static String status(long at,boolean fresh,boolean bms){return at<=0?"待监测":!fresh?"历史采样":bms?"采样有效":"BMS无数据";}
}
