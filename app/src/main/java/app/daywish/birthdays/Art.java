package app.daywish.birthdays;

import android.content.Context;
import android.graphics.*;
import android.view.View;

final class Art extends View {
    final Paint p=new Paint(3);
    final Path path=new Path();
    final int icon,tint;
    static final int BALLOONS=10,FLOWER=3,BELL=4,BACK=5,NEXT=6,REPEAT=7,DATE=8,PLUS=9;
    final Shader[] shades;
    Art(Context c,int icon,int tint){
        super(c);this.icon=icon;this.tint=tint;
        shades=icon==BALLOONS?new Shader[]{
            shade(0xfff8ebff,0xffcbb3ff,0xff9873e6,0xff7554c9,0xffc8a5ff),
            shade(0xfffaffbd,0xffdeff68,0xffbcdf37,0xff90ad20,0xffe0ff68),
            shade(0xffffe3f5,0xffffa9d0,0xfffb76af,0xffd24e91,0xffffa0c9)}:null;
    }
    Shader shade(int... colors){return new RadialGradient(-11,-16,53,colors,new float[]{0,.31f,.64f,.88f,1},Shader.TileMode.CLAMP);}
    void stroke(int col,float w){p.setShader(null);p.setColor(col);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(w);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);}
    void fill(int col){p.setShader(null);p.setColor(col);p.setStyle(Paint.Style.FILL);}
    void m(float x,float y){path.reset();path.moveTo(x,y);}
    void l(float x,float y){path.lineTo(x,y);}
    void q(float a,float b,float x,float y){path.quadTo(a,b,x,y);}
    void draw(Canvas c,boolean close){if(close)path.close();c.drawPath(path,p);}
    void star(Canvas c,float x,float y,float r,int col){
        fill(col);m(x,y-r);q(x+1,y-1,x+r*.78f,y);q(x+1,y+1,x,y+r);q(x-1,y+1,x-r*.78f,y);q(x-1,y-1,x,y-r);draw(c,true);
    }
    void balloon(Canvas c,int i,float x,float y,float scale,float rot){
        c.save();c.translate(x,y);c.rotate(rot);c.scale(scale,scale);
        fill(i==0?0xffc69dff:i==1?0xffdaff66:0xffff92bc);m(0,28);l(4,36);q(0,34,-4,36);draw(c,true);
        p.setShader(shades[i]);m(0,31);path.cubicTo(-10,30,-26,11,-26,-5);path.cubicTo(-26,-41,26,-41,26,-5);path.cubicTo(26,13,11,29,0,31);draw(c,true);
        stroke(0xaaffffff,3.5f);m(-18,-12);q(-16,-20,-10,-23);draw(c,false);
        fill(0xbaffffff);c.drawCircle(-19,-6,1.5f,p);c.restore();
    }
    void party(Canvas c){
        c.scale(getWidth()/150f,getHeight()/165f);
        stroke(0xaafff7ff,1.2f);m(75,70);path.cubicTo(57,116,105,129,76,169);draw(c,false);
        m(101,98);path.cubicTo(93,119,62,135,84,168);draw(c,false);
        m(56,106);path.cubicTo(62,126,93,142,80,170);draw(c,false);
        star(c,16,34,8,0xffe2ff8b);star(c,118,17,5,-1);star(c,124,122,9,0xffefd9ff);star(c,18,127,4,-1);
        stroke(0xffffbbdc,3);c.drawLine(32,12,35,16,p);c.drawLine(141,94,146,91,p);
        stroke(0xffdcfd8c,3);c.drawLine(35,145,40,143,p);
        balloon(c,0,71,43,1.08f,-7);balloon(c,1,115,69,1.02f,25);balloon(c,2,42,80,1.12f,-25);
    }
    protected void onDraw(Canvas c){
        c.save();
        if(icon==BALLOONS){party(c);c.restore();return;}
        c.translate(getPaddingLeft(),getPaddingTop());c.scale((getWidth()-getPaddingLeft()-getPaddingRight())/24f,(getHeight()-getPaddingTop()-getPaddingBottom())/24f);
        stroke(tint,1.8f);
        switch(icon){
            case 0:c.drawArc(7,9,17,19,180,180,false,p);c.drawLine(2,15,22,15,p);c.drawLine(7,19,17,19,p);c.drawLine(12,3,12,6,p);c.drawLine(4,7,6,9,p);c.drawLine(20,7,18,9,p);break;
            case 1:c.drawCircle(12,12,4,p);for(int i=0;i<8;i++){c.drawLine(12,2,12,4.5f,p);c.rotate(45,12,12);}break;
            case 2:m(10,3);path.cubicTo(-3,9,8,28,20,16);path.cubicTo(11,17,8,10,10,3);draw(c,true);star(c,18,6,3,tint);break;
            case FLOWER:fill(tint);for(int i=0;i<8;i++){c.drawRoundRect(9.5f,0,14.5f,13,3,3,p);c.rotate(45,12,12);}break;
            case BELL:m(4,17);q(6,14,6,10);path.cubicTo(6,2,18,2,18,10);q(18,14,20,17);draw(c,true);c.drawLine(12,2,12,4,p);m(10,20);q(12,22,14,20);draw(c,false);break;
            case BACK:m(11,5);l(4,12);l(11,19);draw(c,false);c.drawLine(5,12,21,12,p);break;
            case NEXT:m(9,6);l(15,12);l(9,18);draw(c,false);break;
            case REPEAT:c.drawArc(4,4,20,20,-10,295,false,p);m(12,1);l(16,5);l(12,8);draw(c,false);break;
            case DATE:c.drawRoundRect(3,5,21,21,4,4,p);c.drawLine(7,2,7,8,p);c.drawLine(17,2,17,8,p);c.drawLine(4,11,20,11,p);break;
        }
        c.restore();
    }
}