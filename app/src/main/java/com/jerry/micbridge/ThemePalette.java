package com.jerry.micbridge;

/**
 * Ink palettes shared by native screens and platform-independent contrast tests.
 * Black and white like the mark; the only colour is the on-air red, used for the live state and clipping.
 */
public final class ThemePalette {
    public static final String[] NAMES={"Follow system","Ink on paper","Graphite","Stage black"};
    public final boolean dark;
    /** accent equals ink: selection is shown by inking, not by a hue. warning is the on-air red. */
    public final int background,surface,ink,secondary,accent,soft,border,warning,onWarning;
    private ThemePalette(boolean dark,int bg,int paper,int ink,int sub,int soft,int border,int live,int onLive){this.dark=dark;background=bg;surface=paper;this.ink=ink;secondary=sub;accent=ink;this.soft=soft;this.border=border;warning=live;onWarning=onLive;}
    public static ThemePalette resolve(int mode,boolean systemDark){
        if(mode==3)return new ThemePalette(true,0xFF000000,0xFF0E0E0E,0xFFF5F5F2,0xFFA3A3A0,0xFF1F1F1F,0xFF2E2E2E,0xFFFF5A3C,0xFF000000);
        if(mode==2||(mode==0&&systemDark))return new ThemePalette(true,0xFF141414,0xFF1D1D1D,0xFFF5F5F2,0xFFA8A8A5,0xFF2A2A2A,0xFF363636,0xFFFF5A3C,0xFF0E0E0E);
        return new ThemePalette(false,0xFFFFFFFF,0xFFF3F3F3,0xFF0E0E0E,0xFF5C5C5C,0xFFE6E6E6,0xFFD4D4D4,0xFFC8211A,0xFFFFFFFF);
    }
    public int buttonText(int fill){return fill==ink?background:fill==warning?onWarning:ink;}
}
