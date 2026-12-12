package io.bmsride.monitor;
public class MapProjectionTest {
 static void check(boolean ok){if(!ok)throw new AssertionError();}
 static void near(double x,double y){check(Math.abs(x-y)<1e-8);}
 public static void main(String[] args){near(MapProjection.x(0),.5);near(MapProjection.y(0),.5);near(MapProjection.y(90),0);near(MapProjection.y(-90),1);near(MapProjection.near(MapProjection.x(-179),MapProjection.x(179)),361.0/360);check(MapProjection.wrapTile(-1,3)==7);check(MapProjection.wrapTile(8,3)==0);check(MapProjection.fit(1,1,256,256,256)==0);check(MapProjection.fit(0,0,256,256,256)==19);check(MapProjection.fit(.01,.01,256,256,256)==6);check(MapProjection.valid(0,0));check(!MapProjection.valid(Double.NaN,0));check(!MapProjection.valid(91,0));check(!MapProjection.valid(0,181));near(MapProjection.world(3,256),2048);System.out.println("MapProjection PASS (15 checks)");}
}
