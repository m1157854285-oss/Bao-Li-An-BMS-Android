package io.bmsride.monitor;
import android.graphics.*;
import android.view.View;
/** Native line icons; selection color follows the app theme. */
final class NavGlyph extends View {
 final MainActivity a; final int kind; boolean active; final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
 NavGlyph(MainActivity a,int kind){super(a);this.a=a;this.kind=kind;setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);}
 @Override protected void onDraw(Canvas c){super.onDraw(c);c.save();c.scale(getWidth()/24f,getHeight()/24f);p.setColor(active?a.TEAL:a.MUT);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
 switch(kind){case 0:c.drawRoundRect(3,6,20,18,2,2,p);c.drawLine(22,10,22,14,p);c.drawLine(7,10,7,14,p);c.drawLine(10,10,10,14,p);c.drawLine(13,10,13,14,p);break;
 case 1:c.drawArc(3,4,21,22,170,200,false,p);c.drawLine(12,13,16,8,p);c.drawCircle(12,13,1,p);c.drawLine(6,19,18,19,p);break;
 case 2:c.drawCircle(12,12,9,p);c.drawLine(12,6,12,12,p);c.drawLine(12,12,16,15,p);break;
 case 3:c.drawLine(4,4,4,20,p);c.drawLine(4,20,21,20,p);c.drawLine(7,15,11,10,p);c.drawLine(11,10,15,13,p);c.drawLine(15,13,20,6,p);break;
 default:c.drawRoundRect(7,3,17,21,2,2,p);c.drawLine(10,17,14,17,p);c.drawLine(10,7,14,7,p);break;}
 c.restore();}
}
