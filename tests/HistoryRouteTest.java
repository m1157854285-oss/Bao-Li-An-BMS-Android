package io.bmsride.monitor;
public final class HistoryRouteTest {
 public static void main(String[] args){HistoryRoute r=new HistoryRoute();r.add(31,121,true);r.add(31.1,121.1,false);r.add(31.2,121.2,true);r.add(Double.NaN,1,false);r.add(31.3,121.3,false);r.add(91,1,false);r.add(31.4,121.4,false);if(r.count!=5||r.segments.size()!=4||r.segments.get(0).size()!=2||r.segments.get(1).size()!=1||r.segments.get(2).get(0).lat!=31.3||r.segments.get(3).get(0).lon!=121.4)throw new AssertionError("route segmentation");System.out.println("HistoryRoute PASS: valid points, invalid coordinates, explicit breaks and order");}
}
