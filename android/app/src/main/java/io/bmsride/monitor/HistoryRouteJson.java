package io.bmsride.monitor;
import org.json.JSONArray;
/** Both offline and online map use exactly the same chronological points and breaks. */
final class HistoryRouteJson {
 static HistoryRoute read(JSONArray path){
  HistoryRoute out=new HistoryRoute();
  if(path!=null)for(int i=0;i<path.length();i++){
   JSONArray p=path.optJSONArray(i);
   if(p==null)out.add(Double.NaN,Double.NaN,true,0);
   else out.add(p.optDouble(0),p.optDouble(1),p.optBoolean(4),p.optLong(2,0));
  }
  return out;
 }
}
