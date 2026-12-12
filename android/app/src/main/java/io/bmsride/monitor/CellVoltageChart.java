package io.bmsride.monitor;
import android.graphics.*;
import android.view.View;
import org.json.JSONArray;
import java.util.*;
/** Native wrapped chart: 4/5 wide columns rather than 20 tiny columns. */
final class CellVoltageChart extends View {
 final MainActivity a; final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG); double[] cells=new double[0]; CellChartScale scale=new CellChartScale(cells); int cols=5;
 CellVoltageChart(MainActivity a){super(a);this.a=a;setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);setContentDescription("等待有效电芯数据");}
 void update(JSONArray src,boolean fresh){int n=fresh&&src!=null?Math.min(32,src.length()):0;double[] next=new double[n];for(int i=0;i<n;i++)next[i]=src.optDouble(i,Double.NaN);if(Arrays.equals(cells,next))return;boolean resize=cells.length!=n;cells=next;scale=new CellChartScale(cells);if(resize)requestLayout();StringBuilder desc=new StringBuilder("电芯柱状图，单位伏");for(int i=0;i<n;i++)desc.append("；第").append(i+1).append("串 ").append(CellChartScale.valid(cells[i])?fmt(cells[i]):"未知");setContentDescription(n==0?"等待有效电芯数据":desc.toString());invalidate();}
 int dp(float x){return Math.round(x*getResources().getDisplayMetrics().density);}
 float sp(float x){return Math.min(x*getResources().getDisplayMetrics().scaledDensity,dp(x+4));}
 String fmt(double x){return String.format(Locale.ROOT,"%.3f",x);}
 @Override protected void onMeasure(int ws,int hs){int width=MeasureSpec.getSize(ws);cols=CellChartScale.columns(width/getResources().getDisplayMetrics().density);int height=cells.length==0?dp(62):dp(36)+CellChartScale.rows(cells.length,cols)*dp(120);setMeasuredDimension(resolveSize(width,ws),resolveSize(height,hs));}
 void label(Canvas c,String s,float x,float y,float max,float textSize,int color,boolean bold){p.setStyle(Paint.Style.FILL);p.setTypeface(bold?Typeface.DEFAULT_BOLD:Typeface.DEFAULT);p.setTextAlign(Paint.Align.CENTER);p.setTextSize(textSize);float w=p.measureText(s);if(w>max&&w>0)p.setTextSize(textSize*max/w);p.setColor(color);c.drawText(s,x,y,p);}
 @Override protected void onDraw(Canvas c){super.onDraw(c);float width=getWidth();if(width<=0)return;if(!scale.hasData()){label(c,"等待有效电芯数据",width/2,dp(30),width-dp(8),sp(14),a.MUT,false);return;}
 label(c,"统一局部刻度 "+fmt(scale.base)+"–"+fmt(scale.top)+" V"+(scale.base>0?"（非零起点）":""),width/2,dp(14),width-dp(4),sp(11),a.MUT,false);
 label(c,"柱顶电压 V  ·  柱底串号",width/2,dp(29),width-dp(4),sp(11),a.MUT,false);
 float slot=width/cols;for(int i=0;i<cells.length;i++){int row=i/cols,col=i%cols;float mid=(col+.5f)*slot,top=dp(36+row*120),bottom=top+dp(91),barTop=top+dp(28),half=slot*.32f;double x=cells[i];int band=scale.band(x);int color=band>0?a.RED:band<0?a.TEAL:a.BLUE;
 p.setColor(a.BORDER);p.setStyle(Paint.Style.FILL);c.drawRoundRect(mid-half,barTop,mid+half,bottom,dp(5),dp(5),p);
 if(CellChartScale.valid(x)){float y=bottom-(float)scale.fraction(x)*(bottom-barTop);p.setColor(color);c.drawRoundRect(mid-half,y,mid+half,bottom,dp(4),dp(4),p);label(c,fmt(x),mid,y-dp(6),slot-dp(4),sp(13),band==0?a.FG:color,true);}else label(c,"—",mid,barTop-dp(6),slot-dp(4),sp(13),a.MUT,true);
 label(c,String.format(Locale.ROOT,"%02d 串",i+1),mid,bottom+dp(19),slot-dp(3),sp(12),a.MUT,false);
 }
 }
}
