package io.bmsride.monitor;
import java.util.*;
/** Stable metric IDs; preferences from older versions have no order. */
final class DashboardOrder {
 private static final String[] DEFAULT={"电量","续航","单次里程","最高速度","平均耗电","骑行时间","功率","电流","电压","温度","海拔","坡度"};
 static List<String> defaults(){return new ArrayList<>(Arrays.asList(DEFAULT));}
 static List<String> normalize(String stored){LinkedHashSet<String> ids=new LinkedHashSet<>();List<String> known=defaults();if(stored!=null)for(String s:stored.split(","))if(known.contains(s))ids.add(s);ids.addAll(known);return new ArrayList<>(ids);}
 static String encode(List<String> ids){return String.join(",",normalize(String.join(",",ids)));}
 static boolean move(List<String> ids,int i,int delta){int n=i+delta;if(i<0||i>=ids.size()||n<0||n>=ids.size()||Math.abs(delta)!=1)return false;Collections.swap(ids,i,n);return true;}
 static List<String> visible(String order,Set<String> checked){List<String> ids=normalize(order);if(checked!=null)ids.removeIf(id->!checked.contains(id));return ids;}
}
