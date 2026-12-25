package com.xlox;
import android.app.Application;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import java.io.FileOutputStream;
@RunWith(RobolectricTestRunner.class)
@Config(application=Application.class,sdk=33,qualifiers="w390dp-h844dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class V3RenderTest {
 public static class Host extends AppCompatActivity {
   protected void onCreate(android.os.Bundle state){setTheme(R.style.AppTheme);super.onCreate(state);}
 }
 @Test public void render() throws Exception {
  Host h=Robolectric.buildActivity(Host.class).setup().get();
  for(int layout:new int[]{R.layout.activity_login,R.layout.activity_splash,R.layout.page_home,R.layout.page_settings}){
   View root=h.getLayoutInflater().inflate(layout,new FrameLayout(h),false);
   if(layout==R.layout.activity_splash){
    root.findViewById(R.id.splashMark).setAlpha(0);
    for(int id:new int[]{R.id.splashLockup,R.id.splashName,R.id.splashVersion})root.findViewById(id).setAlpha(1);
   }
   if(layout==R.layout.page_home){
    int[] ids={R.id.serverValue,R.id.statusValue,R.id.timeLeftValue,R.id.gameStateValue,R.id.gameVersion,R.id.primaryAction,R.id.panelNote};
    String[] labels={"Safe","Licence active","12d 04h","Ready","v4.7.0 · Lib 0.8","Launch","Library updated. Servers are stable."};
    for(int i=0;i<ids.length;i++){TextView t=root.findViewById(ids[i]);t.setText(labels[i]);t.setVisibility(View.VISIBLE);}
    TextView sv=root.findViewById(R.id.serverValue);
    sv.setBackgroundResource(R.drawable.v4_good);
    com.xlox.ui.StatusText.set(sv,"Safe",R.color.success,R.color.success);
    com.xlox.ui.StatusText.set(root.findViewById(R.id.gameStateValue),"Ready",R.color.success,R.color.success);
    root.findViewById(R.id.panelNoteCard).setVisibility(View.VISIBLE);
    com.google.android.material.button.MaterialButton btn=root.findViewById(R.id.primaryAction);
    btn.setIconResource(R.drawable.ic_play);btn.setIconTint(h.getColorStateList(R.color.v3_action_text));btn.setIconSize(20);btn.setIconPadding(8);
    btn.setBackgroundTintList(h.getColorStateList(R.color.v3_action_bg));btn.setTextColor(h.getColorStateList(R.color.v3_action_text));
   }
   for(int id:new int[]{R.id.versionFooter,R.id.splashVersion,R.id.v3Version}){
    TextView v=root.findViewById(id);if(v!=null)v.setText("v"+BuildConfig.VERSION_NAME);
   }
   if(layout==R.layout.page_settings){
    int[] ids={R.id.v3AboutLabel,R.id.v3StorageValue,R.id.v3ThemeValue,R.id.v3TextValue};
    String[] labels={"About Anoy Hax","1.2 GB","Dark","Default"};
    for(int i=0;i<ids.length;i++)((TextView)root.findViewById(ids[i])).setText(labels[i]);
    ((android.widget.CompoundButton)root.findViewById(R.id.v3VibrationSwitch)).setChecked(true);
   }
   root.measure(View.MeasureSpec.makeMeasureSpec(390,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(788,View.MeasureSpec.EXACTLY));
   root.layout(0,0,390,788);
   Bitmap b=Bitmap.createBitmap(390,788,Bitmap.Config.ARGB_8888);
   root.jumpDrawablesToCurrentState();
   root.draw(new Canvas(b));
   if(layout==R.layout.page_settings){
    android.widget.CompoundButton toggle=root.findViewById(R.id.v3VibrationSwitch);
    toggle.setChecked(false);toggle.jumpDrawablesToCurrentState();
    Bitmap off=Bitmap.createBitmap(390,788,Bitmap.Config.ARGB_8888);
    root.draw(new Canvas(off));
    try(FileOutputStream file=new FileOutputStream("/tmp/v3-toggle_off.png")){Bitmap.createBitmap(off,20,185,350,90).compress(Bitmap.CompressFormat.PNG,100,file);}
   }
   try(FileOutputStream o=new FileOutputStream("/tmp/v3-"+h.getResources().getResourceEntryName(layout)+".png")){b.compress(Bitmap.CompressFormat.PNG,100,o);}
  }
 }
}
