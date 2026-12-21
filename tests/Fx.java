import com.jerry.micbridge.*;

/** Test fixtures: short effect constructors and a processor with input cleaning off and the mute fade complete. */
final class Fx {
    static EffectSettings fx(boolean enabled,boolean clarity,float pitch,float tone,float robot,float echo,int millis){return fx(enabled,clarity,pitch,tone,0,0,0,0,false,robot,echo,millis);}
    static EffectSettings fx(boolean enabled,boolean clarity,float pitch,float tone,float bass,float mid,float treble,float growl,boolean speech,float robot,float echo,int millis){return fx(enabled,clarity,pitch,tone,bass,mid,treble,growl,speech,robot,echo,millis,0,0,false);}
    static EffectSettings fx(boolean enabled,boolean clarity,float pitch,float tone,float bass,float mid,float treble,float growl,boolean speech,float robot,float echo,int millis,float noise,float deEss,boolean autoLevel){return new EffectSettings(enabled,clarity,pitch,tone,bass,mid,treble,growl,speech,robot,echo,millis,noise,deEss,autoLevel,0);}
    /** Bit-exact effect tests need the hum filter and feedback guard off, and the 8 ms unmute ramp finished. */
    static SignalProcessor raw(int rate){SignalProcessor dsp=new SignalProcessor(rate);dsp.setCleaning(false,false);open(dsp,rate);return dsp;}
    static void open(SignalProcessor dsp,int rate){short[] in=new short[rate/50],out=new short[in.length*2];dsp.process(in,in.length,out,1,false,EffectSettings.natural());}
    /** Mute for 20 ms: long enough for the fade-out to finish and the processor to clear its state. */
    static void mute(SignalProcessor dsp,int rate,EffectSettings fx){short[] in=new short[rate/50],out=new short[in.length*2];dsp.process(in,in.length,out,1,true,fx);}
    private Fx(){}
}
