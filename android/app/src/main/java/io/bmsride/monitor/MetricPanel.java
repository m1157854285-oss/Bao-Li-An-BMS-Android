package io.bmsride.monitor;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Objects;
/** Two-column native metric tiles. Stable view instances during live refresh. */
final class MetricPanel extends LinearLayout {
 final MainActivity a; final TextView status, note; final LinearLayout grid;
 TextView[] names=new TextView[0], values=new TextView[0];
 MetricPanel(MainActivity a){super(a);this.a=a;setOrientation(VERTICAL);
 status=a.label("等待数据",13,a.MUT,true);status.setPadding(0,0,0,a.dp(9));addView(status);
 grid=a.vertical();addView(grid);note=a.label("",12,a.MUT,false);note.setLineSpacing(a.dp(3),1.05f);note.setPadding(0,a.dp(8),0,0);addView(note);note.setVisibility(GONE);}
 void update(String state,int stateColor,String help,String... pairs){
  showText(status,state);status.setTextColor(stateColor);status.setVisibility(state.isEmpty()?GONE:VISIBLE);
  int n=pairs.length/2;if(values.length!=n){grid.removeAllViews();names=new TextView[n];values=new TextView[n];LinearLayout row=null;
   for(int i=0;i<n;i++){if(i%2==0){row=new LinearLayout(a);LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,-2);rp.bottomMargin=a.dp(7);grid.addView(row,rp);}
    LinearLayout tile=a.vertical();tile.setPadding(a.dp(11),a.dp(10),a.dp(11),a.dp(10));GradientDrawable bg=new GradientDrawable();bg.setColor(a.BG==0xfff3f6fa?0xfff0f4f8:0xff0e1929);bg.setCornerRadius(a.dp(11));bg.setStroke(a.dp(1),a.BORDER);tile.setBackground(bg);
    names[i]=a.label("",12,a.MUT,false);names[i].setMinLines(2);names[i].setMaxLines(2);names[i].setEllipsize(android.text.TextUtils.TruncateAt.END);tile.addView(names[i],new LinearLayout.LayoutParams(-1,-2));a.gap(tile,5);
    values[i]=a.label("",21,a.FG,true);values[i].setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));values[i].setSingleLine(true);values[i].setAutoSizeTextTypeUniformWithConfiguration(12,21,1,android.util.TypedValue.COMPLEX_UNIT_SP);tile.addView(values[i],new LinearLayout.LayoutParams(-1,a.dp(34)));
    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);if(i%2!=0)lp.leftMargin=a.dp(7);row.addView(tile,lp);
    if(i==n-1&&i%2==0){LinearLayout.LayoutParams empty=new LinearLayout.LayoutParams(0,1,1);empty.leftMargin=a.dp(7);row.addView(new View(a),empty);}
   }
  }
  for(int i=0;i<n;i++){showText(names[i],pairs[2*i]);String v=pairs[2*i+1];showText(values[i],v);values[i].setTextColor(v.contains("—")||v.equals("未知")||v.equals("学习中")?a.MUT:a.FG);}
  showText(note,help);note.setVisibility(help.isEmpty()?GONE:VISIBLE);
 }
 void tint(int index,int color){if(index>=0&&index<values.length&&!values[index].getText().toString().contains("—"))values[index].setTextColor(color);}
 private void showText(TextView t,String v){if(!Objects.equals(t.getText().toString(),v))t.setText(v);}
}
