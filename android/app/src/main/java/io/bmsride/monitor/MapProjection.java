package io.bmsride.monitor;
/** Normalized Web Mercator coordinates for WGS84 GPS and OSM tiles. */
final class MapProjection {
 static final int MAX_ZOOM=19;
 static final double LIMIT=85.0511287798066;
 static double x(double lon){return (lon+180)/360;}
 static double y(double lat){double r=Math.toRadians(Math.max(-LIMIT,Math.min(LIMIT,lat)));return Math.max(0,Math.min(1,(1-Math.log(Math.tan(r)+1/Math.cos(r))/Math.PI)/2));}
 static double near(double x,double ref){return x+Math.rint(ref-x);}
 static double clampY(double y){return Math.max(0,Math.min(1,y));}
 static boolean valid(double lat,double lon){return Double.isFinite(lat)&&Double.isFinite(lon)&&Math.abs(lat)<=90&&Math.abs(lon)<=180;}
 static int fit(double dx,double dy,double w,double h,double tile){if(w<=0||h<=0)return 0;double scale=Math.min(w/Math.max(1e-12,dx),h/Math.max(1e-12,dy))/tile;return Math.max(0,Math.min(MAX_ZOOM,(int)Math.floor(Math.log(scale)/Math.log(2))));}
 static int wrapTile(int x,int z){return Math.floorMod(x,1<<z);}
 static double world(int zoom,double tile){return tile*(1<<zoom);}
}
