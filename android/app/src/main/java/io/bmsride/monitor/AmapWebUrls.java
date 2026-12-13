package io.bmsride.monitor;

import java.net.URLEncoder;
import java.io.UnsupportedEncodingException;
import java.util.Locale;

/** Standalone URL builder. Does not read or modify ride history or require an SDK/key. */
public final class AmapWebUrls {
    private AmapWebUrls() {}
    private static final String BASE = "https://www.amap.com/ssr/embed/";
    private static final String SRC = "io.bmsride.monitor";
    public enum Mode { BICYCLE, E_BIKE, WALK, CAR }

    private static void valid(double lon, double lat) {
        if (Double.isNaN(lon) || Double.isInfinite(lon) || Double.isNaN(lat) || Double.isInfinite(lat)
                || lon < -180 || lon > 180 || lat < -90 || lat > 90) {
            throw new IllegalArgumentException("Invalid longitude/latitude");
        }
    }
    private static String num(double x) { return String.format(Locale.US, "%.6f", x); }
    private static String pair(double lon, double lat) {
        valid(lon, lat); return num(lon) + "," + num(lat);
    }
    private static String enc(String value) {
        try { return URLEncoder.encode(value, "UTF-8").replace("+", "%20"); }
        catch (UnsupportedEncodingException impossible) { throw new AssertionError(impossible); }
    }
    // Map center must already be GCJ-02 (AMap coordinates). Do not pass raw WGS-84.
    public static String map(double lon, double lat, int zoom) {
        valid(lon, lat);
        if (zoom < 3 || zoom > 18) throw new IllegalArgumentException("Zoom outside app range");
        return BASE + "view?lng=" + num(lon) + "&lat=" + num(lat) + "&zoom=" + zoom
                + "&maptype=roadmap&platform=pc&src=" + SRC;
    }
    // Both endpoints must already be GCJ-02. This is a newly planned route, NOT a recorded track.
    public static String route(double fromLon, double fromLat, double toLon, double toLat, Mode mode) {
        String from = pair(fromLon, fromLat), to = pair(toLon, toLat);
        if (from.equals(to)) throw new IllegalArgumentException("Same start and finish; use original track or area map");
        if (mode == null) throw new IllegalArgumentException("Missing mode");
        String type = mode == Mode.WALK ? "walk" : mode == Mode.CAR ? "car" : "ride";
        String ride = mode == Mode.E_BIKE ? "&ride_type=elebike" : mode == Mode.BICYCLE ? "&ride_type=bike" : "";
        return BASE + "dir?from=" + enc(from + ",起点") + "&to=" + enc(to + ",终点")
                + "&type=" + type + ride + "&maptype=roadmap&platform=pc&src=" + SRC;
    }
    // Official single marker URI explicitly accepts WGS-84 GPS coordinates.
    public static String gpsMarker(double lon, double lat) {
        return "https://uri.amap.com/marker?position=" + enc(pair(lon,lat))
                + "&name=" + enc("GPS记录点") + "&coordinate=wgs84&callnative=0&src=" + SRC;
    }
}
