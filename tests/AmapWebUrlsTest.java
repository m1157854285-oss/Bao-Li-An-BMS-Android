package io.bmsride.monitor;
import java.util.Locale;
public class AmapWebUrlsTest {
    private static int count;
    private static void check(boolean ok) { if (!ok) throw new AssertionError("Test " + (count+1)); count++; }
    private static void rejects(Runnable r) { try { r.run(); } catch (IllegalArgumentException e) { count++; return; } throw new AssertionError("Expected rejection"); }
    public static void main(String[] args) {
        Locale.setDefault(Locale.FRANCE);
        String map = AmapWebUrls.map(116.481028, 39.989643, 14);
        check(map.contains("lng=116.481028&lat=39.989643&zoom=14"));
        check(map.contains("platform=pc") && !map.contains("key="));
        String e = AmapWebUrls.route(116.481028,39.989643,116.407428,39.904178,AmapWebUrls.Mode.E_BIKE);
        check(e.contains("type=ride&ride_type=elebike"));
        check(e.contains("from=116.481028%2C39.989643%2C%E8%B5%B7%E7%82%B9"));
        check(e.contains("to=116.407428%2C39.904178%2C%E7%BB%88%E7%82%B9"));
        check(!e.contains("key="));
        check(AmapWebUrls.route(1,2,3,4,AmapWebUrls.Mode.BICYCLE).contains("ride_type=bike"));
        check(AmapWebUrls.route(1,2,3,4,AmapWebUrls.Mode.WALK).contains("type=walk&"));
        check(AmapWebUrls.route(1,2,3,4,AmapWebUrls.Mode.CAR).contains("type=car&"));
        check(AmapWebUrls.gpsMarker(116,39).contains("coordinate=wgs84&callnative=0"));
        rejects(() -> AmapWebUrls.map(Double.NaN,39,14));
        rejects(() -> AmapWebUrls.map(181,39,14));
        rejects(() -> AmapWebUrls.map(116,39,19));
        rejects(() -> AmapWebUrls.route(1,2,1,2,AmapWebUrls.Mode.E_BIKE));
        rejects(() -> AmapWebUrls.route(1,2,3,4,null));
        System.out.println(count + " URL builder checks passed");
    }
}
