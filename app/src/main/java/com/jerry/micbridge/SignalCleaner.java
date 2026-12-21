package com.jerry.micbridge;

import java.util.Arrays;

/**
 * Always-on input hygiene ahead of the voice effects.
 *
 * Hum filter: a 70 Hz second-order high-pass removes DC, handling rumble and most of the mains
 * fundamental; narrow notches remove what is left of 50/60 Hz mains hum and its next two harmonics.
 *
 * Feedback guard: a short FFT watches the microphone for what a speaker-to-microphone loop sounds
 * like just before and while it squeals. Over a short path that is one rock-steady tone, confirmed
 * in about 140 ms. Over a long (Bluetooth) path it is a few narrow bands that each keep a large share
 * of the energy without a break for about 450 ms; speech moves and pauses long before that.
 * Each confirmed tone gets a narrow notch; a tone that survives its notch gets a deeper, wider one.
 * Only when eight different tones have been found is the overall level pulled back.
 *
 * Causal, no look-ahead, no allocation after construction. Not thread-safe: audio thread only.
 */
public final class SignalCleaner {
    public static final int MAX_NOTCHES=8;
    private static final double[] HUM={50,60,100,120,150,180};
    private static final float MIN_GUARD_GAIN=0.25f; // -12 dB

    private final int rate;
    private final Biquad highPass=new Biquad();
    private final Biquad[] hum;
    private boolean humFilter=true,feedbackGuard=true;

    // learned feedback notches
    private final Biquad[] notches=new Biquad[MAX_NOTCHES];
    private final double[] notchHz=new double[MAX_NOTCHES],notchDb=new double[MAX_NOTCHES],notchQ=new double[MAX_NOTCHES];
    private final long[] notchAge=new long[MAX_NOTCHES];
    private int notchCount;private long triggers;
    private float guardGain=1,guardTarget=1;private final float guardSlew;

    // detector
    private final int size,hop,minBin,maxBin,confirmFrames,slowFrames,holdFrames;
    private final float[] ring,window,re,im,cos,sin;
    private final int[] reverse;
    private int ringWrite,sinceHop,steady,hold;
    private double steadyBin;
    private final short[] run,miss;

    public SignalCleaner(int rate){
        if(rate<8000||rate>192000)throw new IllegalArgumentException("Unsupported sample rate");
        this.rate=rate;
        highPass.highPass(rate,70,Math.sqrt(0.5));
        int usable=0;for(double hz:HUM)if(hz<rate*0.45)usable++;
        hum=new Biquad[usable];for(int i=0;i<usable;i++){hum[i]=new Biquad();hum[i].notch(rate,HUM[i],-120,HUM[i]<90?20:25);}
        for(int i=0;i<MAX_NOTCHES;i++)notches[i]=new Biquad();
        guardSlew=(float)Math.exp(-1.0/(rate*0.050));
        // about 21 ms of signal per frame, half-overlapped
        size=Integer.highestOneBit(Math.max(128,Math.min(4096,(int)(rate*0.025))));hop=size/2;
        minBin=Math.max(2,(int)Math.ceil(150.0*size/rate));
        maxBin=Math.min(size/2-2,(int)(Math.min(8000,rate*0.45)*size/rate));
        double hopSeconds=hop/(double)rate;
        confirmFrames=Math.max(6,(int)Math.round(0.14/hopSeconds));
        slowFrames=Math.max(12,(int)Math.round(0.45/hopSeconds));
        holdFrames=Math.max(4,(int)Math.round(0.20/hopSeconds));
        ring=new float[size];window=new float[size];re=new float[size];im=new float[size];cos=new float[size/2];sin=new float[size/2];reverse=new int[size];run=new short[size/2];miss=new short[size/2];
        int bits=Integer.numberOfTrailingZeros(size);
        for(int i=0;i<size;i++){window[i]=(float)(0.5-0.5*Math.cos(2*Math.PI*i/size));reverse[i]=Integer.reverse(i)>>>(32-bits);}
        for(int i=0;i<size/2;i++){cos[i]=(float)Math.cos(2*Math.PI*i/size);sin[i]=(float)Math.sin(2*Math.PI*i/size);}
    }

    public void setHumFilter(boolean on){if(on!=humFilter){humFilter=on;highPass.reset();for(Biquad b:hum)b.reset();}}
    /** Switching the guard off forgets what it learned, so switching it back on starts clean. */
    public void setFeedbackGuard(boolean on){if(on!=feedbackGuard){feedbackGuard=on;forget();}}
    public int notchCount(){return notchCount;}
    public long triggerCount(){return triggers;}
    public float guardGain(){return guardTarget;}
    public double notchFrequency(int index){return index<notchCount?notchHz[index]:0;}

    /** Clears filter memory (after a mute) but keeps the learned notches: the room has not changed. */
    public void reset(){
        highPass.reset();for(Biquad b:hum)b.reset();for(Biquad b:notches)b.reset();
        Arrays.fill(ring,0);ringWrite=sinceHop=steady=0;hold=0;guardGain=guardTarget;clearTracks();
    }
    private void forget(){notchCount=0;triggers=0;guardGain=guardTarget=1;for(Biquad b:notches)b.reset();Arrays.fill(ring,0);ringWrite=sinceHop=steady=hold=0;clearTracks();}
    private void clearTracks(){Arrays.fill(run,(short)0);Arrays.fill(miss,(short)0);}

    public float process(float x){
        double y=x;
        if(humFilter){y=highPass.process(y);for(Biquad b:hum)y=b.process(y);}
        if(!feedbackGuard)return (float)y;
        ring[ringWrite]=(float)y;ringWrite=(ringWrite+1)%size;
        if(++sinceHop>=hop){sinceHop=0;analyse();}
        for(int i=0;i<notchCount;i++)y=notches[i].process(y);
        guardGain=guardSlew*guardGain+(1-guardSlew)*guardTarget;
        return (float)(y*guardGain);
    }

    private void analyse(){
        for(int i=0;i<size;i++){int from=(ringWrite+i)%size;re[reverse[i]]=ring[from]*window[i];im[reverse[i]]=0;}
        for(int len=2;len<=size;len<<=1){
            int half=len>>1,step=size/len;
            for(int start=0;start<size;start+=len)for(int k=0;k<half;k++){
                float c=cos[k*step],s=-sin[k*step];int a=start+k,b=a+half;
                float tr=re[b]*c-im[b]*s,ti=re[b]*s+im[b]*c;
                re[b]=re[a]-tr;im[b]=im[a]-ti;re[a]+=tr;im[a]+=ti;
            }
        }
        double total=0,best=0;int peak=-1;
        for(int k=minBin;k<=maxBin;k++){double p=(double)re[k]*re[k]+(double)im[k]*im[k];re[k]=(float)p;total+=p;if(p>best){best=p;peak=k;}}
        if(hold>0){hold--;steady=0;clearTracks();return;}
        if(peak<=minBin||peak>=maxBin){steady=0;clearTracks();return;}
        double energy=re[peak-1]+best+re[peak+1],bin=interpolate(peak);
        boolean loud=Math.sqrt(best)*4/size>=0.004;               // Hann-windowed sine amplitude
        // fast path: one tone carries the spectrum and does not move; a sung or spoken pitch wanders
        if(loud&&energy>=0.70*total){
            if(steady>0&&Math.abs(bin-steadyBin)<=0.12){steady++;steadyBin+=(bin-steadyBin)/steady;}
            else{steady=1;steadyBin=bin;}
        }else steady=0;
        // slow path: a band that keeps at least an eighth of the energy, frame after frame.
        // Two missed frames are forgiven: neighbouring loop harmonics beat against each other.
        boolean placed=false;int lastPlaced=-100;
        for(int k=minBin+1;k<maxBin;k++){
            if(loud&&re[k-1]+re[k]+re[k+1]>=0.125*total){if(run[k]<Short.MAX_VALUE)run[k]++;miss[k]=0;}
            else if(run[k]>0&&++miss[k]>2)run[k]=0;
        }
        if(steady>=confirmFrames){place(steadyBin*rate/size,12);placed=true;}
        else for(int k=minBin+1;k<maxBin;k++)if(run[k]>=slowFrames&&re[k]>=re[k-1]&&re[k]>=re[k+1]&&k-lastPlaced>3){place(interpolate(k)*rate/size,6);placed=true;lastPlaced=k;}
        if(placed){steady=0;clearTracks();hold=holdFrames;}
    }
    /** Parabolic interpolation on log power puts the frequency well inside one bin. */
    private double interpolate(int k){
        double la=Math.log(re[k-1]+1e-30),lb=Math.log(re[k]+1e-30),lc=Math.log(re[k+1]+1e-30),denominator=la-2*lb+lc;
        return k+(denominator<0?Math.max(-0.5,Math.min(0.5,0.5*(la-lc)/denominator)):0);
    }

    /** A long loop squeals across a band rather than at one pitch, so its notch starts wider. */
    private void place(double hz,double q){
        triggers++;
        for(int i=0;i<notchCount;i++)if(Math.abs(notchHz[i]-hz)<=notchHz[i]*Math.max(0.04,0.6/notchQ[i])){
            // the tone survived or slid beside its notch: go deeper and wider, re-centred
            notchHz[i]=(notchHz[i]+hz)/2;notchDb[i]=Math.max(-36,notchDb[i]-6);notchQ[i]=Math.max(3,Math.min(q,notchQ[i])*0.75);
            notchAge[i]=triggers;notches[i].notch(rate,notchHz[i],notchDb[i],notchQ[i]);return;
        }
        int slot=notchCount;
        if(notchCount==MAX_NOTCHES){
            // eight separate tones means the system is simply too loud for the room
            guardTarget=Math.max(MIN_GUARD_GAIN,guardTarget*0.7079f);
            slot=0;for(int i=1;i<MAX_NOTCHES;i++)if(notchAge[i]<notchAge[slot])slot=i;
        }else notchCount++;
        notchHz[slot]=hz;notchDb[slot]=-12;notchQ[slot]=q;notchAge[slot]=triggers;
        notches[slot].reset();notches[slot].notch(rate,hz,-12,q);
    }

    /** RBJ biquad, transposed direct form II, double-precision state. */
    private static final class Biquad {
        private double b0=1,b1,b2,a1,a2,z1,z2;
        void highPass(int rate,double hz,double q){
            double w=2*Math.PI*hz/rate,c=Math.cos(w),alpha=Math.sin(w)/(2*q),a0=1+alpha;
            b0=(1+c)/2/a0;b1=-(1+c)/a0;b2=(1+c)/2/a0;a1=-2*c/a0;a2=(1-alpha)/a0;
        }
        /** Cut of {@code db} at {@code hz}; {@code q} sets the -3 dB width (hz / q) whatever the depth. */
        void notch(int rate,double hz,double db,double q){
            double depth=Math.pow(10,db/20),w=2*Math.PI*hz/rate,c=Math.cos(w),alpha=Math.sin(w)/(2*q),a0=1+alpha;
            b0=(1+alpha*depth)/a0;b1=-2*c/a0;b2=(1-alpha*depth)/a0;a1=-2*c/a0;a2=(1-alpha)/a0;
        }
        double process(double x){double y=b0*x+z1;z1=b1*x-a1*y+z2;z2=b2*x-a2*y;return y;}
        void reset(){z1=z2=0;}
    }
}
