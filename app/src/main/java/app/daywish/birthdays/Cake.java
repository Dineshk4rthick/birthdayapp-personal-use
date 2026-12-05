package app.daywish.birthdays;
import android.view.View;
import android.content.Context;
import android.graphics.*;
final class Cake extends View {
    Paint p=new Paint(1);
    Cake(Context c){super(c);}
    Paint color(int rgb){p.setColor(rgb|0xff000000);return p;}
    void star(Canvas c,float x,float y,float r,int col){Path a=new Path();a.moveTo(x,y-r);a.quadTo(x+1,y-1,x+r*.7f,y);a.quadTo(x+1,y+1,x,y+r);a.quadTo(x-1,y+1,x-r*.7f,y);a.quadTo(x-1,y-1,x,y-r);c.drawPath(a,color(col));}
    protected void onDraw(Canvas c){
        c.save();c.scale(getWidth()/100f,getHeight()/112f);
        star(c,12,30,8,0xaf583e);star(c,89,18,6,0x9d5463);star(c,94,66,5,0xb17132);
        c.drawOval(8,88,95,104,color(0xeab39e));c.drawOval(5,83,93,99,color(0x773750));c.drawOval(5,80,93,96,color(0xfff4de));
        c.drawOval(16,75,84,91,color(0xcd5660));c.drawRect(16,53,84,83,p);
        c.drawOval(16,66,84,83,color(0xffb687));c.drawRect(16,62,84,74,p);c.drawOval(16,61,84,78,color(0xe67472));c.drawRect(16,49,84,69,p);
        c.drawOval(15,44,85,65,color(0xfff2d8));for(int i=0;i<5;i++){float x=16+i*15;c.drawRoundRect(x,51,x+8,66+(i%2)*6,5,5,p);}
        c.drawOval(15,41,85,60,color(0xfffaeb));
        for(int i=0;i<3;i++){
            int x=34+i*16,y=i==1?20:28;c.drawRoundRect(x-2,y,x+3,50+i%2*3,2,2,color(i==1?0xc95654:0x783954));
            Path a=new Path();a.moveTo(x+1,y-14);a.cubicTo(x+2,y-9,x+9,y-3,x,y-2);a.cubicTo(x-6,y-3,x,y-10,x+1,y-14);c.drawPath(a,color(0xe79326));
        }c.restore();
    }
}