package com.jerry.micbridge;

import java.util.Arrays;

/** Input cleaning (hum filter, feedback guard), streaming mono effects, peak limiting, a click-free
 * mute fade and stereo duplication. No per-block allocations. */
public final class SignalProcessor {
    private final int rate;
    private final VoiceEqualizer eq;
    private final VoiceEnhancer enhancer;
    private final MetallicVoice metallic;
    private final SignalCleaner cleaner;
    private volatile boolean humFilter=true,feedbackGuard=true;
    private final float fadeStep;
    private float fade;
    private float speechEnvelope;
    private final float[] pitchBuffer, echoBuffer;
    private final float limiterRelease;
    private int pitchWrite, echoWrite;
    private float limiter=1f, low, hpIn, hpOut;
    private double pitchPhase, robotPhase;
    private boolean wasMuted=true;
    private EffectSettings previous=EffectSettings.natural();
    public SignalProcessor(int rate) {
        if(rate<8000 || rate>192000) throw new IllegalArgumentException("Unsupported sample rate");
        this.rate=rate; eq=new VoiceEqualizer(rate); enhancer=new VoiceEnhancer(rate);metallic=new MetallicVoice(rate);cleaner=new SignalCleaner(rate);fadeStep=1f/Math.max(1,rate*8/1000); pitchBuffer=new float[rate/10]; echoBuffer=new float[rate];limiterRelease=(float)Math.exp(-1.0/(rate*0.080));
    }
    public void setNoiseFloor(float rms){enhancer.setNoiseFloor(rms);}
    /** Both stages are on by default. Safe to call from another thread; applied at the next block. */
    public void setCleaning(boolean hum,boolean guard){humFilter=hum;feedbackGuard=guard;}
    public int feedbackNotches(){return cleaner.notchCount();}
    public float feedbackGuardGain(){return cleaner.guardGain();}
    public float process(short[] input,int count,short[] output,float gain,boolean muted,EffectSettings fx) {
        if(count<0 || count>input.length || count>output.length/2) throw new IllegalArgumentException("Invalid audio block");
        if(fx==null) throw new IllegalArgumentException("Missing effect settings");
        gain=Float.isNaN(gain)?1f:Math.max(0.1f,Math.min(3f,gain));
        float rawPeak=0;
        for(int i=0;i<count;i++) rawPeak=Math.max(rawPeak,Math.abs((int)input[i])/32768f);
        cleaner.setHumFilter(humFilter);cleaner.setFeedbackGuard(feedbackGuard);
        if(muted&&fade<=0) {
            if(!wasMuted) reset();
            wasMuted=true; Arrays.fill(output,0,count*2,(short)0); return rawPeak;
        }
        wasMuted=false;
        if(previous.enabled!=fx.enabled || previous.clarity!=fx.clarity || previous.speech!=fx.speech || previous.autoLevel!=fx.autoLevel || (previous.noise>0)!=(fx.noise>0) || (previous.deEss>0)!=(fx.deEss>0) || previous.pitch!=fx.pitch || previous.echoMillis!=fx.echoMillis || (previous.echo>0 && fx.echo==0)) resetEffects();
        if(previous.metal>0&&fx.metal==0)metallic.reset();
        previous=fx;
        if(fx.enabled) eq.configure(fx.bass,fx.mid,fx.treble);
        float attack=(float)Math.exp(-1.0/(rate*0.010)), release=(float)Math.exp(-1.0/(rate*0.180));
        double ratio=Math.pow(2,fx.pitch/12.0), window=rate*0.04;
        double robotStep=2*Math.PI*70/rate;
        float alpha=(float)(1-Math.exp(-2*Math.PI*600/rate));
        float hpAlpha=(float)Math.exp(-2*Math.PI*90/rate);
        float bright=(float)Math.pow(10,fx.tone/20), warm=(float)Math.pow(10,-fx.tone/20);
        int echoDelay=Math.round(rate*fx.echoMillis/1000f);
        for(int i=0;i<count;i++) {
            float x=cleaner.process(input[i]/32768f);
            if(fx.enabled) {
                if(fx.clarity) { float h=hpAlpha*(hpOut+x-hpIn); hpIn=x; hpOut=h; x=h; }
                low+=alpha*(x-low); if(fx.tone!=0) x=low*warm+(x-low)*bright;
                x=eq.process(x);
                if(fx.noise>0||fx.deEss>0||fx.autoLevel)x=enhancer.process(x,fx);
                pitchBuffer[pitchWrite]=x;
                if(fx.pitch!=0) {
                    pitchPhase+=(1-ratio)/window; pitchPhase-=Math.floor(pitchPhase);
                    double second=pitchPhase+0.5; if(second>=1) second-=1;
                    float blend=(float)(0.5-0.5*Math.cos(2*Math.PI*pitchPhase));
                    x=readPitch(2+pitchPhase*window)*blend+readPitch(2+second*window)*(1-blend);
                }
                pitchWrite=(pitchWrite+1)%pitchBuffer.length;
                if(fx.growl>0) {
                    float textured=(float)Math.tanh(x*(1+fx.growl*10));
                    x=x*(1-fx.growl)+textured*fx.growl;
                }
                if(fx.metal>0)x=metallic.process(x,fx.metal);
                if(fx.speech) {
                    float magnitude=Math.abs(x), coefficient=magnitude>speechEnvelope?attack:release;
                    speechEnvelope=coefficient*speechEnvelope+(1-coefficient)*magnitude;
                    if(speechEnvelope>0.126f) x*=(float)Math.pow(0.126f/speechEnvelope,0.6);
                }
                if(fx.robot>0) x*=1-fx.robot+fx.robot*(float)Math.sin(robotPhase);
                robotPhase+=robotStep; if(robotPhase>=2*Math.PI) robotPhase-=2*Math.PI;
                if(fx.echo>0) {
                    int tap=(echoWrite-echoDelay+echoBuffer.length)%echoBuffer.length;
                    float delayed=echoBuffer[tap]; echoBuffer[echoWrite]=x+delayed*0.22f;
                    x+=delayed*fx.echo; echoWrite=(echoWrite+1)%echoBuffer.length;
                }
            }
            x*=gain;
            float magnitude=Math.abs(x),target=magnitude>0.9f?0.9f/magnitude:1f;
            // Causal peak control: a late peak must not attenuate earlier speech in the block.
            limiter=target<limiter?target:limiterRelease*limiter+(1-limiterRelease)*target;
            // 8 ms ramp in and out of mute, so a speaker never receives a step
            fade=muted?Math.max(0,fade-fadeStep):Math.min(1,fade+fadeStep);
            int value=Math.round(x*limiter*fade*32768);
            short sample=(short)Math.max(-29490,Math.min(29490,value));
            output[i*2]=sample; output[i*2+1]=sample;
        }
        if(muted&&fade<=0){reset();wasMuted=true;}
        return rawPeak;
    }
    private float readPitch(double delay) {
        double at=pitchWrite-delay; if(at<0) at+=pitchBuffer.length;
        int index=(int)at; double fraction=at-index;
        return (float)(pitchBuffer[index]*(1-fraction)+pitchBuffer[(index+1)%pitchBuffer.length]*fraction);
    }
    private void reset() { resetEffects(); cleaner.reset(); }
    private void resetEffects() {
        Arrays.fill(pitchBuffer,0); Arrays.fill(echoBuffer,0); eq.reset(); enhancer.reset();metallic.reset(); speechEnvelope=0;
        pitchWrite=echoWrite=0; pitchPhase=robotPhase=0; low=hpIn=hpOut=0; limiter=1;
    }
}
