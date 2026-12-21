package com.jerry.micbridge;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.media.*;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.util.*;

public final class MainActivity extends Activity implements AudioSessionService.Listener {
    private int BG,PAPER,INK,SUB,TEAL,PALE;
    private ThemePalette palette;
    private boolean studioMode;
    private final List<View> advancedViews=new ArrayList<>();
    private final List<Button> modeButtons=new ArrayList<>();
    private AudioManager audio; private AudioSessionClient engine; private SharedPreferences prefs;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private Map<Integer,AudioDeviceInfo> inputs=Collections.emptyMap(),outputs=Collections.emptyMap();
    private boolean refreshingDevices;
    private final Runnable deviceRefresh=()->refreshDevices();
    private void scheduleDeviceRefresh(){handler.removeCallbacks(deviceRefresh);handler.postDelayed(deviceRefresh,150);}
    private Spinner input,output;
    private Button start,mute,refresh,calibrate; private final Button[] tabs=new Button[4], presets=new Button[VoicePresets.TITLES.length];
    private TextView status,route,level,connectionCount,presetName,fxSummary,audioHealth,calibrationStatus,sessionBadge;
    private LinearLayout creativeBody,presetPanel,tunePanel;private Button creativeToggle,presetTab,tuneTab;
    private RouteView meter;
    private final LinearLayout[] pages=new LinearLayout[4]; private LinearLayout catalogCards;
    private ScrollView scroll; private Switch bypass,clarity,speech,autoLevel,fast,humFilter,feedbackGuard;
    private Slider gain,pitch,tone,bass,mid,treble,growl,robot,echo,delay,noise,deEss,metal;
    private boolean active,ready,calibrating,isMuted=true,destroyed,changing;
    private int liveInputId=-1,liveOutputId=-1,presetIndex=6,selectedPage=-1;
    private final int[] pageScroll=new int[4];
    private final String[] presetTitles=VoicePresets.TITLES,presetHints=VoicePresets.HINTS;
    private final AudioDeviceCallback devices=new AudioDeviceCallback() {
        @Override public void onAudioDevicesAdded(AudioDeviceInfo[] added) { if(!active) scheduleDeviceRefresh(); }
        @Override public void onAudioDevicesRemoved(AudioDeviceInfo[] removed) {
            for(AudioDeviceInfo d:removed) if(active&&(d.getId()==liveInputId||d.getId()==liveOutputId)) stopAudio("Device disconnected");
            if(!active) scheduleDeviceRefresh();
        }
    };
    @Override public void onCreate(Bundle saved) {
        prefs=getSharedPreferences("studio",MODE_PRIVATE);
        palette=ThemePalette.resolve(prefs.getInt("theme",ThemePalette.DEFAULT_MODE),(getResources().getConfiguration().uiMode&android.content.res.Configuration.UI_MODE_NIGHT_MASK)==android.content.res.Configuration.UI_MODE_NIGHT_YES);
        setTheme(palette.dark?R.style.AppTheme_Dark:R.style.AppTheme);
        super.onCreate(saved);
        BG=palette.background;PAPER=palette.surface;INK=palette.ink;SUB=palette.secondary;TEAL=palette.accent;PALE=palette.soft;
        studioMode=prefs.getBoolean("studioMode",true);
        getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
        getWindow().getDecorView().setSystemUiVisibility(palette.dark?0:View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        audio=(AudioManager)getSystemService(AUDIO_SERVICE);
        engine=new AudioSessionClient(this,this); setVolumeControlStream(AudioManager.STREAM_MUSIC);
        buildUi(); restoreSettings();applyWorkspace(); audio.registerAudioDeviceCallback(devices,handler); ensurePermissions();
    }
    private int dp(int v) { return Math.round(v*getResources().getDisplayMetrics().density); }
    private TextView text(String s,int size,int color) {
        TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setFontFeatureSettings("kern");t.setLineSpacing(dp(2),1f);t.setPadding(0,dp(4),0,dp(4));return t;
    }
    private TextView heading(String s,int size) { TextView t=text(s,size,INK);boolean display=size>=32;t.setTypeface(Typeface.create(display?"sans-serif-light":"sans-serif-medium",Typeface.NORMAL));t.setLetterSpacing(display?-0.03f:-0.005f);return t; }
    private TextView eyebrow(String s){TextView t=text(s.toUpperCase(Locale.ROOT),11,SUB);t.setLetterSpacing(0.16f);t.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));t.setPadding(dp(2),0,0,dp(4));return t;}
    private GradientDrawable shape(int color,int radius) { GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d; }
    private LinearLayout vertical() { LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l; }
    private LinearLayout card(LinearLayout parent) {
        LinearLayout l=vertical();l.setPadding(dp(18),dp(14),dp(18),dp(16));l.setBackground(new Glass(palette,dp(24),dp(1)));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(12);parent.addView(l,p);return l;
    }
    /** Primary (ink) and live (red) actions are solid glass; everything else is clear glass or, for PAPER, a bare link. */
    private void surface(View view,int color,int radius){Drawable pane=color==PAPER?null:color==INK||color==palette.warning?new Glass(palette,-1,dp(1),color):new Glass(palette,-1,dp(1));view.setBackground(new RippleDrawable(ColorStateList.valueOf((INK&0x00FFFFFF)|0x1F000000),pane,shape(Color.WHITE,100)));}
    /** Text fields sit in a clear glass pill. */
    private Drawable outline(){return new Glass(palette,-1,dp(1));}
    /** Selection is shown by light: the chosen option sits in a glass pill, the rest are plain text. */
    private void choice(Button b,boolean selected){b.setBackground(new RippleDrawable(ColorStateList.valueOf((INK&0x00FFFFFF)|0x1F000000),selected?new Glass(palette,-1,dp(1)):null,shape(Color.WHITE,100)));b.setTextColor(selected?INK:SUB);b.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));b.setSelected(selected);}
    private void stage(String word,int routeState){sessionBadge.setText(word);sessionBadge.setTextColor(routeState==RouteView.LIVE?palette.warning:INK);meter.setState(routeState);}
    private Button button(String label,int color) {
        Button b=new Button(this);b.setText(label);b.setTextSize(14);b.setAllCaps(false);b.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
        b.setTextColor(palette.buttonText(color));surface(b,color,16);b.setMinWidth(0);b.setMinimumWidth(0);
        b.setMinHeight(dp(52));b.setPadding(dp(12),dp(10),dp(12),dp(10));b.setStateListAnimator(null);return b;
    }
    private void icon(Button button,int kind,int color,boolean above){StudioIcon drawable=new StudioIcon(kind,color);drawable.setBounds(0,0,dp(above?22:18),dp(above?22:18));button.setCompoundDrawablePadding(dp(above?5:8));button.setCompoundDrawables(above?null:drawable,above?drawable:null,null,null);}
    private void pageTitle(LinearLayout page,String title,String subtitle){TextView h=heading(title,40);h.setLineSpacing(0,0.9f);h.setPadding(dp(2),dp(8),0,0);page.addView(h);TextView detail=text(subtitle,14,SUB);detail.setPadding(dp(2),0,0,dp(14));page.addView(detail);}
    private Switch toggle(String title){Switch control=new Switch(this);control.setText(title);control.setTextSize(15);control.setTextColor(INK);control.setPadding(0,dp(10),0,dp(10));control.setMinHeight(dp(52));control.setSwitchPadding(dp(12));ColorStateList track=new ColorStateList(new int[][]{new int[]{android.R.attr.state_checked},new int[]{}},new int[]{TEAL,palette.border});control.setTrackTintList(track);control.setThumbTintList(new ColorStateList(new int[][]{new int[]{android.R.attr.state_checked},new int[]{}},new int[]{BG,SUB}));return control;}
    private void divider(LinearLayout parent){View line=new View(this);line.setBackgroundColor(palette.border);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(1));lp.setMargins(0,dp(10),0,dp(10));parent.addView(line,lp);}
    private void details(String title,String body){new AlertDialog.Builder(this).setTitle(title).setMessage(body).setPositiveButton("Done",null).show();}
    private void creativeExpanded(boolean expanded){creativeBody.setVisibility(expanded?View.VISIBLE:View.GONE);creativeToggle.setText(expanded?"Creative effects   −":"Creative effects   +");creativeToggle.setContentDescription(expanded?"Collapse creative effects":"Expand creative effects");}
    private void enabled(View view,boolean value){view.setEnabled(value);view.setAlpha(value?1f:0.45f);}
    private void fullButton(LinearLayout p,Button b) { b.setMinHeight(dp(50)); LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(10);p.addView(b,lp); }
    private void buildUi() {
        LinearLayout root=vertical();setContentView(root);
        // black glass backdrop: a faint light source above the top-left corner
        GradientDrawable backdrop=new GradientDrawable();backdrop.setGradientType(GradientDrawable.RADIAL_GRADIENT);backdrop.setGradientCenter(0.15f,0f);backdrop.setGradientRadius(getResources().getDisplayMetrics().widthPixels*1.3f);backdrop.setColors(new int[]{palette.glow,BG,BG});root.setBackground(backdrop);
        root.setOnApplyWindowInsetsListener((v,insets)->{
            int top,bottom,left,right;
            if(Build.VERSION.SDK_INT>=30) { Insets n=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());top=n.top;bottom=n.bottom;left=n.left;right=n.right; }
            else { top=insets.getSystemWindowInsetTop();bottom=insets.getSystemWindowInsetBottom();left=insets.getSystemWindowInsetLeft();right=insets.getSystemWindowInsetRight(); }
            root.setPadding(left,top,right,bottom);return insets;
        });
        LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);header.setPadding(dp(22),dp(14),dp(16),dp(6));
        ImageView logo=new ImageView(this);logo.setImageDrawable(new GlassMark(palette));logo.setContentDescription("MicBridge logo");LinearLayout.LayoutParams logoSize=new LinearLayout.LayoutParams(dp(36),dp(24));logoSize.rightMargin=dp(12);header.addView(logo,logoSize);
        TextView name=heading("MicBridge",19);header.addView(name,new LinearLayout.LayoutParams(0,-2,1));
        Button theme=button("",BG);icon(theme,10,INK,false);theme.setPadding(dp(13),0,0,0);theme.setContentDescription("Choose app theme");header.addView(theme,new LinearLayout.LayoutParams(dp(44),dp(44)));theme.setOnClickListener(v->chooseTheme());
        root.addView(header);
        scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setClipToPadding(false);scroll.setVerticalScrollBarEnabled(false);scroll.setPadding(dp(16),dp(2),dp(16),dp(12));
        LinearLayout content=vertical();scroll.addView(content);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        for(int i=0;i<4;i++) { pages[i]=vertical();content.addView(pages[i]); }
        buildLive(pages[0]);buildStudio(pages[1]);buildSpeakers(pages[2]);buildAbout(pages[3]);
        // dock: session status, the two actions, then a floating glass tab bar
        LinearLayout dock=vertical();dock.setPadding(dp(16),dp(4),dp(16),dp(10));
        status=text("Connect a microphone and speaker",12,SUB);status.setMaxLines(2);status.setPadding(dp(6),0,0,dp(2));status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);dock.addView(status);
        LinearLayout actions=new LinearLayout(this);actions.setBaselineAligned(false);start=button("Start session",INK);icon(start,4,start.getCurrentTextColor(),false);enabled(start,false);mute=button("Unmute",PALE);icon(mute,6,INK,false);enabled(mute,false);
        start.setMinHeight(dp(54));mute.setMinHeight(dp(54));LinearLayout.LayoutParams a=new LinearLayout.LayoutParams(0,-1,1);a.setMargins(0,dp(4),dp(5),dp(10));actions.addView(start,a);
        LinearLayout.LayoutParams b=new LinearLayout.LayoutParams(0,-1,1);b.setMargins(dp(5),dp(4),0,dp(10));actions.addView(mute,b);dock.addView(actions);
        start.setOnClickListener(v->{if(active)stopAudio("Session stopped");else startAudio();});
        mute.setOnClickListener(v->toggleMute());
        LinearLayout nav=new LinearLayout(this);nav.setBaselineAligned(false);nav.setPadding(dp(5),dp(5),dp(5),dp(5));nav.setBackground(new Glass(palette,-1,dp(1)));
        String[] labels={"Live","Effects","Speakers","About"};
        for(int i=0;i<4;i++) { final int n=i;tabs[i]=button(labels[i],PAPER);tabs[i].setTextSize(14);tabs[i].setMinHeight(dp(44));tabs[i].setPadding(dp(4),dp(6),dp(4),dp(6));tabs[i].setMaxLines(1);tabs[i].setAutoSizeTextTypeUniformWithConfiguration(9,Math.round(14*getResources().getConfiguration().fontScale),1,android.util.TypedValue.COMPLEX_UNIT_SP);nav.addView(tabs[i],new LinearLayout.LayoutParams(0,-1,1));tabs[i].setOnClickListener(v->showPage(n)); }
        dock.addView(nav);root.addView(dock);showPage(Math.max(0,Math.min(3,prefs.getInt("page",0))));
    }
    private void showEffectPanel(boolean tune){presetPanel.setVisibility(tune?View.GONE:View.VISIBLE);tunePanel.setVisibility(tune?View.VISIBLE:View.GONE);choice(presetTab,!tune);choice(tuneTab,tune);}
    private void chooseTheme(){new AlertDialog.Builder(this).setTitle("Appearance").setSingleChoiceItems(ThemePalette.NAMES,prefs.getInt("theme",ThemePalette.DEFAULT_MODE),(dialog,index)->{saveSettings();prefs.edit().putInt("theme",index).apply();dialog.dismiss();recreate();}).setNegativeButton("Done",null).show();}
    private void applyWorkspace(){if(!studioMode&&presetPanel!=null)showEffectPanel(false);for(View view:advancedViews)view.setVisibility(studioMode?View.VISIBLE:View.GONE);for(Button b:modeButtons){boolean selected=b.getText().toString().equals(studioMode?"Studio":"Simple");choice(b,selected);} }
    private void presetSurface(Button b,boolean selected){b.setBackground(new RippleDrawable(ColorStateList.valueOf((INK&0xFFFFFF)|0x1F000000),selected?new Glass(palette,dp(20),dp(1),INK):new Glass(palette,dp(20),dp(1)),shape(Color.WHITE,20)));b.setSelected(selected);}
    private void renderPresets(LinearLayout library,String query,String category){library.removeAllViews();Arrays.fill(presets,null);String q=query.toLowerCase(Locale.ROOT).trim();int found=0;
        for(int i=0;i<presetTitles.length;i++){boolean speechPreset=i==1||(i>=6&&i<=13&&i!=7);if(category.equals("Speech")&&!speechPreset||category.equals("Character")&&(speechPreset||i==0))continue;if(!(presetTitles[i]+" "+presetHints[i]).toLowerCase(Locale.ROOT).contains(q))continue;final int index=i;SpannableString label=new SpannableString(presetTitles[i]+"\n"+presetHints[i]);int cut=presetTitles[i].length()+1;label.setSpan(new android.text.style.TypefaceSpan("sans-serif"),cut,label.length(),0);label.setSpan(new android.text.style.RelativeSizeSpan(0.9f),cut,label.length(),0);Button p=button("",BG);p.setText(label);p.setPadding(dp(18),dp(10),dp(18),dp(10));p.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);p.setTextSize(13);p.setMinHeight(dp(68));p.setContentDescription(presetTitles[i]+", "+presetHints[i]);presets[i]=p;fullButton(library,p);presetSurface(p,i==presetIndex);p.setOnClickListener(v->applyPreset(index));found++;}
        if(found==0)library.addView(text("No matching presets. Try another name.",13,SUB));
    }
    @Override public void onSessionChanged(SessionState.Snapshot snapshot){
        if(destroyed)return;
        active=snapshot.active;ready=snapshot.ready;isMuted=snapshot.muted;calibrating=snapshot.calibrating;liveInputId=snapshot.inputId;liveOutputId=snapshot.outputId;
        if(!active){onStopped(snapshot.reason);return;}
        refreshDevices();enabled(input,false);enabled(output,false);enabled(refresh,false);enabled(fast,false);enabled(start,!snapshot.stopping);enabled(mute,ready&&!calibrating);enabled(calibrate,ready&&!calibrating);start.setText("Stop session");icon(start,5,start.getCurrentTextColor(),false);
        if(snapshot.stopping){status.setText("Stopping session…");stage("Stopping",RouteView.CHECKING);}
        else if(ready)updateLiveState();else{status.setText("Checking audio route · muted");stage("Checking",RouteView.CHECKING);}
    }
    /** A labelled selector in a glass pill. */
    private void endpoint(LinearLayout parent,String label,Spinner spinner){
        parent.addView(eyebrow(label));
        spinner.setBackground(new Glass(palette,dp(16),dp(1)));spinner.setMinimumHeight(dp(52));spinner.setPadding(dp(6),0,dp(6),0);spinner.setPopupBackgroundDrawable(new Glass(palette,dp(16),dp(1),PAPER));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(12);parent.addView(spinner,lp);
    }
    /** A segmented-control option: 40 dp minimum, growing with the system font size. */
    private void segment(Button b){b.setMinHeight(dp(40));b.setPadding(dp(8),dp(6),dp(8),dp(6));}
    private Button link(LinearLayout parent,String label){Button l=button(label,PAPER);l.setTextSize(13);l.setTextColor(SUB);l.setMinHeight(dp(40));l.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);l.setPadding(dp(2),dp(6),dp(2),dp(6));parent.addView(l,new LinearLayout.LayoutParams(-2,-2));return l;}
    private void buildLive(LinearLayout page) {
        // One question: is my voice reaching the speaker? A state word, the route drawn as the mark, two small lines.
        sessionBadge=heading("Ready",64);sessionBadge.setLineSpacing(0,0.82f);sessionBadge.setPadding(dp(4),dp(4),0,0);sessionBadge.setIncludeFontPadding(false);sessionBadge.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);page.addView(sessionBadge);
        meter=new RouteView(this,palette);LinearLayout.LayoutParams routeSize=new LinearLayout.LayoutParams(-1,-2);routeSize.topMargin=dp(4);routeSize.bottomMargin=dp(4);page.addView(meter,routeSize);
        level=text("Microphone level  —",12,INK);level.setTypeface(Typeface.MONOSPACE);level.setPadding(dp(4),0,0,0);page.addView(level);
        route=text("Start muted. Unmute when you are ready.",13,SUB);route.setPadding(dp(4),0,0,dp(16));page.addView(route);
        LinearLayout connections=card(page);connectionCount=text("Choose your microphone and speaker",12,SUB);
        input=new Spinner(this);input.setContentDescription("Choose microphone input");
        output=new Spinner(this);output.setContentDescription("Choose speaker output");
        endpoint(connections,"Microphone",input);endpoint(connections,"Speaker",output);connections.addView(connectionCount);
        LinearLayout tools=new LinearLayout(this);tools.setBaselineAligned(false);LinearLayout.LayoutParams first=new LinearLayout.LayoutParams(0,-1,1);first.setMargins(0,dp(10),dp(5),0);LinearLayout.LayoutParams second=new LinearLayout.LayoutParams(0,-1,1);second.setMargins(dp(5),dp(10),0,0);
        refresh=button("Refresh",BG);refresh.setTextSize(13);refresh.setMinHeight(dp(46));icon(refresh,7,INK,false);tools.addView(refresh,first);refresh.setOnClickListener(v->ensurePermissions());
        Button pair=button("Pair speaker",BG);pair.setTextSize(13);pair.setMinHeight(dp(46));icon(pair,8,INK,false);tools.addView(pair,second);pair.setOnClickListener(v->openExternal(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS)));connections.addView(tools);
        link(connections,"How devices are listed").setOnClickListener(v->details("Device selection","Only connected media routes appear here. Hands-free Bluetooth microphones and phone earpieces are excluded. Same-name ports are numbered; Bluetooth media and LE Audio are different routes. Android must verify your choice before Unmute. A disconnected selection is cleared, never replaced automatically."));
        // Session: workspace, latency, gain and noise calibration in one pane
        LinearLayout tuning=card(page);tuning.addView(eyebrow("Session"));
        LinearLayout modes=new LinearLayout(this);modes.setBaselineAligned(false);modes.setPadding(dp(4),dp(4),dp(4),dp(4));modes.setBackground(new Glass(palette,-1,dp(1)));
        for(String title:new String[]{"Simple","Studio"}){Button mode=button(title,BG);mode.setTextSize(14);segment(mode);modeButtons.add(mode);modes.addView(mode,new LinearLayout.LayoutParams(0,-1,1));mode.setOnClickListener(v->{studioMode=title.equals("Studio");prefs.edit().putBoolean("studioMode",studioMode).apply();applyWorkspace();});}
        LinearLayout.LayoutParams ml=new LinearLayout.LayoutParams(-1,-2);ml.bottomMargin=dp(6);tuning.addView(modes,ml);
        fast=toggle("Low latency mode");fast.setChecked(true);tuning.addView(fast);fast.setOnCheckedChangeListener((b,on)->engine.setPreferFast(on));
        gain=new Slider(tuning,"Microphone gain",290,90,p->String.format(Locale.UK,"%.1f×",0.1f+p/100f));gain.setOnChange(()->engine.setGain(0.1f+gain.value()/100f));
        humFilter=toggle("Hum filter");humFilter.setChecked(true);tuning.addView(humFilter);
        feedbackGuard=toggle("Feedback guard");feedbackGuard.setChecked(true);tuning.addView(feedbackGuard);
        CompoundButton.OnCheckedChangeListener cleaning=(b,on)->{if(!changing)engine.setCleaning(humFilter.isChecked(),feedbackGuard.isChecked());};humFilter.setOnCheckedChangeListener(cleaning);feedbackGuard.setOnCheckedChangeListener(cleaning);
        link(tuning,"How hum and feedback are handled").setOnClickListener(v->details("Hum and feedback","Hum filter removes mains hum (50/60 Hz and its harmonics), rumble and adapter offset before your voice is processed. It does not change how speech sounds.\n\nFeedback guard listens for the steady tone a speaker makes when it starts to squeal, and removes just that tone with a narrow filter. A tone that keeps returning gets a deeper filter. If many different tones appear, the level is lowered a little.\n\nIt gives you more volume before squealing, not unlimited volume. Keep the speaker in front of you and pointed away from the microphone. A long, perfectly steady sung note can look like feedback; switch the guard off for singing."));
        audioHealth=text("Buffer diagnostics appear during a session.",12,SUB);tuning.addView(audioHealth);advancedViews.add(audioHealth);
        Button latency=link(tuning,"Understand latency");advancedViews.add(latency);latency.setOnClickListener(v->details("Latency & sound quality","Low latency mode uses a suitable native burst or approximately 5 ms blocks and requests a smaller output buffer. It trims stale capture after stalls and adapts output buffering to underruns. Trimming can skip audio during overload. If audio crackles or trimming keeps rising, stop and switch this off for 10 ms blocks. Bluetooth and hardware buffering remain additional. Diagnostics are not total measured latency. For speech, keep pitch and echo off."));
        divider(tuning);
        calibrate=button("Calibrate background noise",PALE);calibrate.setTextSize(13);fullButton(tuning,calibrate);enabled(calibrate,false);
        calibrationStatus=text("Start muted, then stay quiet for 1.5 seconds during calibration.",12,SUB);tuning.addView(calibrationStatus);
        calibrate.setOnClickListener(v->{if(ready&&!calibrating){calibrating=true;isMuted=true;engine.setMuted(true);engine.calibrate();enabled(mute,false);enabled(calibrate,false);calibrationStatus.setText("Calibrating… stay quiet for 1.5 seconds.");updateLiveState();}});
    }
    private void buildStudio(LinearLayout page) {
        pageTitle(page,"Effects","Every voice. One collection.");
        LinearLayout choices=card(page);choices.addView(eyebrow("Current sound"));presetName=heading("Natural",36);presetName.setLineSpacing(0,0.88f);choices.addView(presetName);TextView blurb=text("17 original voices for speaking and performance.",13,SUB);blurb.setPadding(0,dp(2),0,dp(12));choices.addView(blurb);
        LinearLayout filters=new LinearLayout(this);final String[] category={"All"};final String[] query={""};
        LinearLayout effectNavigation=new LinearLayout(this);effectNavigation.setBaselineAligned(false);effectNavigation.setPadding(dp(4),dp(4),dp(4),dp(4));effectNavigation.setBackground(new Glass(palette,-1,dp(1)));presetTab=button("Presets · 17",BG);tuneTab=button("Sound controls",BG);segment(presetTab);segment(tuneTab);effectNavigation.addView(presetTab,new LinearLayout.LayoutParams(0,-1,1));effectNavigation.addView(tuneTab,new LinearLayout.LayoutParams(0,-1,1));LinearLayout.LayoutParams en=new LinearLayout.LayoutParams(-1,-2);en.bottomMargin=dp(12);choices.addView(effectNavigation,en);
        presetPanel=vertical();choices.addView(presetPanel);tunePanel=vertical();page.addView(tunePanel);
        presetTab.setOnClickListener(v->showEffectPanel(false));tuneTab.setOnClickListener(v->{studioMode=true;prefs.edit().putBoolean("studioMode",true).apply();applyWorkspace();showEffectPanel(true);});
        EditText search=new EditText(this);search.setSingleLine(true);search.setTextSize(14);search.setTextColor(INK);search.setHintTextColor(SUB);search.setHint("Search voice presets");search.setPadding(dp(14),dp(8),dp(14),dp(8));search.setBackground(outline());presetPanel.addView(search,new LinearLayout.LayoutParams(-1,dp(52)));
        LinearLayout library=vertical();
        for(String group:new String[]{"All","Speech","Character"}){Button filter=button(group,BG);filter.setTextSize(13);filter.setMinHeight(dp(40));choice(filter,group.equals("All"));filters.addView(filter,new LinearLayout.LayoutParams(0,-2,1));filter.setOnClickListener(v->{category[0]=group;for(int n=0;n<filters.getChildCount();n++){Button chip=(Button)filters.getChildAt(n);choice(chip,chip==filter);}renderPresets(library,query[0],category[0]);});}
        LinearLayout.LayoutParams fl=new LinearLayout.LayoutParams(-1,-2);fl.topMargin=dp(8);presetPanel.addView(filters,fl);presetPanel.addView(library);renderPresets(library,"","All");
        search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int b,int c){query[0]=s.toString();renderPresets(library,query[0],category[0]);}public void afterTextChanged(Editable e){}});
        LinearLayout controls=card(tunePanel);advancedViews.add(controls);controls.addView(heading("Sound shaping",19));
        bypass=toggle("Voice effects");bypass.setChecked(true);controls.addView(bypass);
        pitch=new Slider(controls,"Pitch",12,6,p->String.format(Locale.UK,"≈ %+d semitones",p-6));
        tone=new Slider(controls,"Tone",12,6,p->p==6?"Balanced":(p<6?"Warm ":"Bright ")+Math.abs(p-6)+" dB");
        LinearLayout equaliser=card(tunePanel);advancedViews.add(equaliser);equaliser.addView(heading("Equaliser",19));
        bass=new Slider(equaliser,"Bass · 180 Hz",24,12,p->String.format(Locale.UK,"%+d dB",p-12));
        mid=new Slider(equaliser,"Mid · 1.5 kHz",24,12,p->String.format(Locale.UK,"%+d dB",p-12));
        treble=new Slider(equaliser,"Treble · 4 kHz",24,12,p->String.format(Locale.UK,"%+d dB",p-12));
        LinearLayout creative=card(tunePanel);advancedViews.add(creative);creativeToggle=button("Creative effects   +",PAPER);creativeToggle.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);creativeToggle.setTextSize(19);creative.addView(creativeToggle,new LinearLayout.LayoutParams(-1,-2));creativeBody=vertical();creative.addView(creativeBody);creativeExpanded(false);creativeToggle.setOnClickListener(v->creativeExpanded(creativeBody.getVisibility()!=View.VISIBLE));
        growl=new Slider(creativeBody,"Grit / growl",100,0,p->p+"%");
        metal=new Slider(creativeBody,"Metallic layers",100,0,p->p+"%");
        robot=new Slider(creativeBody,"Robot texture",100,0,p->p+"%");
        echo=new Slider(creativeBody,"Echo blend",50,0,p->p+"%");
        delay=new Slider(creativeBody,"Echo timing",500,150,p->(p+100)+" ms");
        LinearLayout care=card(tunePanel);advancedViews.add(care);care.addView(heading("Voice care",19));clarity=toggle("Reduce rumble");care.addView(clarity);
        speech=toggle("Level speech dynamics");care.addView(speech);
        divider(care);
        autoLevel=toggle("Assist quiet voices · up to +6 dB");care.addView(autoLevel);
        noise=new Slider(care,"Soft noise reduction",100,0,p->p+"%");
        deEss=new Slider(care,"Tame sharp S sounds",100,0,p->p+"%");
        Runnable change=()->{if(!changing){presetIndex=-1;updateEffects();}};
        metal.setOnChange(change);noise.setOnChange(change);deEss.setOnChange(change);autoLevel.setOnCheckedChangeListener((b,on)->change.run());pitch.setOnChange(change);tone.setOnChange(change);bass.setOnChange(change);mid.setOnChange(change);treble.setOnChange(change);growl.setOnChange(change);robot.setOnChange(change);echo.setOnChange(change);delay.setOnChange(change);
        bypass.setOnCheckedChangeListener((b,on)->{if(!changing)updateEffects();});clarity.setOnCheckedChangeListener((b,on)->change.run());speech.setOnCheckedChangeListener((b,on)->change.run());
        fxSummary=text("Natural voice • effects add no intentional delay",12,SUB);care.addView(fxSummary);
        Button reset=button("Reset to natural voice",PALE);fullButton(care,reset);reset.setOnClickListener(v->applyPreset(0));
        tunePanel.addView(text("Lecture keeps your natural pitch, removes rumble and gently levels louder speech. Vigilante is a Batman-inspired creative effect, not an exact character or actor voice. Synthetic Overlord adds an Ultron-inspired mechanical texture to your own voice; it is not an exact actor voice. Pitch is an approximate creative effect. The limiter reduces digital clipping; Feedback guard on the Live screen handles squealing.",12,SUB));showEffectPanel(false);
    }
    private void buildSpeakers(LinearLayout page) {
        pageTitle(page,"Speakers","Your favourite speaker. Any brand.");
        LinearLayout intro=card(page);intro.addView(heading("Connect your sound",19));
        intro.addView(text("Pair in Android settings, enable media audio, then choose the connected speaker on Live. MicBridge works by connection type, not by brand.",14,SUB));
        intro.addView(text("This guide lists examples from manufacturer pages. It is not an exhaustive market list or a list of device-tested models. Malaysian stock and availability vary.",12,SUB));
        LinearLayout generic=card(page);generic.addView(heading("Generic Bluetooth speaker",19));generic.addView(text("No brand name needed. Pair in Android Bluetooth settings, enable Media audio, then select the speaker on Live. Labels such as BT Speaker, Wireless Speaker or a model code are normal. Listing it here does not add a driver; Android must expose a working audio output.",13,SUB));
        Button genericHelp=button("Open Bluetooth settings",PALE);fullButton(generic,genericHelp);genericHelp.setOnClickListener(v->openExternal(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS)));
        EditText search=new EditText(this);search.setSingleLine(true);search.setTextSize(15);search.setTextColor(INK);search.setHintTextColor(SUB);search.setHint("Search brand or model");search.setPadding(dp(16),dp(10),dp(16),dp(10));search.setBackground(outline());page.addView(search,new LinearLayout.LayoutParams(-1,dp(52)));
        catalogCards=vertical();LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(14);page.addView(catalogCards,lp);renderCatalog("");
        search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int b,int c){renderCatalog(s.toString());}public void afterTextChanged(Editable e){}});
        page.addView(text("Other brands are welcome if Android exposes a Bluetooth media route. Wi-Fi-only speakers and proprietary wireless dongles need a separate audio connection. Speaker stereo/party linking is managed by the manufacturer.",12,SUB));
    }
    private void renderCatalog(String query) {
        catalogCards.removeAllViews();int found=0;String q=query.toLowerCase(Locale.ROOT).trim();
        for(String[] item:SpeakerCatalog.BRANDS) {
            if(!(item[0]+" "+item[1]).toLowerCase(Locale.ROOT).contains(q))continue;found++;
            LinearLayout c=card(catalogCards);c.addView(heading(item[0],19));c.addView(text(item[1],13,SUB));c.addView(text("Bluetooth media • hardware testing required",11,TEAL));
            Button help=button("Connection guide",BG);fullButton(c,help);
            help.setOnClickListener(v->new AlertDialog.Builder(this).setTitle(item[0]+" connection")
                .setMessage("1. Put the speaker into Bluetooth pairing mode.\n2. Pair it in Android settings and enable media audio.\n3. Return to MicBridge, refresh and select it on Live.\n\nFor devices showing both normal and LE names, use the normal media-audio entry. Bluetooth Low Energy control alone is not LE Audio playback.\n\nYour session can continue in the background. Use the notification to mute or stop it.")
                .setPositiveButton("Manufacturer page",(d,w)->openExternal(new Intent(Intent.ACTION_VIEW,Uri.parse(item[2])))).setNegativeButton("Close",null).show());
        }
        if(found==0)catalogCards.addView(text("No examples found. You can still connect an unlisted Bluetooth media speaker.",14,SUB));
    }
    private void buildAbout(LinearLayout page){
        pageTitle(page,"About MicBridge","An independent voice studio. Made with care.");page.addView(text("Version 1.0.0 · Android 8+",12,SUB));
        LinearLayout guide=card(page);guide.addView(heading("Made for speaking",19));guide.addView(text("Keep the speaker away from the microphone and begin at low volume. Start your session on Live, then lock the screen. Use the notification to mute or stop. No audio is saved.",14,SUB));
        Button lectureButton=button("Use Lecture preset",PALE);fullButton(guide,lectureButton);lectureButton.setOnClickListener(v->{applyPreset(6);showPage(1);});
        LinearLayout creator=card(page);creator.addView(heading("Created by",16));creator.addView(heading(AppInfo.CREATOR,22));creator.addView(text("An independent project to make live speech amplification and creative voice tools more accessible. Built for lectures, presentations and everyday voice experiments.",14,SUB));
        LinearLayout support=card(page);support.addView(heading("Support the project",20));support.addView(text("Visit my GitHub to follow development. You can support the project on Ko-fi, or email me personally. Support is voluntary; Ko-fi opens in your browser.",14,SUB));
        Button kofi=button("Support on Ko-fi",TEAL);fullButton(support,kofi);kofi.setOnClickListener(v->openExternal(new Intent(Intent.ACTION_VIEW,Uri.parse(AppInfo.KOFI))));
        Button github=button("Visit my GitHub",PALE);fullButton(support,github);github.setOnClickListener(v->openExternal(new Intent(Intent.ACTION_VIEW,Uri.parse(AppInfo.GITHUB))));
        Button project=button("Project repository",PALE);fullButton(support,project);project.setOnClickListener(v->openExternal(new Intent(Intent.ACTION_VIEW,Uri.parse(AppInfo.REPOSITORY))));support.addView(text("The repository is public. Browse the source and download the app without signing in.",12,SUB));
        support.addView(text(AppInfo.EMAIL,14,TEAL));Button donate=button("Email about a donation",PALE);fullButton(support,donate);donate.setOnClickListener(v->emailCreator("MicBridge — project support"));
        LinearLayout collaborate=card(page);collaborate.addView(heading("Open for collaboration",20));collaborate.addView(text("Android developers, audio engineers, designers and testers are welcome. Share your ideas, hardware test results or a proposal by email.",14,SUB));Button contact=button("Discuss a collaboration",PALE);fullButton(collaborate,contact);contact.setOnClickListener(v->emailCreator("MicBridge — collaboration enquiry"));
        LinearLayout testing=card(page);testing.addView(heading("Help test MicBridge",20));testing.addView(text("Try your Android-compatible microphone and speaker, whatever the brand. Built-in, wired and USB microphones, including compatible wireless receivers, are welcome. Share your experience, delay, sound quality, bugs and feature requests with me.",14,SUB));testing.addView(text(AppInfo.EMAIL,14,TEAL));Button feedback=button("Email feedback or a request",TEAL);fullButton(testing,feedback);feedback.setOnClickListener(v->emailFeedback());
        LinearLayout privacy=card(page);privacy.addView(heading("Privacy and practical limits",18));privacy.addView(text("Processing stays on your phone. No recordings, cloud upload, advertising or analytics. Allow notifications for lock-screen Mute/Stop controls. An ongoing microphone notification keeps you in control while the screen is locked or another app is open. Stop ends the session; calls, selected-device loss and dismissing the app also stop it. No donation is collected inside MicBridge.",13,SUB));privacy.addView(text("USB and wired mic compatibility depends on Android and the adapter. Bluetooth adds buffering. Voice care and Feedback guard are best-effort processing, not studio restoration or a guarantee of identical sound across microphones and rooms.",12,SUB));
    }
    private void openExternal(Intent intent){try{startActivity(intent);}catch(ActivityNotFoundException error){Toast.makeText(this,"No app available to open this link",Toast.LENGTH_LONG).show();}}
    private void emailCreator(String subject){
        try{startActivity(new Intent(Intent.ACTION_SENDTO,Uri.parse("mailto:"+AppInfo.EMAIL+"?subject="+Uri.encode(subject))));}
        catch(ActivityNotFoundException error){android.content.ClipboardManager clipboard=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);clipboard.setPrimaryClip(ClipData.newPlainText("MicBridge creator email",AppInfo.EMAIL));Toast.makeText(this,"Email address copied: "+AppInfo.EMAIL,Toast.LENGTH_LONG).show();}
    }
    private void emailFeedback(){
        String body="MicBridge 1.0.0 feedback\n\nPhone and Android version: \nMicrophone and adapter: \nSpeaker and connection type: \nFast or Balanced mode: \nPreset and gain: \nDelay and sound quality: \nSession length and stability: \nUnderruns / capture backlog trimmed: \nMy experience, bugs or feature requests: \n";
        try{startActivity(new Intent(Intent.ACTION_SENDTO,Uri.parse("mailto:"+AppInfo.EMAIL+"?subject="+Uri.encode("MicBridge — feedback and requests")+"&body="+Uri.encode(body))));}
        catch(ActivityNotFoundException error){emailCreator("MicBridge — feedback and requests");}
    }
    private void showPage(int index) {prefs.edit().putInt("page",index).apply();if(selectedPage>=0)pageScroll[selectedPage]=scroll.getScrollY();selectedPage=index;for(int i=0;i<4;i++){pages[i].setVisibility(i==index?View.VISIBLE:View.GONE);choice(tabs[i],i==index);}scroll.post(()->{if(selectedPage==index)scroll.scrollTo(0,pageScroll[index]);});}
    private final class Slider {
        final SeekBar bar;final TextView label;final String title;final Formatter formatter;Runnable callback;
        Slider(LinearLayout parent,String title,int max,int value,Formatter f) {
            this.title=title;formatter=f;label=text("",14,INK);label.setPadding(0,dp(16),0,dp(4));parent.addView(label);
            bar=new SeekBar(MainActivity.this);bar.setMax(max);bar.setProgress(value);bar.setProgressTintList(ColorStateList.valueOf(TEAL));bar.setThumbTintList(ColorStateList.valueOf(TEAL));bar.setProgressBackgroundTintList(ColorStateList.valueOf(palette.border));bar.setContentDescription(title);parent.addView(bar,new LinearLayout.LayoutParams(-1,dp(48)));update();
            bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar s,int p,boolean user){update();if(callback!=null)callback.run();}public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}});
        }
        void update(){label.setText(title+"  ·  "+formatter.format(bar.getProgress()));bar.setContentDescription(title+", "+formatter.format(bar.getProgress()));}
        int value(){return bar.getProgress();}void value(int v){bar.setProgress(v);}void setOnChange(Runnable r){callback=r;}
    }
    private interface Formatter {String format(int p);}
    private void applyPreset(int index) {
        EffectSettings fx=VoicePresets.get(index);changing=true;presetIndex=index;bypass.setChecked(true);clarity.setChecked(fx.clarity);speech.setChecked(fx.speech);autoLevel.setChecked(fx.autoLevel);
        pitch.value(Math.round(fx.pitch)+6);tone.value(Math.round(fx.tone)+6);bass.value(Math.round(fx.bass)+12);mid.value(Math.round(fx.mid)+12);treble.value(Math.round(fx.treble)+12);
        metal.value(Math.round(fx.metal*100));growl.value(Math.round(fx.growl*100));robot.value(Math.round(fx.robot*100));echo.value(Math.round(fx.echo*100));delay.value(fx.echoMillis-100);noise.value(Math.round(fx.noise*100));deEss.value(Math.round(fx.deEss*100));changing=false;updateEffects();creativeExpanded(fx.pitch!=0||fx.growl>0||fx.robot>0||fx.echo>0||fx.metal>0);
    }
    private void updateEffects() {
        engine.setEffects(new EffectSettings(bypass.isChecked(),clarity.isChecked(),pitch.value()-6,tone.value()-6,bass.value()-12,mid.value()-12,treble.value()-12,growl.value()/100f,speech.isChecked(),robot.value()/100f,echo.value()/100f,delay.value()+100,noise.value()/100f,deEss.value()/100f,autoLevel.isChecked(),metal.value()/100f));
        for(Slider control:new Slider[]{pitch,tone,bass,mid,treble,growl,robot,echo,delay,noise,deEss,metal}){enabled(control.bar,bypass.isChecked());control.label.setAlpha(bypass.isChecked()?1f:0.5f);}
        enabled(clarity,bypass.isChecked());enabled(speech,bypass.isChecked());enabled(autoLevel,bypass.isChecked());
        String title=presetIndex>=0?presetTitles[presetIndex]:"Custom voice";presetName.setText(title);
        for(int i=0;i<presetTitles.length;i++){if(presets[i]!=null){presetSurface(presets[i],i==presetIndex);presets[i].setTextColor(i==presetIndex?BG:INK);presets[i].setSelected(i==presetIndex);}}
        fxSummary.setText(!bypass.isChecked()?"Effects bypassed • natural voice":pitch.value()!=6?"Pitch shifting adds a short processing delay":echo.value()>0?"Echo timing changes repeat spacing, not Bluetooth delay":"Voice controls update during your session");
    }
    private void restoreSettings() {
        changing=true;presetIndex=prefs.getInt("preset",6);if(presetIndex>=presetTitles.length||presetIndex < -1)presetIndex=6;
        EffectSettings defaults=VoicePresets.get(presetIndex);noise.value(prefs.getInt("noise",Math.round(defaults.noise*100)));deEss.value(prefs.getInt("deEss",Math.round(defaults.deEss*100)));autoLevel.setChecked(prefs.getBoolean("autoLevel",defaults.autoLevel));humFilter.setChecked(prefs.getBoolean("hum",true));feedbackGuard.setChecked(prefs.getBoolean("guard",true));engine.setCleaning(humFilter.isChecked(),feedbackGuard.isChecked());fast.setChecked(prefs.getBoolean("fast",true));engine.setPreferFast(fast.isChecked());
        metal.value(prefs.getInt("metal",Math.round(defaults.metal*100)));gain.value(prefs.getInt("gain",90));pitch.value(prefs.getInt("pitch",6));tone.value(prefs.getInt("tone",6));bass.value(prefs.getInt("bass",12));mid.value(prefs.getInt("mid",12));treble.value(prefs.getInt("treble",12));growl.value(prefs.getInt("growl",0));speech.setChecked(prefs.getBoolean("speech",false));robot.value(prefs.getInt("robot",0));echo.value(prefs.getInt("echo",0));delay.value(prefs.getInt("delay",150));bypass.setChecked(prefs.getBoolean("fx",true));clarity.setChecked(prefs.getBoolean("clarity",false));changing=false;updateEffects();engine.setGain(0.1f+gain.value()/100f);if(!prefs.contains("preset"))applyPreset(6);else creativeExpanded(growl.value()>0||robot.value()>0||echo.value()>0||metal.value()>0);
    }
    private void saveSettings() {
        prefs.edit().putInt("metal",metal.value()).putInt("noise",noise.value()).putInt("deEss",deEss.value()).putBoolean("autoLevel",autoLevel.isChecked()).putBoolean("fast",fast.isChecked()).putBoolean("hum",humFilter.isChecked()).putBoolean("guard",feedbackGuard.isChecked()).putInt("preset",presetIndex).putInt("gain",gain.value()).putInt("pitch",pitch.value()).putInt("tone",tone.value()).putInt("bass",bass.value()).putInt("mid",mid.value()).putInt("treble",treble.value()).putInt("growl",growl.value()).putBoolean("speech",speech.isChecked()).putInt("robot",robot.value()).putInt("echo",echo.value()).putInt("delay",delay.value()).putBoolean("fx",bypass.isChecked()).putBoolean("clarity",clarity.isChecked()).apply();
    }
    private boolean hasPermissions(){return checkSelfPermission(Manifest.permission.RECORD_AUDIO)==PackageManager.PERMISSION_GRANTED&&(Build.VERSION.SDK_INT<31||checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)==PackageManager.PERMISSION_GRANTED);}
    private void ensurePermissions(){List<String> p=new ArrayList<>();if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED)p.add(Manifest.permission.RECORD_AUDIO);if(Build.VERSION.SDK_INT>=31&&checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)!=PackageManager.PERMISSION_GRANTED)p.add(Manifest.permission.BLUETOOTH_CONNECT);if(Build.VERSION.SDK_INT>=33&&!prefs.getBoolean("notificationsAsked",false)&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED){p.add(Manifest.permission.POST_NOTIFICATIONS);prefs.edit().putBoolean("notificationsAsked",true).apply();}if(!p.isEmpty())requestPermissions(p.toArray(new String[0]),1);else refreshDevices();}
    @Override public void onRequestPermissionsResult(int code,String[] p,int[] g){super.onRequestPermissionsResult(code,p,g);if(hasPermissions())refreshDevices();else{status.setText("Allow Microphone and Nearby devices in app permissions, then Refresh.");enabled(start,false);}}
    private int selectedId(Spinner spinner){Object item=spinner.getSelectedItem();return item instanceof DeviceChoices.Row?((DeviceChoices.Row)item).id:-1;}
    private void selectionChanged(){if(!refreshingDevices&&!active)enabled(start,inputs.containsKey(selectedId(input))&&outputs.containsKey(selectedId(output)));}
    private void refreshDevices(){
        if(destroyed)return;
        int oldIn=active?liveInputId:selectedId(input),oldOut=active?liveOutputId:selectedId(output);
        Map<Integer,AudioDeviceInfo> newInputs=new HashMap<>(),newOutputs=new HashMap<>();
        List<DeviceChoices.Row> inRows=new ArrayList<>(),outRows=new ArrayList<>();
        try{
            if(!hasPermissions())throw new SecurityException();
            // One snapshot for both directions; repeated IDs cannot create duplicate rows.
            for(AudioDeviceInfo device:audio.getDevices(AudioManager.GET_DEVICES_ALL)){
                String type=connection(device);if(type==null)continue;
                boolean builtIn=device.getType()==AudioDeviceInfo.TYPE_BUILTIN_MIC||device.getType()==AudioDeviceInfo.TYPE_BUILTIN_SPEAKER;
                DeviceChoices.Row row=new DeviceChoices.Row(device.getId(),AudioEngine.deviceName(device),type,builtIn);
                if(device.isSource()&&inputType(device)&&!newInputs.containsKey(device.getId())){newInputs.put(device.getId(),device);inRows.add(row);}
                if(device.isSink()&&outputType(device)&&!newOutputs.containsKey(device.getId())){newOutputs.put(device.getId(),device);outRows.add(row);}
            }
        }catch(SecurityException error){newInputs.clear();newOutputs.clear();inRows.clear();outRows.clear();status.setText("Allow Microphone and Nearby devices, then Refresh.");}
        refreshingDevices=true;
        inputs=Collections.unmodifiableMap(newInputs);outputs=Collections.unmodifiableMap(newOutputs);
        populate(input,DeviceChoices.build(inRows,inRows.isEmpty()?"No microphone detected":"Choose microphone"),oldIn);
        populate(output,DeviceChoices.build(outRows,outRows.isEmpty()?"No speaker detected":"Choose speaker"),oldOut);
        refreshingDevices=false;selectionChanged();
        connectionCount.setText(inputs.size()+" microphone route(s) · "+outputs.size()+" speaker route(s)");
        if((oldIn>=0&&!inputs.containsKey(oldIn))||(oldOut>=0&&!outputs.containsKey(oldOut)))status.setText("Selected device disconnected. Choose an available microphone and speaker.");
    }
    private boolean inputType(AudioDeviceInfo d){int t=d.getType();return t==AudioDeviceInfo.TYPE_BUILTIN_MIC||t==AudioDeviceInfo.TYPE_WIRED_HEADSET||t==AudioDeviceInfo.TYPE_USB_DEVICE||t==AudioDeviceInfo.TYPE_USB_HEADSET||t==AudioDeviceInfo.TYPE_USB_ACCESSORY||t==AudioDeviceInfo.TYPE_LINE_ANALOG||t==AudioDeviceInfo.TYPE_LINE_DIGITAL;}
    private boolean outputType(AudioDeviceInfo d){return d.getType()!=AudioDeviceInfo.TYPE_BUILTIN_MIC;}
    private String connection(AudioDeviceInfo d){
        switch(d.getType()){
            case AudioDeviceInfo.TYPE_BUILTIN_MIC:case AudioDeviceInfo.TYPE_BUILTIN_SPEAKER:return "Built-in";
            case AudioDeviceInfo.TYPE_USB_DEVICE:case AudioDeviceInfo.TYPE_USB_HEADSET:case AudioDeviceInfo.TYPE_USB_ACCESSORY:return "USB audio";
            case AudioDeviceInfo.TYPE_WIRED_HEADSET:case AudioDeviceInfo.TYPE_WIRED_HEADPHONES:return "Wired audio";
            case AudioDeviceInfo.TYPE_BLUETOOTH_A2DP:return "Bluetooth media";
            case AudioDeviceInfo.TYPE_BLE_HEADSET:case AudioDeviceInfo.TYPE_BLE_SPEAKER:case AudioDeviceInfo.TYPE_BLE_BROADCAST:return "LE Audio";
            case AudioDeviceInfo.TYPE_HEARING_AID:return "Hearing aid audio";
            case AudioDeviceInfo.TYPE_LINE_ANALOG:case AudioDeviceInfo.TYPE_LINE_DIGITAL:return "Line audio";
            case AudioDeviceInfo.TYPE_HDMI:case AudioDeviceInfo.TYPE_HDMI_ARC:case AudioDeviceInfo.TYPE_HDMI_EARC:return "HDMI audio";
            case AudioDeviceInfo.TYPE_DOCK:return "Dock audio";
            default:return null; // virtual buses, telephony, safe-speaker aliases and unknown routes
        }
    }
    private void populate(Spinner spinner,List<DeviceChoices.Row> rows,int previous){
        ArrayAdapter<DeviceChoices.Row> adapter=new ArrayAdapter<DeviceChoices.Row>(this,android.R.layout.simple_spinner_item,rows){
            private View style(View view,boolean selected){TextView label=(TextView)view;label.setSingleLine(false);label.setMaxLines(4);label.setTextSize(14);label.setMinHeight(dp(52));label.setGravity(Gravity.CENTER_VERTICAL);label.setPadding(dp(14),dp(8),dp(14),dp(8));label.setTextColor(INK);if(!selected)label.setBackgroundColor(Color.TRANSPARENT);StudioIcon chevron=new StudioIcon(9,SUB);chevron.setBounds(0,0,dp(14),dp(14));label.setCompoundDrawablePadding(dp(8));label.setCompoundDrawables(null,null,selected?chevron:null,null);return view;}
            @Override public View getView(int position,View convert,ViewGroup parent){return style(super.getView(position,convert,parent),true);}
            @Override public View getDropDownView(int position,View convert,ViewGroup parent){return style(super.getDropDownView(position,convert,parent),false);}
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);spinner.setAdapter(adapter);spinner.setSelection(DeviceChoices.position(rows,previous));
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){public void onItemSelected(AdapterView<?> parent,View view,int position,long id){selectionChanged();}public void onNothingSelected(AdapterView<?> parent){selectionChanged();}});
    }
    private void startAudio(){
        if(!hasPermissions()){ensurePermissions();return;}refreshDevices();
        AudioDeviceInfo selectedInput=inputs.get(selectedId(input)),selectedOutput=outputs.get(selectedId(output));
        if(selectedInput==null||selectedOutput==null){status.setText("Choose an available microphone and speaker first.");return;}
        if(!engine.isConnected()){status.setText("Preparing audio controls. Please retry in a moment.");return;}
        active=true;ready=false;isMuted=true;liveInputId=selectedInput.getId();liveOutputId=selectedOutput.getId();enabled(input,false);enabled(output,false);enabled(refresh,false);enabled(fast,false);start.setText("Stop session");icon(start,5,start.getCurrentTextColor(),false);stage("Checking",RouteView.CHECKING);enabled(mute,false);mute.setText("Unmute");status.setText("Checking your audio route • muted");route.setText("Waiting for microphone and speaker…");if(!engine.start(selectedInput,selectedOutput))onStopped("Audio controls are reconnecting. Please retry.");
    }
    private void toggleMute(){
        if(!ready||calibrating)return;
        AudioDeviceInfo selectedOutput=outputs.get(liveOutputId);
        if(isMuted&&selectedOutput!=null&&selectedOutput.getType()==AudioDeviceInfo.TYPE_BUILTIN_SPEAKER) {
            new AlertDialog.Builder(this).setTitle("Phone speaker feedback")
                .setMessage("The phone speaker is close to the microphone and may squeal. Start at very low volume; Feedback guard helps but cannot fully prevent it. A separate speaker works better for lectures.")
                .setPositiveButton("Unmute",(d,w)->{if(ready&&!calibrating&&engine.isRunning()){isMuted=false;engine.setMuted(false);updateLiveState();}}).setNegativeButton("Stay muted",null).show();
        }else{isMuted=!isMuted;engine.setMuted(isMuted);updateLiveState();}
    }
    private void stopAudio(String reason){ready=false;enabled(mute,false);enabled(calibrate,false);enabled(start,false);status.setText("Stopping session…");engine.stop(reason);}
    private void updateLiveState(){mute.setText(isMuted?"Unmute":"Mute now");surface(mute,isMuted?PALE:palette.warning,16);mute.setTextColor(palette.buttonText(isMuted?PALE:palette.warning));icon(mute,6,mute.getCurrentTextColor(),false);stage(calibrating?"Calibrating":isMuted?"Muted":"Live",calibrating?RouteView.CALIBRATING:isMuted?RouteView.MUTED:RouteView.LIVE);status.setText(calibrating?"Calibrating • stay quiet":isMuted?"Ready • muted · microphone listening":"Live • voice to speaker");}
    @Override public void onReady(String actual){if(destroyed||!active||!engine.isRunning())return;ready=true;route.setText(actual);enabled(calibrate,!calibrating);enabled(mute,!calibrating);updateLiveState();}
    @Override public void onMeter(float peak){if(destroyed||!active)return;meter.push(peak);float db=peak>0?(float)(20*Math.log10(peak)):-60;level.setText(String.format(Locale.UK,"Microphone peak  %.0f dBFS%s",Math.max(-60,db),peak>0.98f?" · input clipping":""));}
    @Override public void onStopped(String reason){
        active=false;ready=false;calibrating=false;isMuted=true;if(destroyed)return;enabled(calibrate,false);enabled(fast,true);audioHealth.setText("Buffer diagnostics appear during a session.");calibrationStatus.setText("Start a muted session to calibrate background noise.");
        status.setText(reason);route.setText("Start muted. Unmute when you are ready.");meter.clear();level.setText("Microphone level  —");start.setText("Start session");icon(start,4,start.getCurrentTextColor(),false);stage("Ready",RouteView.IDLE);mute.setText("Unmute");enabled(mute,false);surface(mute,PALE,16);mute.setTextColor(palette.buttonText(PALE));icon(mute,6,mute.getCurrentTextColor(),false);enabled(input,true);enabled(output,true);enabled(refresh,true);refreshDevices();
    }
    @Override public void onAudioHealth(String details){if(!destroyed&&active)audioHealth.setText(details);}
    @Override public void onCalibration(float noiseRms){if(destroyed||!ready)return;calibrating=false;enabled(calibrate,true);enabled(mute,true);float db=20*(float)Math.log10(Math.max(0.000001f,noiseRms));updateLiveState();calibrationStatus.setText(String.format(Locale.UK,"Background measured: %.0f dBFS. %s",db,noiseRms>0.025f?"That was loud. Stay quiet and retry; noise reduction cannot remove speech or heavy room noise.":"Voice care adjusted for this session. You remain muted."));}
    @Override protected void onStart(){super.onStart();engine.connect();}
    @Override protected void onResume(){super.onResume();if(audio!=null)refreshDevices();}
    @Override protected void onStop(){saveSettings();engine.hide();super.onStop();}
    @Override protected void onDestroy(){destroyed=true;handler.removeCallbacks(deviceRefresh);engine.close();audio.unregisterAudioDeviceCallback(devices);super.onDestroy();}
}
