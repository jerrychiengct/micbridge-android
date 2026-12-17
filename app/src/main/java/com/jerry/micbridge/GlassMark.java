package com.jerry.micbridge;

import android.graphics.*;
import android.graphics.drawable.Drawable;

/**
 * The MicBridge IO mark in code: I, a clip-on mic capsule with one port and the on-air light;
 * O, a speaker ring with its driver. Numbers are in the 108-unit launcher-icon canvas and match
 * branding/glass/glass_io.py, so the header, the live route and the launcher icon are one drawing.
 */
public final class GlassMark extends Drawable {
    static final float I_X=30,I_Y=38,I_W=11,I_H=32,PORT_X=35.5f,PORT_Y=45,PORT_R=2.3f,LED_X=35.5f,LED_Y=63,LED_R=1.35f;
    static final float O_X=62.5f,O_Y=54,O_R=16,O_RI=11.4f,DRIVER=3.6f;
    /** Bounds of the drawing in units (mark only). */
    static final float LEFT=I_X,TOP=I_Y,RIGHT=O_X+O_R,BOTTOM=I_Y+I_H;

    static Path capsule(float s,float dx,float dy){
        Path p=new Path();p.addRoundRect(new RectF(dx+I_X*s,dy+I_Y*s,dx+(I_X+I_W)*s,dy+(I_Y+I_H)*s),I_W/2*s,I_W/2*s,Path.Direction.CW);return p;
    }
    static Path port(float s,float dx,float dy){Path p=new Path();p.addCircle(dx+PORT_X*s,dy+PORT_Y*s,PORT_R*s,Path.Direction.CW);return p;}
    static Path ring(float s,float dx,float dy){
        Path p=new Path();p.addCircle(dx+O_X*s,dy+O_Y*s,O_R*s,Path.Direction.CW);p.addCircle(dx+O_X*s,dy+O_Y*s,O_RI*s,Path.Direction.CW);p.setFillType(Path.FillType.EVEN_ODD);return p;
    }
    static Shader metal(ThemePalette p,float top,float bottom){
        return new LinearGradient(0,top,0,bottom,new int[]{p.markTop,p.markMid,p.markBottom},new float[]{0,0.55f,1},Shader.TileMode.CLAMP);
    }

    private final ThemePalette palette;private final Paint fill=new Paint(Paint.ANTI_ALIAS_FLAG),led=new Paint(Paint.ANTI_ALIAS_FLAG);
    private Path body;private float scale,dx,dy;
    public GlassMark(ThemePalette palette){this.palette=palette;led.setColor(palette.warning);}
    @Override protected void onBoundsChange(Rect b){
        scale=Math.min(b.width()/(RIGHT-LEFT),b.height()/(BOTTOM-TOP));
        dx=b.exactCenterX()-(LEFT+RIGHT)/2*scale;dy=b.exactCenterY()-(TOP+BOTTOM)/2*scale;
        body=capsule(scale,dx,dy);body.addPath(port(scale,dx,dy));body.addPath(ring(scale,dx,dy));
        Path driver=new Path();driver.addCircle(dx+O_X*scale,dy+O_Y*scale,DRIVER*scale,Path.Direction.CW);body.addPath(driver);body.setFillType(Path.FillType.EVEN_ODD);
        fill.setShader(metal(palette,dy+TOP*scale,dy+BOTTOM*scale));
    }
    @Override public void draw(Canvas c){if(body==null)return;c.drawPath(body,fill);c.drawCircle(dx+LED_X*scale,dy+LED_Y*scale,LED_R*scale,led);}
    @Override public void setAlpha(int alpha){fill.setAlpha(alpha);led.setAlpha(alpha);invalidateSelf();}
    @Override public void setColorFilter(ColorFilter filter){fill.setColorFilter(filter);invalidateSelf();}
    @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
}
