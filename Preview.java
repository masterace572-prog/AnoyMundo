package com.anoyhax.preview;
import android.app.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.content.*;
import android.content.res.*;
import java.io.*;
import static android.view.Gravity.*;

public class Preview extends Activity {
 static final int W=-2,F=-1,WHITE=0xfff6f6f8,GREY=0xffb2b2bc,GOLD=0xffffb016,GREEN=0xff59df92,BLACK=0xff101012;
 int page,bg; boolean showKey=false; float scale; SharedPreferences prefs; Typeface[] faces; LinearLayout body; ScrollView scroll;
 String[] sizes={"Default","Large","Larger"};
 Handler main=new Handler(Looper.getMainLooper());
 int dp(int a){return Math.round(getResources().getDisplayMetrics().density*a);}
 public void onCreate(Bundle state){
  super.onCreate(state);
  prefs=getSharedPreferences("display",0);
  faces=new Typeface[]{getResources().getFont(R.font.inter_regular),getResources().getFont(R.font.inter_medium),getResources().getFont(R.font.inter_semibold)};
  screen(state==null?0:state.getInt("page"));
 }
 protected void onSaveInstanceState(Bundle out){super.onSaveInstanceState(out);out.putInt("page",page);}
 protected void onDestroy(){main.removeCallbacksAndMessages(null);super.onDestroy();}
 public void onBackPressed(){if(page>1)screen(page-1);else finish();}
 void screen(int next){
  page=next;main.removeCallbacksAndMessages(null);
  bg=prefs.getBoolean("black",false)?Color.BLACK:0xff09090b;
  scale=1f+prefs.getInt("size",0)*.1f;
  getWindow().setNavigationBarColor(bg);getWindow().setStatusBarColor(bg);
  FrameLayout frame=new FrameLayout(this);frame.setBackgroundColor(bg);
  frame.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());return i;});
  scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setVerticalScrollBarEnabled(false);
  frame.addView(scroll,new FrameLayout.LayoutParams(Math.min(dp(520),getResources().getDisplayMetrics().widthPixels),F,CENTER_HORIZONTAL));
  body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);body.setPadding(dp(24),dp(20),dp(24),dp(18));
  scroll.addView(body,new ScrollView.LayoutParams(F,W));
  if(next==0)splash();else if(next==1)login();else if(next==2)home();else settings();
  setContentView(frame);frame.requestApplyInsets();frame.setAlpha(.25f);frame.animate().alpha(1f).setDuration(175).start();
 }
 GradientDrawable shape(int color,int radius,int border){
  GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));if(border!=0)d.setStroke(Math.max(1,dp(1)),border);return d;
 }
 <T extends View> T add(LinearLayout p,T v,int w,int h,float weight){
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(w>0?dp(w):w,h>0?dp(h):h,weight);p.addView(v,lp);return v;
 }
 LinearLayout row(LinearLayout p){LinearLayout r=add(p,new LinearLayout(this),F,W,0);r.setGravity(CENTER_VERTICAL);return r;}
 LinearLayout col(LinearLayout p){LinearLayout r=add(p,new LinearLayout(this),F,W,0);r.setOrientation(LinearLayout.VERTICAL);return r;}
 void pad(View v,int x,int y){v.setPadding(dp(x),dp(y),dp(x),dp(y));}
 void gap(LinearLayout p,int n){boolean vert=p.getOrientation()==LinearLayout.VERTICAL;add(p,new Space(this),vert?1:n,vert?n:1,0);}
 void grow(LinearLayout p){boolean vert=p.getOrientation()==LinearLayout.VERTICAL;add(p,new Space(this),vert?1:0,vert?0:1,1);}
 void flex(View v){LinearLayout.LayoutParams lp=(LinearLayout.LayoutParams)v.getLayoutParams();lp.width=0;lp.weight=1;}
 TextView txt(LinearLayout p,String s,int sp,int weight,int color){
  TextView t=add(p,new TextView(this),W,W,0);t.setText(s);t.setTextColor(color);t.setTextSize(sp*scale);t.setTypeface(faces[weight]);t.setIncludeFontPadding(false);t.setGravity(CENTER_VERTICAL);t.setLetterSpacing(sp>=20?-.025f:-.01f);return t;
 }
 TextView mid(LinearLayout p,String s,int sp,int weight,int c){TextView t=txt(p,s,sp,weight,c);t.setGravity(CENTER);t.getLayoutParams().width=F;return t;}
 ImageView icon(LinearLayout p,int res,int size,int color){
  ImageView i=add(p,new ImageView(this),size,size,0);i.setImageResource(res);if(color!=0)i.setColorFilter(color);return i;
 }
 void center(View v){((LinearLayout.LayoutParams)v.getLayoutParams()).gravity=CENTER_HORIZONTAL;}
 void tap(View v,Runnable r){v.setFocusable(true);v.setOnClickListener(x->{if(prefs.getBoolean("vibrate",true))x.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);r.run();});}
 void action(View v,String desc,Runnable r){v.setContentDescription(desc);tap(v,r);}
 void line(LinearLayout p){View l=add(p,new View(this),F,1,0);l.setBackgroundColor(0xff2a2a30);}
 void msg(String title,String text){new AlertDialog.Builder(this).setTitle(title).setMessage(text).setPositiveButton("OK",null).show();}
 void pill(LinearLayout p,String s,int color,int fill){TextView t=txt(p,s,13,2,color);t.setBackground(shape(fill,20,0));pad(t,11,6);}
 void head(boolean gear){
  LinearLayout h=row(body);icon(h,R.drawable.v3_logo,52,0);gap(h,10);LinearLayout b=col(h);flex(b);
  txt(b,"ANOY",24,2,WHITE).setLetterSpacing(.04f);gap(b,2);txt(b,"HAX",12,2,GOLD).setLetterSpacing(.5f);
  if(gear){ImageView g=icon(h,R.drawable.ic_settings,48,WHITE);pad(g,12,12);action(g,"Settings",()->screen(3));}
 }
 void footer(boolean version){
  gap(body,25);grow(body);ImageView m=icon(body,R.drawable.v3_logo,110,0);center(m);m.setAlpha(.085f);
  gap(body,version?26:45);if(version)mid(body,"v4.5.0",12,0,GREY);
 }
 void splash(){
  grow(body);ImageView mark=icon(body,R.drawable.v3_logo,112,0);center(mark);
  gap(body,10);mid(body,"ANOY",35,2,WHITE).setLetterSpacing(.055f);gap(body,6);mid(body,"HAX",16,2,GOLD).setLetterSpacing(.5f);
  grow(body);mid(body,"v4.5.0",12,0,GREY);
  main.postDelayed(()->screen(1),1500);
 }
 LinearLayout button(LinearLayout p,String label,Runnable run){
  LinearLayout r=row(p);r.setMinimumHeight(dp(52));r.setGravity(CENTER);r.setBackground(shape(WHITE,14,0));pad(r,12,10);
  if(label.equals("Launch")){icon(r,R.drawable.ic_play,20,BLACK);gap(r,8);}
  txt(r,label,17,2,BLACK);action(r,label,run);return r;
 }
 void login(){
  head(false);gap(body,64);txt(body,"Sign in",32,2,WHITE);gap(body,9);txt(body,"Offline preview · Demo key included",15,0,GREY);gap(body,30);
  LinearLayout f=row(body);LinearLayout field=row(f);flex(field);field.setBackgroundResource(R.drawable.v3_field);field.setMinimumHeight(dp(56));gap(field,16);
  showKey=false;TextView demo=txt(field,"•••• •••• ••••",15,1,WHITE);flex(demo);
  ImageView eye=icon(field,R.drawable.ic_eye,48,GREY);pad(eye,13,13);
  action(eye,"Show demo key",()->{showKey=!showKey;demo.setText(showKey?"ANOY-DEMO-450":"•••• •••• ••••");eye.setImageResource(showKey?R.drawable.ic_eye_off:R.drawable.ic_eye);eye.setContentDescription(showKey?"Hide demo key":"Show demo key");});
  gap(f,10);ImageView copy=icon(f,R.drawable.ic_clipboard,56,WHITE);copy.setBackgroundResource(R.drawable.v3_field);pad(copy,17,17);
  action(copy,"Demo key information",()->msg("Demo licence","This preview uses a built-in sample. It never reads the clipboard or requests a real key."));
  gap(body,16);button(body,"Continue",()->screen(2));gap(body,39);
  LinearLayout sep=row(body);View a=add(sep,new View(this),0,1,1);a.setBackgroundColor(0xff2b2b30);gap(sep,14);txt(sep,"Don’t have a licence?",13,0,GREY);gap(sep,14);add(sep,new View(this),0,1,1).setBackgroundColor(0xff2b2b30);
  gap(body,7);LinearLayout tg=row(body);tg.setGravity(CENTER);tg.setMinimumHeight(dp(48));icon(tg,R.drawable.v3_telegram,22,0);gap(tg,8);txt(tg,"Buy licence on Telegram",15,2,WHITE);
  tap(tg,()->msg("Offline preview","Purchases and Telegram links are disabled in this preview."));footer(true);
 }
 void home(){
  head(true);gap(body,32);LinearLayout top=row(body);icon(top,R.drawable.v3_crown,20,0);gap(top,10);flex(txt(top,"Licence active",16,2,WHITE));pill(top,"12d 04h",GOLD,0xff241d10);
  gap(body,15);line(body);gap(body,15);LinearLayout server=row(body);icon(server,R.drawable.v4_server,20,0);gap(server,10);flex(txt(server,"Server status",15,1,0xffdddde3));pill(server,"Safe",GREEN,0xff10271f);
  gap(body,30);LinearLayout card=col(body);card.setBackground(shape(0xff161619,22,0xff27272b));pad(card,20,20);
  LinearLayout game=row(card);ImageView art=icon(game,R.drawable.ic_game_bgmi,64,0);art.setScaleType(ImageView.ScaleType.CENTER_CROP);art.setBackground(shape(BLACK,16,0));art.setClipToOutline(true);
  gap(game,14);LinearLayout labels=col(game);flex(labels);txt(labels,"BGMI",22,2,WHITE);gap(labels,4);txt(labels,"v4.7.0 · Lib 0.8",13,0,GREY);gap(game,4);txt(game,"Ready",13,1,GREEN);
  gap(card,26);button(card,"Launch",()->msg("Preview complete","This is a simulation. No game or external software was opened."));
  gap(body,24);LinearLayout note=row(body);icon(note,R.drawable.ic_megaphone,19,GOLD);gap(note,10);flex(txt(note,"Offline preview · Sample data",14,0,GREY));footer(false);
 }
 LinearLayout group(String label){
  gap(body,24);txt(body,label,13,2,GREY);gap(body,10);LinearLayout group=col(body);group.setBackgroundResource(R.drawable.v3_card);return group;
 }
 LinearLayout option(LinearLayout group,int image,String title,String value,Runnable r){
  if(group.getChildCount()>0){line(group);LinearLayout.LayoutParams lp=(LinearLayout.LayoutParams)group.getChildAt(group.getChildCount()-1).getLayoutParams();lp.leftMargin=dp(50);lp.rightMargin=dp(16);}
  LinearLayout item=row(group);item.setMinimumHeight(dp(52));pad(item,15,8);icon(item,image,21,0);gap(item,13);flex(txt(item,title,15,1,WHITE));
  if(value!=null){gap(item,6);txt(item,value,14,0,GREY);}
  if(r!=null){if(image!=R.drawable.ic_info){gap(item,6);icon(item,image==R.drawable.v3_telegram?R.drawable.ic_arrow_up_right:R.drawable.ic_chevron_right,16,GREY);}tap(item,r);}return item;
 }
 void choose(String title,String[] items,int selected,boolean theme){
  new AlertDialog.Builder(this).setTitle(title).setSingleChoiceItems(items,selected,(dialog,i)->{
    if(theme)prefs.edit().putBoolean("black",i==1).apply();else prefs.edit().putInt("size",i).apply();
    dialog.dismiss();screen(3);
  }).setNegativeButton("Cancel",null).show();
 }
 void settings(){
  LinearLayout h=row(body);ImageView back=icon(h,R.drawable.v3_pref_back,48,0);pad(back,12,12);((LinearLayout.LayoutParams)back.getLayoutParams()).leftMargin=-dp(12);action(back,"Back",()->screen(2));gap(h,8);txt(h,"Settings",28,2,WHITE);
  LinearLayout app=group("Appearance");
  String[] themes={"Dark","AMOLED"};int theme=bg==Color.BLACK?1:0, size=prefs.getInt("size",0);
  option(app,R.drawable.v3_pref_theme,"Theme",themes[theme],()->choose("Theme",themes,theme,true));
  option(app,R.drawable.v3_pref_size,"Text size",sizes[size],()->choose("Text size",sizes,size,false));
  LinearLayout row=option(app,R.drawable.v3_pref_buzz,"Vibration",null,null);
  Switch sw=add(row,new Switch(this),W,W,0);sw.setShowText(false);sw.setBackground(null);sw.setSplitTrack(false);
  sw.setThumbResource(R.drawable.v4_switch_thumb);sw.setTrackResource(R.drawable.v4_switch_track);
  sw.setThumbTintList(getColorStateList(R.color.v3_thumb));sw.setTrackTintList(getColorStateList(R.color.v3_track));sw.setSwitchMinWidth(dp(50));sw.setContentDescription("Vibration");
  sw.setChecked(prefs.getBoolean("vibrate",true));sw.setOnCheckedChangeListener((b,yes)->{prefs.edit().putBoolean("vibrate",yes).apply();if(yes)b.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);});row.setOnClickListener(v->sw.toggle());
  LinearLayout options=group("App");
  option(options,R.drawable.v3_pref_refresh,"Check for updates",null,()->msg("Version 4.5.0","This standalone preview does not connect to an update server."));
  option(options,R.drawable.v3_pref_down,"Re-download library",null,()->msg("Offline preview","This standalone version has no library downloads."));
  String bytes=android.text.format.Formatter.formatShortFileSize(this,new File(getApplicationInfo().sourceDir).length());
  option(options,R.drawable.v3_pref_disk,"Storage",bytes,()->msg("Storage","APK size: "+bytes+". Display preferences are stored locally."));
  option(group("Support"),R.drawable.v3_telegram,"Report on Telegram",null,()->msg("Offline preview","External links are disabled."));
  LinearLayout about=group("About");option(about,R.drawable.ic_info,"About Anoy Hax","v4.5.0",()->msg("Anoy Hax Preview","Standalone design preview. Account, server and game details are samples."));
  option(about,R.drawable.v3_pref_docs,"Open-source licences",null,()->msg("Inter","Inter is distributed under the SIL Open Font License 1.1. See the bundled font licence in the APK assets."));
  gap(body,26);button(body,"Sign out",()->screen(1));gap(body,12);
 }
}