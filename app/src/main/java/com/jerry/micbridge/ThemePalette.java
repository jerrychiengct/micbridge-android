package com.jerry.micbridge;

/**
 * Palettes shared by native screens and platform-independent contrast tests.
 * Black glass is the house look: near-black panes with light caught on their upper rim, a silver
 * mark and one colour, the on-air red, used only for the live state and clipping.
 */
public final class ThemePalette {
    public static final String[] NAMES={"Follow system","Light glass","Graphite glass","Black glass"};
    /** New installs start in Black glass. */
    public static final int DEFAULT_MODE=3;
    public final boolean dark;
    /** accent equals ink: selection is shown by light, not by a hue. warning is the on-air red. */
    public final int background,surface,ink,secondary,accent,soft,border,warning,onWarning;
    /** Glass pane fill and rim light (ARGB, translucent), window glow, and the mark's metal gradient. */
    public final int glassTop,glassBottom,rimTop,rimMid,rimBottom,glow,markTop,markMid,markBottom;
    private ThemePalette(boolean dark,int bg,int surface,int ink,int sub,int soft,int border,int live,int onLive,
                         int glassTop,int glassBottom,int rimTop,int rimMid,int rimBottom,int glow,int markTop,int markMid,int markBottom){
        this.dark=dark;background=bg;this.surface=surface;this.ink=ink;secondary=sub;accent=ink;this.soft=soft;this.border=border;warning=live;onWarning=onLive;
        this.glassTop=glassTop;this.glassBottom=glassBottom;this.rimTop=rimTop;this.rimMid=rimMid;this.rimBottom=rimBottom;this.glow=glow;this.markTop=markTop;this.markMid=markMid;this.markBottom=markBottom;
    }
    public static ThemePalette resolve(int mode,boolean systemDark){
        if(mode==3||(mode==0&&systemDark))return new ThemePalette(true,0xFF000000,0xFF101012,0xFFF5F5F7,0xFF9A9AA1,0xFF1E1E21,0xFF2C2C30,0xFFFF453A,0xFF000000,
            0x17FFFFFF,0x08FFFFFF,0x47FFFFFF,0x12FFFFFF,0x1AFFFFFF,0xFF1A1A1F,0xFFFFFFFF,0xFFE4E4E8,0xFF9C9CA4);
        if(mode==2)return new ThemePalette(true,0xFF121214,0xFF1D1D20,0xFFF5F5F7,0xFFA6A6AD,0xFF2A2A2E,0xFF38383D,0xFFFF453A,0xFF0E0E0E,
            0x1AFFFFFF,0x0AFFFFFF,0x4DFFFFFF,0x14FFFFFF,0x1FFFFFFF,0xFF26262B,0xFFFFFFFF,0xFFE4E4E8,0xFF9C9CA4);
        return new ThemePalette(false,0xFFF2F2F5,0xFFFFFFFF,0xFF0B0B0C,0xFF5E5E66,0xFFE5E5EA,0xFFD8D8DE,0xFFD70015,0xFFFFFFFF,
            0xE6FFFFFF,0xB3FFFFFF,0x0F000000,0x14000000,0x24000000,0xFFFFFFFF,0xFF3A3A40,0xFF1C1C1F,0xFF0B0B0C);
    }
    public int buttonText(int fill){return fill==ink?background:fill==warning?onWarning:ink;}
}
