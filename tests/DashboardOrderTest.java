package io.bmsride.monitor;
import java.util.*;
public class DashboardOrderTest {
 static void check(boolean ok){if(!ok)throw new AssertionError();}
 public static void main(String[] args){List<String> d=DashboardOrder.defaults();check(d.size()==12);check(DashboardOrder.normalize(null).equals(d));List<String> a=DashboardOrder.normalize("电压,电量,无效,电压");check(a.size()==12&&a.get(0).equals("电压")&&a.get(1).equals("电量"));check(!DashboardOrder.move(a,0,-1));check(!DashboardOrder.move(a,11,1));check(DashboardOrder.move(a,0,1)&&a.get(0).equals("电量"));String s=DashboardOrder.encode(a);check(DashboardOrder.normalize(s).equals(a));check(DashboardOrder.visible(s,new HashSet<>(Arrays.asList("电压","电量"))).equals(Arrays.asList("电量","电压")));check(DashboardOrder.visible(s,Collections.emptySet()).isEmpty());check(DashboardOrder.visible(s,null).size()==12);System.out.println("DashboardOrder PASS 10 checks");}
}
