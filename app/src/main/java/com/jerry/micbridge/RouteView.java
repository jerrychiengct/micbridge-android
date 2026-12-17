package com.jerry.micbridge;

import android.content.Context;
import android.graphics.*;
import android.view.View;
import static com.jerry.micbridge.GlassMark.*;

/**
 * The live audio route drawn as the MicBridge mark: I (your microphone) to O (your speaker).
 * The capsule is a glass tube that fills with the measured input level. The speaker ring lights
 * only while your voice is live, with a thin halo that traces the held level; the on-air light
 * turns red when live. Only the measured peak is drawn: no invented waveform, nothing is stored.
 */
public final class RouteView extends View {
    public static final int IDLE=0,CHECKING=1,MUTED=2,LIVE=3,CALIBRATING=4;
    private final ThemePalette palette;
    private final Paint glass=new Paint(Paint.ANTI_ALIAS_FLAG),rim=new Paint(Paint.ANTI_ALIAS_FLAG),metal=new Paint(Paint.ANTI_ALIAS_FLAG),
        ring=new Paint(Paint.ANTI_ALIAS_FLAG),track=new Paint(Paint.ANTI_ALIAS_FLAG),halo=new Paint(Paint.ANTI_ALIAS_FLAG),led=new Paint(Paint.ANTI_ALIAS_FLAG),glow=new Paint(Paint.ANTI_ALIAS_FLAG);
    private int state=IDLE;
    private float level,held;private boolean clipping;private long clipUntil;
    /** The route spreads the mark a little so the level halo clears the capsule. */
    private static final float SPREAD=8;
    private Path tube,speaker;private RectF tubeBox,haloBox;private float s,dx,dy,ox;

    public RouteView(Context context,ThemePalette palette){
        super(context);this.palette=palette;
        glass.setColor(palette.glassTop);rim.setStyle(Paint.Style.STROKE);
        track.setStyle(Paint.Style.STROKE);track.setColor(palette.border);track.setStrokeCap(Paint.Cap.ROUND);
        halo.setStyle(Paint.Style.STROKE);halo.setStrokeCap(Paint.Cap.ROUND);
        setLayerType(LAYER_TYPE_SOFTWARE,null);// blur glow on the on-air light
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);describe();
    }
    public void setState(int value){if(state==value)return;state=value;if(value==IDLE){level=0;held=0;clipping=false;}describe();invalidate();}
    public void push(float peak){
        float db=peak>0?(float)(20*Math.log10(peak)):-60;float normal=Math.max(0,Math.min(1,(db+54)/50));
        level=normal>level?normal:level*0.82f+normal*0.18f;held=Math.max(level,held*0.96f);
        if(peak>0.98f){clipping=true;clipUntil=System.currentTimeMillis()+900;}else if(System.currentTimeMillis()>clipUntil)clipping=false;
        invalidate();
    }
    public void clear(){level=0;held=0;clipping=false;invalidate();}
    private void describe(){
        String[] words={"Route idle: no session","Checking microphone and speaker","Muted: microphone listening, speaker silent","Live: voice going to the speaker","Calibrating: muted, measuring background noise"};
        setContentDescription(words[state]);
    }

    @Override protected void onMeasure(int w,int h){int width=MeasureSpec.getSize(w);setMeasuredDimension(width,Math.round(width*0.56f));}

    @Override protected void onSizeChanged(int w,int h,int ow,int oh){
        super.onSizeChanged(w,h,ow,oh);if(w==0||h==0)return;
        float haloR=O_R+6.5f,left=LEFT,right=O_X+SPREAD+haloR,top=O_Y-haloR,bottom=O_Y+haloR;
        s=Math.min(w*0.86f/(right-left),h*0.94f/(bottom-top));
        dx=w/2f-(left+right)/2*s;dy=h/2f-(top+bottom)/2*s;
        tube=capsule(s,dx,dy);tube.addPath(port(s,dx,dy));tube.setFillType(Path.FillType.EVEN_ODD);
        tubeBox=new RectF(dx+I_X*s,dy+I_Y*s,dx+(I_X+I_W)*s,dy+(I_Y+I_H)*s);
        ox=dx+SPREAD*s;speaker=ring(s,ox,dy);
        haloBox=new RectF(ox+(O_X-haloR)*s,dy+(O_Y-haloR)*s,ox+(O_X+haloR)*s,dy+(O_Y+haloR)*s);
        Shader shine=metal(palette,dy+TOP*s,dy+BOTTOM*s);metal.setShader(shine);ring.setShader(metal(palette,dy+TOP*s,dy+BOTTOM*s));
        rim.setStrokeWidth(Math.max(1,s*0.7f));
        rim.setShader(new LinearGradient(0,tubeBox.top,0,tubeBox.bottom,new int[]{palette.markTop,palette.markMid,palette.markBottom},null,Shader.TileMode.CLAMP));
        track.setStrokeWidth(Math.max(1,s*0.5f));halo.setStrokeWidth(Math.max(2,s*1.3f));
        glow.setMaskFilter(new BlurMaskFilter(s*2.2f,BlurMaskFilter.Blur.NORMAL));
    }

    @Override protected void onDraw(Canvas c){
        super.onDraw(c);if(tube==null)return;
        boolean listening=state==MUTED||state==LIVE||state==CALIBRATING,live=state==LIVE;
        float r=tubeBox.width()/2;
        // I: a glass tube that fills from the bottom with the measured level
        c.drawRoundRect(tubeBox,r,r,glass);
        float fill=listening?Math.max(0.06f,level):0;
        if(fill>0){
            int saved=c.save();c.clipPath(tube);float top=tubeBox.bottom-tubeBox.height()*fill;
            c.drawRect(tubeBox.left,top,tubeBox.right,tubeBox.bottom,metal);c.restoreToCount(saved);
        }
        c.drawPath(tube,rim);
        float lx=dx+LED_X*s,ly=dy+LED_Y*s,lr=LED_R*s;
        if(live){glow.setColor(palette.warning);glow.setAlpha(150);c.drawCircle(lx,ly,lr*2.2f,glow);}
        led.setColor(live?palette.warning:listening?palette.ink:palette.border);c.drawCircle(lx,ly,lr,led);
        // O: the speaker. Solid metal while live, a quiet outline otherwise.
        ring.setAlpha(live?255:listening?110:70);c.drawPath(speaker,ring);
        metal.setAlpha(live?255:110);c.drawCircle(ox+O_X*s,dy+O_Y*s,DRIVER*s,metal);metal.setAlpha(255);
        // halo: the held level traced around the speaker, only while live; red on clipping
        c.drawArc(haloBox,-90,360,false,track);
        if(live&&held>0.02f){
            halo.setShader(null);halo.setColor(clipping?palette.warning:palette.ink);
            c.drawArc(haloBox,-90,360*Math.min(1,held),false,halo);
        }
        if(state==MUTED||state==CALIBRATING||state==CHECKING){
            // muted: one fine diagonal through the speaker, nothing louder
            float cx=ox+O_X*s,cy=dy+O_Y*s,k=(O_R+3)*s*0.7071f;halo.setShader(null);halo.setColor(palette.secondary);
            c.drawLine(cx-k,cy+k,cx+k,cy-k,halo);
        }
    }
}
