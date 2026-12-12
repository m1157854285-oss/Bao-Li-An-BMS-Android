package io.bmsride.monitor;
import android.content.*;import android.graphics.Typeface;import android.graphics.drawable.GradientDrawable;import android.net.Uri;import android.view.*;import android.widget.*;import org.json.*;
/** Shared card styles and historical ride endpoint navigation only. */
final class Rev10Ui {
 final Rev7Ui ui; final MainActivity a;
 Rev10Ui(Rev7Ui ui){this.ui=ui;a=ui.a;}
 GradientDrawable bg(int color,int border,int radius){GradientDrawable d=new GradientDrawable();d.setColor(a.BG==0xfff3f6fa?a.CARD:color);d.setCornerRadius(a.dp(radius));d.setStroke(a.dp(1),a.BORDER);return d;}
 void style(LinearLayout c){c.setBackground(bg(0xff131f31,0xff273950,18));c.setPadding(a.dp(15),a.dp(14),a.dp(15),a.dp(14));}
 void styleAction(TextView b){b.setBackground(bg(0xff1b3045,0xff34506b,12));b.setTextColor(a.BLUE);b.setMinHeight(a.dp(44));b.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);b.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));b.setTextSize(14);b.setPadding(a.dp(14),a.dp(12),a.dp(14),a.dp(12));}
 // All seven analysis modules were removed at the user's request. Keep the navigation slot.
 void analysis(){TextView empty=a.label("暂无分析项目",14,a.MUT,false);empty.setGravity(Gravity.CENTER);a.body.addView(empty,new LinearLayout.LayoutParams(-1,a.dp(120)));}
 void toast(String s){Toast.makeText(a,s,Toast.LENGTH_SHORT).show();}
 JSONObject endpoint(JSONObject ride){JSONArray path=ride.optJSONArray("path");if(path==null||path.length()==0)return null;JSONArray end=path.optJSONArray(path.length()-1);if(end==null)return null;try{double lat=end.optDouble(0),lon=end.optDouble(1);if(!Double.isFinite(lat)||!Double.isFinite(lon)||Math.abs(lat)>90||Math.abs(lon)>180)return null;return new JSONObject().put("lat",lat).put("lon",lon).put("at",ride.optLong("end",ride.optLong("at"))).put("reason","历史轨迹末点（非确认停车点）").put("device",ride.optString("device"));}catch(JSONException ex){return null;}}
 void navigate(JSONObject j){if(j==null){toast("没有可用停车位置");return;}double lat=j.optDouble("lat"),lon=j.optDouble("lon");if(!Double.isFinite(lat)||!Double.isFinite(lon)||Math.abs(lat)>90||Math.abs(lon)>180){toast("坐标无效");return;}Uri uri=Uri.parse("amapuri://route/plan/").buildUpon().appendQueryParameter("sourceApplication","保锂安").appendQueryParameter("dlat",Double.toString(lat)).appendQueryParameter("dlon",Double.toString(lon)).appendQueryParameter("dname","历史轨迹末点").appendQueryParameter("dev","1").appendQueryParameter("t","2").build();try{a.startActivity(new Intent(Intent.ACTION_VIEW,uri).setPackage("com.autonavi.minimap"));}catch(ActivityNotFoundException|SecurityException ex){DetailUi.builder(a).setTitle("无法打开高德地图").setMessage("可复制历史轨迹末点的原始 GPS 坐标。此位置并非确认停车点。").setNegativeButton("关闭",null).setPositiveButton("复制坐标",(d,w)->copy(j)).show();}}
 void copy(JSONObject j){if(j==null){toast("没有坐标");return;}((ClipboardManager)a.getSystemService(Context.CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("WGS84 GPS",j.optDouble("lat")+","+j.optDouble("lon")));toast("已复制原始GPS坐标");}
}
