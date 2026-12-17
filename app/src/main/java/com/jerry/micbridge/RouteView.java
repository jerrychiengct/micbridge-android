package com.jerry.micbridge;

import android.content.Context;
import android.graphics.*;
import android.view.View;
import java.util.Random;

/**
 * The live audio route drawn as the MicBridge mark: I (your microphone) to O (your speaker).
 * Ink shows state. The mic mesh fills with the real input level; sound rings print beside the
 * speaker only when the voice is live; a brush stroke crosses the route out while muted.
 * Only the measured peak history is drawn: no invented waveform, nothing is stored.
 */
public final class RouteView extends View {
    public static final int IDLE=0,CHECKING=1,MUTED=2,LIVE=3,CALIBRATING=4;
    private final Paint ink=new Paint(Paint.ANTI_ALIAS_FLAG),dry=new Paint(Paint.ANTI_ALIAS_FLAG),hot=new Paint(Paint.ANTI_ALIAS_FLAG);
    private int state=IDLE;
    private float level,held;private boolean clipping;private long clipUntil;
    private Path micBody,micPort,micClip,micBase,speakerOuter,speakerOuterHot,speakerInner,cone,cap,glint,loop,strike,speakerDots;
    private RectF[] mesh=new RectF[0];private RectF led;
    private float ocx,ocy,orad,unit;

    public RouteView(Context context,int inkColor,int liveColor){
        super(context);ink.setColor(inkColor);dry.setColor(inkColor);dry.setAlpha(58);hot.setColor(liveColor);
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

    @Override protected void onMeasure(int w,int h){int width=MeasureSpec.getSize(w);setMeasuredDimension(width,Math.round(width*0.62f));}

    @Override protected void onSizeChanged(int w,int h,int ow,int oh){
        super.onSizeChanged(w,h,ow,oh);if(w==0||h==0)return;
        Random r=new Random(1207);
        // proportions follow the brand drawing: I 136 wide, gap 74, O diameter 430, plus room for sound rings
        float glyph=Math.min(h*0.80f,w/((136+74+430+150)/430f));unit=glyph/430f;
        float left=w*0.035f,top=(h-glyph)/2f+unit*8;
        float iw=136*unit,ix=left,iy=top;
        micBody=Ink.roundRect(ix,iy,iw,glyph,44*unit,22*unit,1.0f*unit,r);
        micClip=Ink.line(ix+38*unit,iy-22*unit,ix+iw-38*unit,iy-22*unit,12*unit,0.3f*unit,0.45f,r);
        float pcx=ix+iw/2,pcy=iy+92*unit,pr=40*unit;
        micPort=Ink.ring(pcx,pcy,pr,10*unit,0.5f*unit,r);
        java.util.ArrayList<RectF> dots=new java.util.ArrayList<>();float sp=15*unit;
        for(int row=-3;row<=3;row++)for(int col=-3;col<=3;col++){float x=col*sp+(row%2!=0?sp/2:0),y=row*sp*0.87f;if(Math.hypot(x,y)<pr-14*unit){float rr=3.8f*unit*(0.88f+r.nextFloat()*0.24f);dots.add(new RectF(pcx+x-rr,pcy+y-rr,pcx+x+rr,pcy+y+rr));}}
        // fill order: bottom row first, so the mesh fills upward with level
        dots.sort((a,b)->Float.compare(b.centerY(),a.centerY()));mesh=dots.toArray(new RectF[0]);
        led=new RectF(pcx-20*unit,iy+186*unit,pcx+20*unit,iy+195*unit);
        micBase=Ink.line(ix+40*unit,iy+glyph-48*unit,ix+iw-40*unit,iy+glyph-48*unit,7*unit,0.25f*unit,0.45f,r);
        orad=glyph/2f;ocx=ix+iw+74*unit+orad;ocy=iy+glyph/2f;
        speakerOuter=Ink.ring(ocx,ocy,orad,24*unit,1.6f*unit,r);
        speakerOuterHot=Ink.ring(ocx,ocy,orad,24*unit,1.6f*unit,new Random(1207));
        speakerInner=Ink.ring(ocx,ocy,122*unit,11*unit,0.9f*unit,r);
        cone=Ink.stroke(Ink.arc(ocx,ocy,86*unit,200,120,0.6f*unit,60,r),6*unit,0.35f,r);
        cap=Ink.ring(ocx,ocy,38*unit,9*unit,0.3f*unit,r);
        glint=Ink.stroke(Ink.arc(ocx,ocy,20*unit,200,80,0.2f*unit,30,r),5*unit,0.4f,r);
        speakerDots=new Path();float mid=(orad+122*unit)/2;
        for(int ring=0;ring<2;ring++){int n=ring==0?30:34;float rr=mid+(ring==0?-15:15)*unit;for(int i=0;i<n;i++){double a=Math.PI*2*(i+(ring==1?0.5:0))/n;Ink.dot(speakerDots,ocx+rr*(float)Math.cos(a),ocy+rr*(float)Math.sin(a),4.2f*unit,r);}}
        double la=Math.toRadians(-45);float lx=ocx+(orad+26*unit)*(float)Math.cos(la),ly=ocy+(orad+26*unit)*(float)Math.sin(la);
        loop=Ink.stroke(Ink.arc(lx,ly,24*unit,150,300,0.5f*unit,60,r),10*unit,0.15f,r);
        float gx=ix+iw+37*unit;
        strike=Ink.line(gx-30*unit,ocy+138*unit,gx+30*unit,ocy-138*unit,20*unit,1.2f*unit,0.22f,r);
    }

    @Override protected void onDraw(Canvas c){
        super.onDraw(c);if(micBody==null)return;
        boolean listening=state==MUTED||state==LIVE||state==CALIBRATING;
        // I: the microphone
        c.drawPath(micBody,ink);c.drawPath(micClip,ink);c.drawPath(micPort,ink);c.drawPath(micBase,ink);
        int lit=listening?Math.round(level*mesh.length):0;
        for(int i=0;i<mesh.length;i++)c.drawOval(mesh[i],i<lit?ink:dry);
        c.drawRoundRect(led,led.height()/2,led.height()/2,state==LIVE?hot:listening?ink:dry);
        // O: the speaker
        c.drawPath(clipping&&state==LIVE?speakerOuterHot:speakerOuter,clipping&&state==LIVE?hot:ink);
        c.drawPath(speakerInner,ink);c.drawPath(cone,ink);c.drawPath(cap,ink);c.drawPath(glint,ink);c.drawPath(speakerDots,ink);c.drawPath(loop,ink);
        // sound leaving the speaker: printed only while live; dry outlines show where it would go
        for(int k=0;k<3;k++){
            float threshold=0.12f+k*0.22f;boolean on=state==LIVE&&held>threshold;
            float radius=orad+(44+k*40)*unit,width=on?(8+12*Math.min(1,(held-threshold)*3))*unit:3*unit;
            Path wave=Ink.stroke(Ink.arc(ocx,ocy,radius,-38+k*4,76-k*8,1.2f*unit,36,new Random(400+k)),width,0.4f,new Random(500+k));
            c.drawPath(wave,on?ink:dry);
        }
        if(state==MUTED||state==CALIBRATING||state==CHECKING)c.drawPath(strike,ink);
    }
}
