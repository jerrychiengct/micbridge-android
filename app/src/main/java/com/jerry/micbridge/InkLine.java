package com.jerry.micbridge;

import android.graphics.*;
import android.graphics.drawable.Drawable;
import java.util.Random;

/** A single hand-pulled brush rule along the bottom of its bounds: section breaks and "inked" selection. */
final class InkLine extends Drawable {
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float width,inset;private final long seed;private final boolean centered;
    private Path path;
    InkLine(int color,float width,float inset,long seed,boolean centered){paint.setColor(color);this.width=width;this.inset=inset;this.seed=seed;this.centered=centered;}
    @Override protected void onBoundsChange(Rect b){
        Random r=new Random(seed);float y=centered?b.exactCenterY():b.bottom-width;
        float start=b.left+inset,end=b.right-inset*(0.6f+r.nextFloat()*0.8f);
        path=Ink.line(start,y+(r.nextFloat()-0.5f)*width*0.4f,end,y+(r.nextFloat()-0.5f)*width*0.6f,width,width*0.12f,0.18f,r);
    }
    @Override public void draw(Canvas canvas){if(path!=null)canvas.drawPath(path,paint);}
    @Override public void setAlpha(int alpha){paint.setAlpha(alpha);invalidateSelf();}
    @Override public void setColorFilter(ColorFilter filter){paint.setColorFilter(filter);invalidateSelf();}
    @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
}
