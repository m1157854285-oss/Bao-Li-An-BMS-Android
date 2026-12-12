package io.bmsride.monitor;

import android.graphics.*;
import android.os.*;
import android.util.LruCache;
import android.view.*;
import android.widget.TextView;
import org.json.*;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

/** A read-only history map. Only visible tiles requested after explicit opt-in. */
final class HistoryMapView extends View {
 private final MainActivity a;
 private final TextView status;
 private final ArrayList<Point> points=new ArrayList<>();
 private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
 private final LruCache<String,Bitmap> images=new LruCache<>(48);
 private final Set<String> pending=new HashSet<>(),failed=new HashSet<>();
 private final ExecutorService worker=Executors.newFixedThreadPool(2);
 private final File dir;
 private final ScaleGestureDetector pinch;
 private final double tile;
 private boolean online,closed,dragging,fitted,ready;
 private double cx=.5,cy=.5, minX=1,maxX=0,minY=1,maxY=0, scaleAccum=1;
 private int zoom=15;
 private float lastX,lastY;
 private String lastStatus="";
 private static final long WEEK=7L*24*60*60*1000, CACHE_LIMIT=48L*1024*1024;
 private static final class Point {final double x,y;final boolean cut;Point(double x,double y,boolean cut){this.x=x;this.y=y;this.cut=cut;}}
 HistoryMapView(MainActivity a,JSONArray path,TextView status){super(a);this.a=a;this.status=status;tile=a.dp(256);dir=new File(a.getCacheDir(),"history_map_tiles");boolean cut=true;
  if(path!=null)for(int i=0;i<path.length();i++){JSONArray q=path.optJSONArray(i);if(q==null||!MapProjection.valid(q.optDouble(0),q.optDouble(1))){cut=true;continue;}double x=MapProjection.x(q.optDouble(1)),y=MapProjection.y(q.optDouble(0));if(!points.isEmpty())x=MapProjection.near(x,points.get(points.size()-1).x);points.add(new Point(x,y,cut||q.optBoolean(4)));cut=false;minX=Math.min(minX,x);maxX=Math.max(maxX,x);minY=Math.min(minY,y);maxY=Math.max(maxY,y);}
  setContentDescription("历史 GPS 轨迹地图，支持拖动、双指缩放");
  pinch=new ScaleGestureDetector(a,new ScaleGestureDetector.SimpleOnScaleGestureListener(){public boolean onScaleBegin(ScaleGestureDetector d){scaleAccum=1;return true;}public boolean onScale(ScaleGestureDetector d){scaleAccum*=d.getScaleFactor();if(scaleAccum>=1.45){zoomBy(1,d.getFocusX(),d.getFocusY());scaleAccum=1;}else if(scaleAccum<=.69){zoomBy(-1,d.getFocusX(),d.getFocusY());scaleAccum=1;}return true;}});
 }
 boolean hasPoints(){return !points.isEmpty();}
 void load(){if(closed||!hasPoints())return;online=true;failed.clear();invalidate();}
 void offline(){online=false;invalidate();}
 void fit(){if(!hasPoints()||getWidth()==0||getHeight()==0)return;cx=(minX+maxX)/2;cy=(minY+maxY)/2;zoom=MapProjection.fit(maxX-minX,maxY-minY,Math.max(1,getWidth()-a.dp(56)),Math.max(1,getHeight()-a.dp(56)),tile);fitted=true;invalidate();}
 void zoomBy(int delta){zoomBy(delta,getWidth()/2f,getHeight()/2f);}
 private void zoomBy(int delta,float x,float y){int z=Math.max(0,Math.min(MapProjection.MAX_ZOOM,zoom+delta));if(z==zoom||!hasPoints())return;double old=world(),dx=x-getWidth()/2.0,dy=y-getHeight()/2.0;zoom=z;cx+=dx/old-dx/world();cy=MapProjection.clampY(cy+dy/old-dy/world());invalidate();}
 private double world(){return MapProjection.world(zoom,tile);}
 @Override protected void onSizeChanged(int w,int h,int oldw,int oldh){super.onSizeChanged(w,h,oldw,oldh);if(!fitted)fit();}
 private float screenX(double x){return (float)(getWidth()/2.0+(x-cx)*world());}
 private float screenY(double y){return (float)(getHeight()/2.0+(y-cy)*world());}
 private void report(String s){if(!lastStatus.equals(s)){lastStatus=s;status.post(()->{if(!closed&&s.equals(lastStatus))status.setText(s);});}}
 @Override protected void onDraw(Canvas c){super.onDraw(c);c.drawColor(a.BG);if(!hasPoints()){report("这条历史记录没有保存有效 GPS 坐标，无法生成地图轨迹。");return;}if(!fitted)fit();
  p.setStyle(Paint.Style.FILL);p.setColor(a.BORDER);p.setStrokeWidth(1);for(int x=0;x<getWidth();x+=a.dp(32))c.drawLine(x,0,x,getHeight(),p);for(int y=0;y<getHeight();y+=a.dp(32))c.drawLine(0,y,getWidth(),y,p);
  int shown=0,total=0,errors=0;
  if(online){int n=1<<zoom;double left=cx*n-getWidth()/(2*tile),top=cy*n-getHeight()/(2*tile);int x0=(int)Math.floor(left),x1=(int)Math.floor(left+getWidth()/tile),y0=Math.max(0,(int)Math.floor(top)),y1=Math.min(n-1,(int)Math.floor(top+getHeight()/tile));
   for(int y=y0;y<=y1;y++)for(int x=x0;x<=x1;x++){int tx=MapProjection.wrapTile(x,zoom);String key=zoom+"_"+tx+"_"+y;total++;Bitmap b=images.get(key);if(b!=null){float l=(float)((x-left)*tile),t=(float)((y-top)*tile);c.drawBitmap(b,null,new RectF(l,t,l+(float)tile,t+(float)tile),p);shown++;}else if(failed.contains(key)){errors++;}else if(!dragging&&ready&&!closed&&pending.size()<2)request(key,zoom,tx,y);}
  }
  // Keep the original GPS geometry. Do not bridge explicitly separated segments.
  Path route=new Path();double shift=Math.rint(cx-(minX+maxX)/2);boolean first=true;for(Point q:points){float x=screenX(q.x+shift),y=screenY(q.y);if(first||q.cut)route.moveTo(x,y);else route.lineTo(x,y);first=false;}
  p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);p.setColor(Color.WHITE);p.setStrokeWidth(a.dp(6));c.drawPath(route,p);p.setColor(0xff0284c7);p.setStrokeWidth(a.dp(3));c.drawPath(route,p);p.setStyle(Paint.Style.FILL);
  marker(c,points.get(0),shift,0xff16a34a,"起");if(points.size()>1)marker(c,points.get(points.size()-1),shift,0xffdc2626,"终");
  if(online){String attribution="© OpenStreetMap contributors";p.setTextSize(a.dp(10));float w=p.measureText(attribution)+a.dp(10),h=a.dp(18);p.setColor(0xeefafafa);c.drawRect(getWidth()-w,getHeight()-h,getWidth(),getHeight(),p);p.setColor(0xff263238);c.drawText(attribution,getWidth()-w+a.dp(5),getHeight()-a.dp(5),p);}
  String info=points.size()+" 个有效 GPS 点 · 蓝色轨迹 / 绿起点 / 红终点";
  report(!online?"离线轨迹 · "+info:shown==total&&shown>0?"在线道路地图 · "+info:errors>0&&pending.isEmpty()?"部分或全部底图加载失败，可重试；轨迹仍可查看。 · "+info:"正在加载道路底图… · "+info);
 }
 private void marker(Canvas c,Point q,double shift,int color,String name){float x=screenX(q.x+shift),y=screenY(q.y);p.setColor(Color.WHITE);c.drawCircle(x,y,a.dp(11),p);p.setColor(color);c.drawCircle(x,y,a.dp(9),p);p.setColor(Color.WHITE);p.setTextSize(a.dp(10));p.setTextAlign(Paint.Align.CENTER);c.drawText(name,x,y+a.dp(4),p);p.setTextAlign(Paint.Align.LEFT);}
 @Override protected void onAttachedToWindow(){super.onAttachedToWindow();ready=true;invalidate();}
 @Override protected void onDetachedFromWindow(){closed=true;ready=false;worker.shutdownNow();super.onDetachedFromWindow();}
 @Override public boolean onTouchEvent(MotionEvent e){if(!hasPoints())return false;int action=e.getActionMasked();if(action==MotionEvent.ACTION_DOWN){getParent().requestDisallowInterceptTouchEvent(true);dragging=true;lastX=e.getX();lastY=e.getY();}pinch.onTouchEvent(e);if(action==MotionEvent.ACTION_MOVE){if(e.getPointerCount()==1&&!pinch.isInProgress()){cx-=(e.getX()-lastX)/world();cy=MapProjection.clampY(cy-(e.getY()-lastY)/world());invalidate();}lastX=e.getX();lastY=e.getY();}else if(action==MotionEvent.ACTION_POINTER_UP){int remaining=e.getActionIndex()==0?1:0;lastX=e.getX(remaining);lastY=e.getY(remaining);}else if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_CANCEL){dragging=false;getParent().requestDisallowInterceptTouchEvent(false);invalidate();if(action==MotionEvent.ACTION_UP)performClick();}return true;}
 @Override public boolean performClick(){super.performClick();return true;}
 private void request(String key,int z,int x,int y){pending.add(key);worker.execute(()->{Bitmap b=null;try{b=tileBitmap(key,z,x,y);}catch(Exception ignored){}final Bitmap result=b;new Handler(Looper.getMainLooper()).post(()->{pending.remove(key);if(closed)return;if(result!=null)images.put(key,result);else failed.add(key);invalidate();});});}
 private Bitmap tileBitmap(String key,int z,int x,int y)throws IOException {if(!dir.isDirectory()&&!dir.mkdirs()&&!dir.isDirectory())throw new IOException("cache unavailable");File f=new File(dir,key+".png");long now=System.currentTimeMillis();if(f.isFile()&&f.lastModified()>now){Bitmap b=BitmapFactory.decodeFile(f.getPath());if(b!=null)return b;f.delete();}
  HttpURLConnection conn=(HttpURLConnection)new URL("https://tile.openstreetmap.org/"+z+"/"+x+"/"+y+".png").openConnection();conn.setConnectTimeout(6000);conn.setReadTimeout(6000);conn.setInstanceFollowRedirects(false);conn.setRequestProperty("User-Agent","BaoLiAn/6.6.6 (io.bmsride.monitor; https://github.com/m1157854285-oss/Bao-Li-An-BMS-Android)");conn.setRequestProperty("Accept","image/png");File tmp=File.createTempFile("tile-",".tmp",dir);
  try{if(conn.getResponseCode()!=200)throw new IOException("map HTTP "+conn.getResponseCode());try(InputStream in=conn.getInputStream();OutputStream out=new FileOutputStream(tmp)){byte[] buf=new byte[8192];int count,total=0;while((count=in.read(buf))!=-1){total+=count;if(total>1024*1024)throw new IOException("tile too large");out.write(buf,0,count);}}Bitmap b=BitmapFactory.decodeFile(tmp.getPath());if(b==null||b.getWidth()!=256||b.getHeight()!=256)throw new IOException("invalid tile");long expires=conn.getExpiration();String cc=conn.getHeaderField("Cache-Control");boolean store=true;if(cc!=null){String lower=cc.toLowerCase(Locale.ROOT);store=!lower.contains("no-store")&&!lower.contains("no-cache");java.util.regex.Matcher m=java.util.regex.Pattern.compile("max-age=(\\d+)").matcher(lower);if(m.find()){long age=Math.min(31536000,Long.parseLong(m.group(1)));long servedAge=Math.max(0,conn.getHeaderFieldInt("Age",0));expires=now+1000*Math.max(0,age-servedAge);}}if(expires<=0)expires=now+WEEK;if(store&&expires>now&&tmp.renameTo(f)){f.setLastModified(expires);trim();}return b;}finally{conn.disconnect();tmp.delete();}
 }
 private synchronized void trim(){File[] files=dir.listFiles((d,n)->n.endsWith(".png"));if(files==null)return;long size=0;for(File f:files)size+=f.length();if(size<=CACHE_LIMIT)return;Arrays.sort(files,Comparator.comparingLong(File::lastModified));for(File f:files){if(size<=CACHE_LIMIT)break;long n=f.length();if(f.delete())size-=n;}}
}
