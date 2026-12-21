import com.jerry.micbridge.*;
import java.util.*;

/** Hum filter, mute fade and the feedback guard, including a simulated speaker-to-microphone loop. */
public final class CleanSignalTest {
    static void check(boolean condition,String message){if(!condition)throw new AssertionError(message);}
    static double db(double ratio){return 20*Math.log10(Math.max(1e-12,ratio));}

    /** Steady-state gain of the cleaner alone for one sine, measured over the final second. */
    static double gain(int rate,double hz,boolean hum){
        SignalCleaner cleaner=new SignalCleaner(rate);cleaner.setHumFilter(hum);cleaner.setFeedbackGuard(false);
        double in=0,out=0;int total=rate*4;
        for(int i=0;i<total;i++){float x=(float)(0.1*Math.sin(2*Math.PI*hz*i/rate)),y=cleaner.process(x);if(i>=total-rate){in+=x*x;out+=y*y;}}
        return Math.sqrt(out/in);
    }

    /** Resonant band-pass standing in for a room mode. */
    static final class Mode {
        final double b0,a1,a2;double x1,x2,y1,y2;
        Mode(int rate,double hz,double q){double w=2*Math.PI*hz/rate,alpha=Math.sin(w)/(2*q),a0=1+alpha;b0=alpha/a0;a1=-2*Math.cos(w)/a0;a2=(1-alpha)/a0;}
        double process(double x){double y=b0*x-b0*x2-a1*y1-a2*y2;x2=x1;x1=x;y2=y1;y1=y;return y;}
    }

    /** Result of running the processor inside an acoustic loop. */
    static final class Loop {double tailRms,peakRms;int notches;float guardGain;}

    /**
     * microphone = talker + loopGain * room(speaker output delayed).
     * The room passes a little of everything and resonates at two modes, so with loopGain above 1
     * the loop is unstable at those modes and squeals unless something intervenes.
     */
    static Loop loop(int rate,double delaySeconds,double loopGain,boolean guard,double seconds,short[] talker){
        SignalProcessor dsp=new SignalProcessor(rate);dsp.setCleaning(true,guard);
        int block=AudioRoutePlan.blockFrames(rate,true),delay=Math.max(block,(int)(rate*delaySeconds)),total=(int)(rate*seconds);
        double[] line=new double[delay];int at=0;
        Mode first=new Mode(rate,1300,8),second=new Mode(rate,2700,8);
        short[] in=new short[block],out=new short[block*2];Random noise=new Random(7);
        Loop result=new Loop();double tail=0,window=0;int tailCount=0,windowCount=0;
        for(int n=0;n<total;n+=block){
            for(int i=0;i<block;i++){
                double returned=line[(at+i)%delay];
                double room=0.25*returned+first.process(returned)+0.8*second.process(returned);
                double voice=talker!=null?talker[(n+i)%talker.length]:n+i<rate*3/10?noise.nextGaussian()*1500:0;
                in[i]=(short)Math.max(-32768,Math.min(32767,Math.round(voice+loopGain*room)));
            }
            dsp.process(in,block,out,1,false,EffectSettings.natural());
            for(int i=0;i<block;i++){
                line[(at+i)%delay]=out[i*2];double v=out[i*2]/32768.0;
                if(n+i>=total-rate){tail+=v*v;tailCount++;}
                window+=v*v;if(++windowCount==rate/10){result.peakRms=Math.max(result.peakRms,Math.sqrt(window/windowCount));window=0;windowCount=0;}
            }
            at=(at+block)%delay;
        }
        result.tailRms=Math.sqrt(tail/Math.max(1,tailCount));result.notches=dsp.feedbackNotches();result.guardGain=dsp.feedbackGuardGain();return result;
    }

    /** Speech-like test signal: gliding pitch, moving formants, syllable rhythm and pauses. */
    static short[] speech(int rate,double seconds,boolean heldVowel){
        int total=(int)(rate*seconds);short[] s=new short[total];Random random=new Random(11);
        double phase=0;Mode f1=new Mode(rate,700,5),f2=new Mode(rate,1200,6),f3=new Mode(rate,2500,6);
        double[] raw=new double[total];double peak=1e-9;
        for(int i=0;i<total;i++){
            double t=i/(double)rate;
            double f0=heldVowel?150:130+35*Math.sin(2*Math.PI*0.7*t)+12*Math.sin(2*Math.PI*2.3*t+1);
            phase+=f0/rate;double pulse=0;if(phase>=1){phase-=1;pulse=1;}
            double syllable=heldVowel?1:Math.max(0,Math.sin(2*Math.PI*3.5*t));
            double source=pulse*syllable+random.nextGaussian()*0.002;
            raw[i]=f1.process(source)+0.7*f2.process(source)+0.4*f3.process(source);peak=Math.max(peak,Math.abs(raw[i]));
        }
        for(int i=0;i<total;i++)s[i]=(short)Math.round(raw[i]/peak*9000);
        return s;
    }

    public static void main(String[] args){
        for(int rate:new int[]{16000,44100,48000}){
            // mains hum and its harmonics are removed
            for(double hz:new double[]{50,60,100,120,150,180})check(db(gain(rate,hz,true))<-30,"Hum removed at "+hz+" Hz / "+rate+": "+db(gain(rate,hz,true))+" dB");
            // speech is left alone, including a low male fundamental sitting between two hum notches
            for(double hz:new double[]{300,1000,3000})check(Math.abs(db(gain(rate,hz,true)))<0.3,"Voice band untouched at "+hz+" Hz / "+rate+": "+db(gain(rate,hz,true)));
            check(db(gain(rate,110,true))>-2,"110 Hz fundamental kept: "+db(gain(rate,110,true)));
            check(db(gain(rate,85,true))>-4.5,"85 Hz kept: "+db(gain(rate,85,true)));
            check(Math.abs(db(gain(rate,60,false)))<0.01,"Hum filter off is transparent");
            // a constant offset from a cheap adapter is removed
            SignalCleaner offset=new SignalCleaner(rate);float last=1;for(int i=0;i<rate;i++)last=offset.process(0.2f);check(Math.abs(last)<1e-4,"DC removed: "+last);

            // unmuting and muting ramp over 8 ms: no step is sent to the speaker
            SignalProcessor dsp=new SignalProcessor(rate);dsp.setCleaning(false,false);
            int block=rate/100;short[] in=new short[block],out=new short[block*2];Arrays.fill(in,(short)12000);
            int previous=0,largest=0;
            for(int k=0;k<4;k++){dsp.process(in,block,out,1,false,EffectSettings.natural());for(int i=0;i<block;i++){largest=Math.max(largest,Math.abs(out[i*2]-previous));previous=out[i*2];}}
            check(previous==12000,"Unmute reaches full level: "+previous);
            check(largest<=12000/(rate*8/1000)+2,"Unmute ramps without a step: "+largest);
            largest=0;dsp.process(in,block,out,1,true,EffectSettings.natural());for(int i=0;i<block;i++){largest=Math.max(largest,Math.abs(out[i*2]-previous));previous=out[i*2];}
            check(previous==0&&largest<=12000/(rate*8/1000)+2,"Mute ramps to silence inside 10 ms: "+previous+" / "+largest);
            dsp.process(in,block,out,1,true,EffectSettings.natural());for(short v:out)check(v==0,"Muted output is silent");

            // a speaker-to-microphone loop: wired/USB-like delay and Bluetooth-like delay
            for(double delay:new double[]{0.020,0.250}){
                double seconds=delay<0.1?8:20;
                Loop open=loop(rate,delay,1.5,false,seconds,null),guarded=loop(rate,delay,1.5,true,seconds,null);
                check(open.tailRms>0.3,"Unguarded loop squeals at "+rate+" / "+delay+": "+open.tailRms);
                check(guarded.tailRms<0.003,"Guard silences the squeal at "+rate+" / "+delay+": "+guarded.tailRms);
                check(guarded.notches>=1&&guarded.notches<=5,"A few notches, not a wall: "+guarded.notches);
                check(guarded.guardGain==1f,"Level not reduced for an ordinary loop: "+guarded.guardGain);
            }
            // someone is speaking while the loop is unstable: the squeal is still found and removed
            short[] talker=speech(rate,10,false);
            Loop talking=loop(rate,0.020,1.5,true,10,talker),talkingOpen=loop(rate,0.020,1.5,false,10,talker);
            check(talkingOpen.tailRms>0.3,"Unguarded loop squeals over speech: "+talkingOpen.tailRms);
            check(talking.tailRms<0.25&&talking.notches>=1,"Guard holds the loop while speaking: "+talking.tailRms+" / "+talking.notches);

            // running speech alone must not be mistaken for feedback
            Loop quiet=loop(rate,0.020,0,true,10,speech(rate,10,false));
            check(quiet.notches==0&&quiet.guardGain==1f,"Running speech left alone at "+rate+": "+quiet.notches+" notches");
            // a perfectly steady ten-second note is indistinguishable from feedback: it may be notched,
            // but narrowly, without turning the level down and without silencing the voice
            Loop held=loop(rate,0.020,0,true,10,speech(rate,10,true));
            check(held.notches<=4&&held.guardGain==1f&&held.tailRms>0.02,"Sustained note stays audible at "+rate+": "+held.notches+" / "+held.tailRms);
            // gross over-gain: every mode squeals; the guard ends up bounded and audible, never silent
            Loop extreme=loop(rate,0.020,6,true,12,null);
            check(extreme.notches<=SignalCleaner.MAX_NOTCHES&&extreme.guardGain>=0.25f,"Guard is bounded: "+extreme.notches+" / "+extreme.guardGain);
        }
        System.out.println("PASS: 50/60 Hz hum and harmonics removed with speech band untouched, DC removal, 8 ms mute/unmute ramps; simulated feedback loops silenced at wired and Bluetooth delays, with and without speech; no false notches on running speech, a sustained note stays audible; bounded guard at 16/44.1/48 kHz.");
    }
}
