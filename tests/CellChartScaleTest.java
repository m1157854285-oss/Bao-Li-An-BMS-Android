package io.bmsride.monitor;
public class CellChartScaleTest {
 static void check(boolean ok){if(!ok)throw new AssertionError();}
 public static void main(String[] args){CellChartScale s=new CellChartScale(new double[]{3.315,3.352,3.335,Double.NaN,0});check(s.hasData());check(s.min==3.315&&s.max==3.352);check(s.base<s.min&&s.top>s.max);check(s.band(3.315)==-1&&s.band(3.352)==1&&s.band(3.335)==0);check(s.fraction(3.352)>s.fraction(3.315));check(s.fraction(Double.NaN)==0&&!CellChartScale.valid(0));CellChartScale same=new CellChartScale(new double[]{3.3,3.3});check(same.band(3.3)==0&&same.top-same.base>=.019999);check(!new CellChartScale(new double[]{Double.NaN,0}).hasData());check(CellChartScale.columns(300)==5&&CellChartScale.columns(280)==4);check(CellChartScale.rows(20,5)==4&&CellChartScale.rows(20,4)==5&&CellChartScale.rows(32,5)==7);check(CellChartScale.rows(0,5)==0);check(CellChartScale.columns(140)==2);System.out.println("CellChartScale PASS 12 checks");}
}
