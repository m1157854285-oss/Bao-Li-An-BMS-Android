package io.bmsride.monitor;
/** A common, explicitly non-zero baseline for every row; invalid cells never become zero volts. */
final class CellChartScale {
 final double min,max,base,top;
 CellChartScale(double[] v){double lo=Double.POSITIVE_INFINITY,hi=Double.NEGATIVE_INFINITY;for(double x:v)if(valid(x)){lo=Math.min(lo,x);hi=Math.max(hi,x);}min=lo;max=hi;if(!hasData()){base=0;top=1;}else{base=Math.max(0,Math.floor((lo-.005)*100)/100);top=Math.max(base+.020,Math.ceil((hi+.005)*100)/100);}}
 static boolean valid(double x){return Double.isFinite(x)&&x>0&&x<=5;}
 boolean hasData(){return min<=max;}
 double fraction(double x){return valid(x)&&hasData()?Math.max(0,Math.min(1,(x-base)/(top-base))):0;}
 int band(double x){return !valid(x)||!hasData()||max<=min?0:x==max?1:x==min?-1:0;}
 static int columns(float widthDp){return widthDp>=300?5:widthDp>=232?4:widthDp>=174?3:2;}
 static int rows(int count,int cols){return count<=0?0:(count+cols-1)/cols;}
}
