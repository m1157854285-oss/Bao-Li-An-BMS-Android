package io.bmsride.monitor;

import android.graphics.*;
import android.view.*;
import android.widget.TextView;
import org.json.*;
import java.util.*;

/** Offline GPS fallback. No network requests or external map dependencies. */
final class HistoryMapView extends View {
 private final int bg,border;
 private final TextView status;
 private final ArrayList<Point> points=new ArrayList<>();
 private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
 private final ScaleGestureDetector pinch;
 private final double tile;
 private boolean dragging,fitted;
 private double cx=.5,cy=.5, minX=1,maxX=0,minY=1,maxY=0, scaleAccum=1;
 private int zoom=15;
 private float lastX,lastY;
 private String lastStatus="";
 private static final class Point {final double x,y;final boolean cut;Point(double x,double y,boolean cut){this.x=x;this.y=y;this.cut=cut;}}
 HistoryMapView(MainActivity a,JSONArray path,TextView status){this(a,HistoryRouteJson.read(path),status,a.BG,a.BORDER);}
 HistoryMapView(android.content.Context context,HistoryRoute route,TextView status,int bg,int border){super(context);this.bg=bg;this.border=border;this.status=status;tile=dp(256);
  for(java.util.List<HistoryRoute.Point> seg:route.segments){boolean cut=true;for(HistoryRoute.Point q:seg){double x=MapProjection.x(q.lon),y=MapProjection.y(q.lat);if(!points.isEmpty())x=MapProjection.near(x,points.get(points.size()-1).x);points.add(new Point(x,y,cut));cut=false;minX=Math.min(minX,x);maxX=Math.max(maxX,x);minY=Math.min(minY,y);maxY=Math.max(maxY,y);}}
  setContentDescription("历史 GPS 轨迹地图，支持拖动、双指缩放");
  pinch=new ScaleGestureDetector(context,new ScaleGestureDetector.SimpleOnScaleGestureListener(){public boolean onScaleBegin(ScaleGestureDetector d){scaleAccum=1;return true;}public boolean onScale(ScaleGestureDetector d){scaleAccum*=d.getScaleFactor();if(scaleAccum>=1.45){zoomBy(1,d.getFocusX(),d.getFocusY());scaleAccum=1;}else if(scaleAccum<=.69){zoomBy(-1,d.getFocusX(),d.getFocusY());scaleAccum=1;}return true;}});
 }
 private int dp(int d){return Math.round(d*getResources().getDisplayMetrics().density);}
 boolean hasPoints(){return !points.isEmpty();}
 void fit(){if(!hasPoints()||getWidth()==0||getHeight()==0)return;cx=(minX+maxX)/2;cy=(minY+maxY)/2;zoom=MapProjection.fit(maxX-minX,maxY-minY,Math.max(1,getWidth()-dp(56)),Math.max(1,getHeight()-dp(56)),tile);fitted=true;invalidate();}
 void zoomBy(int delta){zoomBy(delta,getWidth()/2f,getHeight()/2f);}
 private void zoomBy(int delta,float x,float y){int z=Math.max(0,Math.min(MapProjection.MAX_ZOOM,zoom+delta));if(z==zoom||!hasPoints())return;double old=world(),dx=x-getWidth()/2.0,dy=y-getHeight()/2.0;zoom=z;cx+=dx/old-dx/world();cy=MapProjection.clampY(cy+dy/old-dy/world());invalidate();}
 private double world(){return MapProjection.world(zoom,tile);}
 @Override protected void onSizeChanged(int w,int h,int oldw,int oldh){super.onSizeChanged(w,h,oldw,oldh);if(!fitted)fit();}
 private float screenX(double x){return (float)(getWidth()/2.0+(x-cx)*world());}
 private float screenY(double y){return (float)(getHeight()/2.0+(y-cy)*world());}
 private void report(String s){if(!lastStatus.equals(s)){lastStatus=s;status.post(()->{if(s.equals(lastStatus))status.setText(s);});}}
 @Override protected void onDraw(Canvas c){super.onDraw(c);c.drawColor(bg);if(!hasPoints()){report("这条历史记录没有保存有效 GPS 坐标，无法生成地图轨迹。");return;}if(!fitted)fit();
  p.setStyle(Paint.Style.FILL);p.setColor(border);p.setStrokeWidth(1);for(int x=0;x<getWidth();x+=dp(32))c.drawLine(x,0,x,getHeight(),p);for(int y=0;y<getHeight();y+=dp(32))c.drawLine(0,y,getWidth(),y,p);
  // Keep the original GPS geometry. Do not bridge explicitly separated segments.
  Path route=new Path();double shift=Math.rint(cx-(minX+maxX)/2);boolean first=true;for(Point q:points){float x=screenX(q.x+shift),y=screenY(q.y);if(first||q.cut)route.moveTo(x,y);else route.lineTo(x,y);first=false;}
  p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);p.setColor(Color.WHITE);p.setStrokeWidth(dp(6));c.drawPath(route,p);p.setColor(0xff0284c7);p.setStrokeWidth(dp(3));c.drawPath(route,p);p.setStyle(Paint.Style.FILL);
  p.setColor(0xff0284c7);for(int i=0;i<points.size();i++){Point q=points.get(i);if(q.cut&&(i+1==points.size()||points.get(i+1).cut))c.drawCircle(screenX(q.x+shift),screenY(q.y),dp(3),p);}
  marker(c,points.get(0),shift,0xff16a34a,"起");if(points.size()>1)marker(c,points.get(points.size()-1),shift,0xffdc2626,"终");
  report("离线轨迹 · "+points.size()+" 个有效 GPS 点 · 蓝色轨迹 / 绿起点 / 红终点");
 }
 private void marker(Canvas c,Point q,double shift,int color,String name){float x=screenX(q.x+shift),y=screenY(q.y);p.setColor(Color.WHITE);c.drawCircle(x,y,dp(11),p);p.setColor(color);c.drawCircle(x,y,dp(9),p);p.setColor(Color.WHITE);p.setTextSize(dp(10));p.setTextAlign(Paint.Align.CENTER);c.drawText(name,x,y+dp(4),p);p.setTextAlign(Paint.Align.LEFT);}
 @Override public boolean onTouchEvent(MotionEvent e){if(!hasPoints())return false;int action=e.getActionMasked();if(action==MotionEvent.ACTION_DOWN){getParent().requestDisallowInterceptTouchEvent(true);dragging=true;lastX=e.getX();lastY=e.getY();}pinch.onTouchEvent(e);if(action==MotionEvent.ACTION_MOVE){if(e.getPointerCount()==1&&!pinch.isInProgress()){cx-=(e.getX()-lastX)/world();cy=MapProjection.clampY(cy-(e.getY()-lastY)/world());invalidate();}lastX=e.getX();lastY=e.getY();}else if(action==MotionEvent.ACTION_POINTER_UP){int remaining=e.getActionIndex()==0?1:0;lastX=e.getX(remaining);lastY=e.getY(remaining);}else if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_CANCEL){dragging=false;getParent().requestDisallowInterceptTouchEvent(false);invalidate();if(action==MotionEvent.ACTION_UP)performClick();}return true;}
 @Override public boolean performClick(){super.performClick();return true;}
}
