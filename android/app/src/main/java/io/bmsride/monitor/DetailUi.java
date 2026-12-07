package io.bmsride.monitor;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Shared native detail-page toolkit. No data collection or storage changes. */
final class DetailUi {
 static boolean light(MainActivity a){return a.BG==0xfff3f6fa;}
 static GradientDrawable surface(MainActivity a,int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(a.dp(radius));d.setStroke(a.dp(1),a.BORDER);return d;}
 static LinearLayout content(MainActivity a){LinearLayout c=a.vertical();c.setBackgroundColor(a.BG);c.setPadding(a.dp(14),a.dp(12),a.dp(14),a.dp(16));return c;}
 static LinearLayout section(MainActivity a,LinearLayout parent,String title){LinearLayout c=a.card();LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=a.dp(10);parent.addView(c,p);if(!title.isEmpty()){c.addView(a.label(title,15,a.FG,true));a.gap(c,10);}return c;}
 static ScrollView scroll(MainActivity a,LinearLayout c){ScrollView s=new ScrollView(a);s.setFillViewport(false);s.setBackgroundColor(a.BG);s.addView(c);return s;}
 static TextView note(MainActivity a,LinearLayout parent,String text){LinearLayout c=section(a,parent,"");TextView t=a.label(text,13,a.MUT,false);t.setLineSpacing(a.dp(4),1.1f);c.addView(t);return t;}
 static MetricPanel metrics(MainActivity a,LinearLayout parent,String title,String note,String... pairs){LinearLayout c=section(a,parent,title);MetricPanel m=new MetricPanel(a);c.addView(m);m.update("",a.MUT,note,pairs);return m;}
 static void field(MainActivity a,EditText t){t.setTextColor(a.FG);t.setHintTextColor(a.MUT);t.setTextSize(16);t.setPadding(a.dp(12),a.dp(10),a.dp(12),a.dp(10));t.setMinHeight(a.dp(48));t.setBackground(surface(a,a.BG,10));}
 static void spinner(MainActivity a,Spinner s){s.setBackgroundTintList(ColorStateList.valueOf(a.BLUE));s.setPadding(a.dp(10),a.dp(5),a.dp(10),a.dp(5));s.setMinimumHeight(a.dp(48));}
 static ArrayAdapter<String> spinnerAdapter(MainActivity a,String[] items){return new ArrayAdapter<String>(a,android.R.layout.simple_spinner_dropdown_item,items){@Override public View getView(int p,View v,ViewGroup g){TextView t=(TextView)super.getView(p,v,g);t.setTextColor(a.FG);return t;}@Override public View getDropDownView(int p,View v,ViewGroup g){TextView t=(TextView)super.getDropDownView(p,v,g);t.setTextColor(a.FG);t.setBackgroundColor(a.CARD);return t;}};}
 static String time(long ms){return ms>0?new SimpleDateFormat("yyyy-MM-dd HH:mm:ss",Locale.CHINA).format(new Date(ms)):"—";}
 static String value(JSONObject j,String k){return j==null||!j.has(k)||j.isNull(k)?"—":j.optString(k,"—");}
 static void copy(MainActivity a,String label,String text){android.content.ClipboardManager cm=(android.content.ClipboardManager)a.getSystemService(android.content.Context.CLIPBOARD_SERVICE);if(cm!=null)cm.setPrimaryClip(android.content.ClipData.newPlainText(label,text));Toast.makeText(a,"已复制",Toast.LENGTH_SHORT).show();}
 static Builder builder(MainActivity a){return new Builder(a);}
 static final class Builder extends AlertDialog.Builder {
  final MainActivity a;
  Builder(MainActivity a){super(a,light(a)?android.R.style.Theme_Material_Light_Dialog_Alert:android.R.style.Theme_Material_Dialog_Alert);this.a=a;}
  @Override public Builder setTitle(CharSequence title){LinearLayout bar=a.vertical();bar.setPadding(a.dp(20),a.dp(18),a.dp(20),a.dp(12));bar.setBackgroundColor(a.CARD);TextView brand=a.label("保锂安  /  详情",11,a.BLUE,true);bar.addView(brand);a.gap(bar,6);bar.addView(a.label(title.toString(),20,a.FG,true));a.gap(bar,12);View line=new View(a);line.setBackgroundColor(a.BORDER);bar.addView(line,new LinearLayout.LayoutParams(-1,a.dp(1)));super.setCustomTitle(bar);return this;}
  @Override public Builder setItems(CharSequence[] items,DialogInterface.OnClickListener listener){super.setAdapter(new BaseAdapter(){public int getCount(){return items.length;}public Object getItem(int i){return items[i];}public long getItemId(int i){return i;}public View getView(int i,View old,ViewGroup parent){LinearLayout row=new LinearLayout(a);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(a.dp(14),a.dp(9),a.dp(14),a.dp(9));row.setBackgroundColor(a.BG);TextView index=a.label(String.format(Locale.CHINA,"%02d",i+1),12,a.BLUE,true);index.setGravity(Gravity.CENTER);index.setBackground(surface(a,a.CARD,9));row.addView(index,new LinearLayout.LayoutParams(a.dp(36),a.dp(36)));TextView text=a.label(items[i].toString(),15,a.FG,false);text.setPadding(a.dp(12),a.dp(8),a.dp(8),a.dp(8));row.addView(text,new LinearLayout.LayoutParams(0,-2,1));TextView arrow=a.label("›",24,a.MUT,false);row.addView(arrow);return row;}},listener);return this;}
  @Override public AlertDialog show(){AlertDialog d=super.show();decorate(a,d);return d;}
 }
 static void decorate(MainActivity a,AlertDialog d){for(int which:new int[]{AlertDialog.BUTTON_POSITIVE,AlertDialog.BUTTON_NEGATIVE,AlertDialog.BUTTON_NEUTRAL}){Button b=d.getButton(which);if(b!=null){b.setAllCaps(false);b.setTextColor(which==AlertDialog.BUTTON_POSITIVE?a.BLUE:a.MUT);b.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));b.setMinHeight(a.dp(48));}}}
 static void show(MainActivity a,String title,LinearLayout c){builder(a).setTitle(title).setView(scroll(a,c)).setPositiveButton("关闭",null).show();}
}
