package io.bmsride.monitor;
public class WidgetDisplayTest {
 static int n;
 static void check(boolean ok){n++;if(!ok)throw new AssertionError("Widget check "+n);}
 public static void main(String[] args){
  check(!WidgetDisplay.fresh(0,1000,false));check(WidgetDisplay.fresh(1000,1000,false));
  check(WidgetDisplay.fresh(1000,16000,false));check(!WidgetDisplay.fresh(1000,16001,false));
  check(!WidgetDisplay.fresh(1000,999,false));check(!WidgetDisplay.fresh(1000,1100,true));
  check(!WidgetDisplay.expanded(180,100));check(!WidgetDisplay.expanded(229,180));
  check(!WidgetDisplay.expanded(230,179));check(WidgetDisplay.expanded(230,180));check(WidgetDisplay.expanded(320,250));
  check(Double.isNaN(WidgetDisplay.value(false,66.7)));check(WidgetDisplay.value(true,-12.3)==-12.3);
  check(Double.isNaN(WidgetDisplay.value(true,Double.POSITIVE_INFINITY)));check(Double.isNaN(WidgetDisplay.nonnegative(true,-1)));
  check(WidgetDisplay.nonnegative(true,0)==0);check(Double.isNaN(WidgetDisplay.soc(true,100.1)));check(Double.isNaN(WidgetDisplay.soc(true,-.1)));
  check(WidgetDisplay.soc(true,0)==0);check(WidgetDisplay.soc(true,100)==100);check(Double.isNaN(WidgetDisplay.soc(false,76)));
  check(WidgetDisplay.progress(76.4)==764);check(WidgetDisplay.progress(Double.NaN)==0);check(WidgetDisplay.progress(101)==1000);
  check(WidgetDisplay.metric(Double.NaN,1," V").equals("—"));check(WidgetDisplay.metric(-12.3,1," A").equals("-12.3 A"));
  check(WidgetDisplay.metric(0,0," km/h").equals("0 km/h"));
  check(WidgetDisplay.status(0,false,false).equals("待监测"));check(WidgetDisplay.status(1,false,true).equals("历史采样"));
  check(WidgetDisplay.status(1,true,false).equals("BMS无数据"));check(WidgetDisplay.status(1,true,true).equals("采样有效"));
  System.out.println("PASS WidgetDisplay: "+n+" checks (size, validity, freshness, formatting)");
 }
}
