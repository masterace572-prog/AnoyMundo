package com.zero.cheat;

import android.annotation.SuppressLint;
import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.graphics.Color;
import android.graphics.BlurMaskFilter;
import android.os.Bundle;
import android.graphics.drawable.GradientDrawable;
import android.provider.Settings;
import androidx.appcompat.app.AppCompatActivity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.Toast;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    static {
        System.loadLibrary("NullPtr");
    }

	private LinearLayout startBtn, stopBtn;
    private boolean isDisplay;
    private String daemonPath, daemonPath64;
    private boolean isRoot, isNoRoot, rootMod, is32, is64, bitMod;

	public static String socket;

	private native String TELEGRAM();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);	
        CheckFloatViewPermission();
        startBtn = (LinearLayout) findViewById(R.id.startBtn);
        stopBtn = (LinearLayout) findViewById(R.id.stopBtn);
        startBtn.setOnClickListener(this);
        stopBtn.setOnClickListener(this);

        RadioGroup deviceinfo = (RadioGroup) findViewById(R.id.radioMod);
        deviceinfo.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
				@Override
				public void onCheckedChanged(RadioGroup group, int checkedId) {
					switch (checkedId) {
						case R.id.radiobutton3:
							isRoot = true;
							ExecuteElf("su -c id");
							ExecuteElf("su -c settings put global block_untrusted_touches 0");
							isNoRoot = false;
							rootMod = true;
							break;

						case R.id.radiobutton4:
							ExecuteElf("settings put global block_untrusted_touches 0");
							isNoRoot = true;
							isRoot = false;
							rootMod = true;
							break;
					}
				}
			});

		RadioGroup bitversion = (RadioGroup) findViewById(R.id.radioBit);
        bitversion.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
				@Override
				public void onCheckedChanged(RadioGroup group, int checkedId) {
					switch (checkedId) {
						case R.id.radiobutton5:
							is32 = true;
							is64 = false;
							bitMod = true;
							break;

						case R.id.radiobutton6:
							is64 = true;
							is32 = false;
							bitMod = true;
							break;
					}
				}
			});
        GradientDrawable gradientdrawable = new GradientDrawable();
        gradientdrawable.setCornerRadius(10); //Set corner
        gradientdrawable.setColor(Color.parseColor("#FF1500")); //Set background color
        gradientdrawable.setStroke(2, Color.parseColor("#FF1500")); //Set border
        findViewById(R.id.stopBtn).setBackground(gradientdrawable);
        GradientDrawable gradientdrawable2 = new GradientDrawable();
        gradientdrawable2.setCornerRadius(10); //Set corner
        gradientdrawable2.setColor(Color.parseColor("#0091EA")); //Set background color
        gradientdrawable2.setStroke(2, Color.parseColor("#0091EA")); //Set border
        findViewById(R.id.startBtn).setBackground(gradientdrawable2);
		ExecuteElf("su -c id");
        loadAssets();
        loadAssets64();
        socket = daemonPath;
    }

    @SuppressLint("NonConstantResourceId")
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.startBtn:
                if (!isDisplay) {
                    if (!rootMod || !bitMod) {
                        Toast.makeText(this, "Please Select Settings First !!", Toast.LENGTH_LONG).show();
                    } else {
                        if (isNoRoot) {
                            if (is32) {
                                socket = daemonPath;
                            } else if (is64) {
                                socket = daemonPath64;
                            }
                        }
                        if (isRoot) {
                            if (is32) {
                                socket = "su -c " + daemonPath;
                            } else if (is64) {
                                socket = "su -c " + daemonPath64;
                            }
                        }
                        startPatcher();
                        startService(new Intent(this, Overlay.class));
                        isDisplay = true;
                    }
                } else {
                    Toast.makeText(MainActivity.this, "Already Started !!", Toast.LENGTH_LONG).show();
                }
                break;

            case R.id.stopBtn:
                if (isDisplay) {
                    stopService(new Intent(this, FloatLogo.class));
                    stopService(new Intent(this, Overlay.class));
					isDisplay = false;
                }
				FloatAim.AimbotFOV(false);
				stopService(new Intent(MainActivity.this, FloatAim.class));
                break;
        }
    }

    public void help(View view) {
        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(TELEGRAM())));
    }

    private void CheckFloatViewPermission() {
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Enable Floating Permission ", Toast.LENGTH_LONG).show();
            startActivityForResult(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName())), 0);
        }
    }

    private boolean isServiceRunning() {
        ActivityManager manager = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
        if (manager != null) {
            for (ActivityManager.RunningServiceInfo service : manager.getRunningServices(Integer.MAX_VALUE)) {
                if (FloatLogo.class.getName().equals(service.service.getClassName())) {
                    return true;
                }
            }
        }
        return false;
    }

    private void startPatcher() {
        if (!Settings.canDrawOverlays(this)) {
            Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName()));
            startActivityForResult(intent, 123);
        } else {
            startFloater();
        }
    }

    private void startFloater() {
        if (!isServiceRunning()) {
            startService(new Intent(this, FloatLogo.class));
        } else {
            Toast.makeText(this, "Service Already Running!", Toast.LENGTH_SHORT).show();
        }
    }

    private void ExecuteElf(String s) {
        try {
            Runtime.getRuntime().exec(s, null, null);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadAssets() {
        String filesDir = getFilesDir().toString() + "/sock";
        try {
            OutputStream myOutput = new FileOutputStream(filesDir);
            byte[] buffer = new byte[1024];
            int length;
            InputStream myInput = getAssets().open("sock");
            while ((length = myInput.read(buffer)) != -1) {
                myOutput.write(buffer, 0, length);
            }
            myInput.close();
            myOutput.flush();
            myOutput.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        daemonPath = getFilesDir().toString() + "/sock";
        try {
            Runtime.getRuntime().exec("chmod 777 " + daemonPath);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadAssets64() {
        String filesDir = getFilesDir().toString() + "/sock64";
        try {
            OutputStream myOutput = new FileOutputStream(filesDir);
            byte[] buffer = new byte[1024];
            int length;
            InputStream myInput = getAssets().open("sock64");
            while ((length = myInput.read(buffer)) != -1) {
                myOutput.write(buffer, 0, length);
            }
            myInput.close();
            myOutput.flush();
            myOutput.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        daemonPath64 = getFilesDir().toString() + "/sock64";
        try {
            Runtime.getRuntime().exec("chmod 777 " + daemonPath64);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

