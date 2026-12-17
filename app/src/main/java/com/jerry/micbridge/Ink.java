package com.jerry.micbridge;

import android.graphics.Path;
import java.util.Random;

/**
 * Brush-pen geometry shared by the MicBridge mark, the live route and ink rules.
 * Strokes are filled outlines whose width swells and tapers like a pen, built from a fixed seed
 * so a shape keeps the same hand between frames instead of shimmering.
 */
final class Ink {
    private Ink(){}

    /** Low-frequency hand drift: a few sines with seeded phase. Periodic when closed. */
    static final class Wobble {
        private final float[] f,p,a;
        Wobble(Random r,int terms,float amp,boolean periodic){
            f=new float[terms];p=new float[terms];a=new float[terms];
            for(int i=0;i<terms;i++){f[i]=periodic?2+r.nextInt(3):0.5f+r.nextFloat();p[i]=(float)(r.nextFloat()*Math.PI*2);a[i]=amp/(i+1);}
        }
        float at(float t){float s=0;for(int i=0;i<f.length;i++)s+=a[i]*Math.sin(Math.PI*2*f[i]*t+p[i]);return s;}
    }

    /** Open stroke along points (x0,y0,x1,y1,...) with tapered ends. */
    static Path stroke(float[] pts,float width,float taper,Random r){
        int n=pts.length/2;Wobble press=new Wobble(r,2,0.06f,false);
        float[] left=new float[n*2],right=new float[n*2];
        for(int i=0;i<n;i++){
            float t=n==1?0:i/(float)(n-1);
            int a=Math.max(i-1,0),b=Math.min(i+1,n-1);
            float dx=pts[b*2]-pts[a*2],dy=pts[b*2+1]-pts[a*2+1],len=(float)Math.hypot(dx,dy);if(len==0)len=1;
            float nx=-dy/len,ny=dx/len;
            float e=taper>0?Math.min(t,1-t)/taper:1;float k=(float)Math.pow(Math.sin(Math.min(e,1)*Math.PI/2),0.8);
            float half=Math.max(width/2*k*(1+press.at(t)),0.3f);
            left[i*2]=pts[i*2]+nx*half;left[i*2+1]=pts[i*2+1]+ny*half;right[i*2]=pts[i*2]-nx*half;right[i*2+1]=pts[i*2+1]-ny*half;
        }
        Path path=new Path();path.moveTo(left[0],left[1]);
        for(int i=1;i<n;i++)path.lineTo(left[i*2],left[i*2+1]);
        for(int i=n-1;i>=0;i--)path.lineTo(right[i*2],right[i*2+1]);
        path.close();return path;
    }

    /** Seamless closed stroke (ring outline) with periodic pressure; filled with even-odd. */
    static Path closed(float[] pts,float width,Random r){
        int n=pts.length/2;Wobble press=new Wobble(r,2,0.07f,true);
        Path outer=new Path(),inner=new Path();
        for(int i=0;i<n;i++){
            int a=(i-1+n)%n,b=(i+1)%n;
            float dx=pts[b*2]-pts[a*2],dy=pts[b*2+1]-pts[a*2+1],len=(float)Math.hypot(dx,dy);if(len==0)len=1;
            float nx=-dy/len,ny=dx/len,half=width/2*(1+press.at(i/(float)n));
            float ox=pts[i*2]+nx*half,oy=pts[i*2+1]+ny*half,ix=pts[i*2]-nx*half,iy=pts[i*2+1]-ny*half;
            if(i==0){outer.moveTo(ox,oy);inner.moveTo(ix,iy);}else{outer.lineTo(ox,oy);inner.lineTo(ix,iy);}
        }
        outer.close();inner.close();outer.addPath(inner);outer.setFillType(Path.FillType.EVEN_ODD);return outer;
    }

    /** Points on a hand-drawn circle arc; amp is radial drift in pixels. */
    static float[] arc(float cx,float cy,float radius,float startDeg,float sweepDeg,float amp,int steps,Random r){
        Wobble w=new Wobble(r,2,amp,true);float[] pts=new float[(steps+1)*2];
        for(int i=0;i<=steps;i++){float deg=startDeg+sweepDeg*i/steps;double a=Math.toRadians(deg);float rr=radius+w.at(deg/360f);pts[i*2]=cx+rr*(float)Math.cos(a);pts[i*2+1]=cy+rr*(float)Math.sin(a);}
        return pts;
    }

    static Path ring(float cx,float cy,float radius,float width,float amp,Random r){
        int steps=Math.max(48,(int)(radius*0.9f));float[] pts=arc(cx,cy,radius,0,360,amp,steps,r);
        float[] open=new float[steps*2];System.arraycopy(pts,0,open,0,steps*2);return closed(open,width,r);
    }

    /** Rounded rectangle perimeter drawn as one closed pen line. */
    static Path roundRect(float x,float y,float w,float h,float radius,float width,float amp,Random r){
        java.util.ArrayList<float[]> list=new java.util.ArrayList<>();
        addLine(list,x+radius,y,x+w-radius,y,24);addCorner(list,x+w-radius,y+radius,radius,-90);
        addLine(list,x+w,y+radius,x+w,y+h-radius,48);addCorner(list,x+w-radius,y+h-radius,radius,0);
        addLine(list,x+w-radius,y+h,x+radius,y+h,24);addCorner(list,x+radius,y+h-radius,radius,90);
        addLine(list,x,y+h-radius,x,y+radius,48);addCorner(list,x+radius,y+radius,radius,180);
        Wobble wob=new Wobble(r,2,amp,true);float cx=x+w/2,cy=y+h/2;int n=list.size();float[] pts=new float[n*2];
        for(int i=0;i<n;i++){float[] p=list.get(i);float dx=p[0]-cx,dy=p[1]-cy,len=(float)Math.hypot(dx,dy);if(len==0)len=1;float d=wob.at(i/(float)n);pts[i*2]=p[0]+dx/len*d;pts[i*2+1]=p[1]+dy/len*d;}
        return closed(pts,width,r);
    }
    private static void addLine(java.util.List<float[]> l,float x0,float y0,float x1,float y1,int steps){for(int i=0;i<steps;i++){float t=i/(float)steps;l.add(new float[]{x0+(x1-x0)*t,y0+(y1-y0)*t});}}
    private static void addCorner(java.util.List<float[]> l,float cx,float cy,float r,float startDeg){for(int i=0;i<12;i++){double a=Math.toRadians(startDeg+90*i/12f);l.add(new float[]{cx+r*(float)Math.cos(a),cy+r*(float)Math.sin(a)});}}

    /** A slightly drifting straight pen line between two points. */
    static Path line(float x0,float y0,float x1,float y1,float width,float amp,float taper,Random r){
        int steps=24;Wobble w=new Wobble(r,1,amp,false);float dx=x1-x0,dy=y1-y0,len=(float)Math.hypot(dx,dy);if(len==0)len=1;float nx=-dy/len,ny=dx/len;
        float[] pts=new float[(steps+1)*2];
        for(int i=0;i<=steps;i++){float t=i/(float)steps,o=w.at(t);pts[i*2]=x0+dx*t+nx*o;pts[i*2+1]=y0+dy*t+ny*o;}
        return stroke(pts,width,taper,r);
    }

    static void dot(Path into,float x,float y,float radius,Random r){float rr=radius*(0.88f+r.nextFloat()*0.24f);into.addOval(x-rr+(r.nextFloat()-0.5f)*0.5f,y-rr*0.94f,x+rr,y+rr*0.98f,Path.Direction.CW);}
}
