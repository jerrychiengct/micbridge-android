package com.jerry.micbridge;

import android.graphics.*;
import android.graphics.drawable.Drawable;

/**
 * Black-glass surfaces: a rounded pane whose fill brightens toward the top and whose 1 px rim
 * catches light on the upper edge, the way smoked glass does. Solid panes (primary actions)
 * get the same rim light over their colour. Radius below zero means a full pill.
 */
final class Glass extends Drawable {
    private final Paint fill=new Paint(Paint.ANTI_ALIAS_FLAG),rim=new Paint(Paint.ANTI_ALIAS_FLAG),shine=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final ThemePalette p;private final float radius,stroke;private final int solid;private final boolean hasSolid;
    private final RectF box=new RectF();
    /** Clear glass pane. */
    Glass(ThemePalette palette,float radius,float stroke){this(palette,radius,stroke,0,false);}
    /** Coloured pane with glass rim light. */
    Glass(ThemePalette palette,float radius,float stroke,int color){this(palette,radius,stroke,color,true);}
    private Glass(ThemePalette palette,float radius,float stroke,int color,boolean hasSolid){
        p=palette;this.radius=radius;this.stroke=stroke;solid=color;this.hasSolid=hasSolid;
        rim.setStyle(Paint.Style.STROKE);rim.setStrokeWidth(stroke);
    }
    @Override protected void onBoundsChange(Rect b){
        box.set(b.left+stroke/2,b.top+stroke/2,b.right-stroke/2,b.bottom-stroke/2);
        if(hasSolid){fill.setShader(null);fill.setColor(solid);shine.setShader(new LinearGradient(0,b.top,0,b.top+b.height()*0.6f,0x22FFFFFF,0x00FFFFFF,Shader.TileMode.CLAMP));}
        else fill.setShader(new LinearGradient(0,b.top,0,b.bottom,p.glassTop,p.glassBottom,Shader.TileMode.CLAMP));
        rim.setShader(new LinearGradient(0,b.top,0,b.bottom,new int[]{p.rimTop,p.rimMid,p.rimBottom},new float[]{0,0.4f,1},Shader.TileMode.CLAMP));
    }
    @Override public void draw(Canvas c){
        float r=radius<0?box.height()/2:radius;
        c.drawRoundRect(box,r,r,fill);if(hasSolid)c.drawRoundRect(box,r,r,shine);c.drawRoundRect(box,r,r,rim);
    }
    @Override public void setAlpha(int alpha){fill.setAlpha(alpha);rim.setAlpha(alpha);invalidateSelf();}
    @Override public void setColorFilter(ColorFilter filter){fill.setColorFilter(filter);invalidateSelf();}
    @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    @Override public void getOutline(Outline outline){Rect b=getBounds();outline.setRoundRect(b,radius<0?b.height()/2f:radius);}
}
