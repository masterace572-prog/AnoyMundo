package com.xlox.jfloat;

import com.xlox.R;

import android.annotation.SuppressLint;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.animation.ObjectAnimator;



public class FloatMenu extends Service {

    private WindowManager mWindowManager;
    private View mFloatingView;

    static volatile boolean nativeLoaded;

    static {
        try {
            System.loadLibrary("JavaFloat");
            nativeLoaded = true;
        } catch (UnsatisfiedLinkError e) {
            nativeLoaded = false;
        }
    }

	public native void SettingMemory(int code, boolean value);
    public native void SettingValue(int code, boolean value);
    public native void SettingValueI(int code, int value);

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    View espView, iconView;

	// Never restarted on its own: the overlay must not resurrect mid-game.
    @Override
    public int onStartCommand(android.content.Intent intent, int flags, int startId) {
        return START_NOT_STICKY;
    }

    @SuppressLint("CutPasteId")
    @Override
    public void onCreate() {
        super.onCreate();
        createOver();
        iconView = mFloatingView.findViewById(R.id.relativeLayoutParent);
        espView = mFloatingView.findViewById(R.id.espView);
		espView.setAlpha(1f);
        Init();
    }

    @SuppressLint("InflateParams")
    void createOver() {
        mFloatingView = LayoutInflater.from(this).inflate(R.layout.jfloat_menu, null);
        int LAYOUT_FLAG;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            LAYOUT_FLAG = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
        } else {
            LAYOUT_FLAG = WindowManager.LayoutParams.TYPE_PHONE;
        }
		
        final WindowManager.LayoutParams params = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
            LAYOUT_FLAG, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.RGBA_8888
		);
		
        mWindowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        mWindowManager.addView(mFloatingView, params);
        
		TextView closeBtn = mFloatingView.findViewById(R.id.closeBtn);
        closeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                espView.setVisibility(View.GONE);
                iconView.setVisibility(View.VISIBLE);
            }
        });
		
        final LinearLayout player = mFloatingView.findViewById(R.id.players);
        final LinearLayout items = mFloatingView.findViewById(R.id.items);
        final LinearLayout vehicle = mFloatingView.findViewById(R.id.vehicles);
        final LinearLayout selectorItems = mFloatingView.findViewById(R.id.selectorItems);
        final LinearLayout modeitems2 = mFloatingView.findViewById(R.id.modeitems2);
		final LinearLayout memory = mFloatingView.findViewById(R.id.memoryMenu);
        final LinearLayout track = mFloatingView.findViewById(R.id.selectorTrack);
		
		final LinearLayout bg_playerBtn = mFloatingView.findViewById(R.id.bg_playerBtn);
        final LinearLayout bg_pickupBtn = mFloatingView.findViewById(R.id.bg_pickupBtn);
		final LinearLayout bg_trackBtn = mFloatingView.findViewById(R.id.bg_trackBtn);
        final LinearLayout bg_setting = mFloatingView.findViewById(R.id.bg_setting);
        
		final ImageView playerBtn = mFloatingView.findViewById(R.id.playerBtn);
        final ImageView pickupBtn = mFloatingView.findViewById(R.id.pickupBtn);
		final ImageView trackBtn = mFloatingView.findViewById(R.id.trackBtn);
		final ImageView settingBtn = mFloatingView.findViewById(R.id.setBtn);
		
		final TextView vehicleBtn = mFloatingView.findViewById(R.id.vehicleBtn);
        final TextView itemBtn = mFloatingView.findViewById(R.id.itemBtn);
        final TextView textview_subx = mFloatingView.findViewById(R.id.textview_subx);


        playerBtn.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onClick(View v) {
                bg_setting.setBackgroundColor(Color.TRANSPARENT);
                bg_pickupBtn.setBackgroundColor(Color.TRANSPARENT);
                bg_playerBtn.setBackgroundResource(R.drawable.jfloat_tab_active);
				bg_trackBtn.setBackgroundColor(Color.TRANSPARENT);
				playerBtn.setColorFilter(Color.parseColor("#ffffff"));
				pickupBtn.setColorFilter(Color.TRANSPARENT);
				trackBtn.setColorFilter(Color.TRANSPARENT);
				settingBtn.setColorFilter(Color.TRANSPARENT);
				
                selectorItems.setVisibility(View.GONE);
                player.setVisibility(View.VISIBLE);
                modeitems2.setVisibility(View.GONE);
				memory.setVisibility(View.GONE);
				track.setVisibility(View.GONE);
                textview_subx.setText("Display");
            }
        });
		
        pickupBtn.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onClick(View v) {
                bg_pickupBtn.setBackgroundResource(R.drawable.jfloat_tab_active);
                bg_playerBtn.setBackgroundColor(Color.TRANSPARENT);
                bg_setting.setBackgroundColor(Color.TRANSPARENT);
				bg_trackBtn.setBackgroundColor(Color.TRANSPARENT);
				playerBtn.setColorFilter(Color.TRANSPARENT);
				pickupBtn.setColorFilter(Color.parseColor("#ffffff"));
				trackBtn.setColorFilter(Color.TRANSPARENT);
				settingBtn.setColorFilter(Color.TRANSPARENT);
				
                modeitems2.setVisibility(View.VISIBLE);
                selectorItems.setVisibility(View.VISIBLE);
                player.setVisibility(View.GONE);
				memory.setVisibility(View.GONE);
				track.setVisibility(View.GONE);
                textview_subx.setText("Items");
            }
        });
		
		trackBtn.setOnClickListener(new View.OnClickListener() {
				@SuppressLint("SetTextI18n")
				@Override
				public void onClick(View v) {
					bg_pickupBtn.setBackgroundColor(Color.TRANSPARENT);
					bg_playerBtn.setBackgroundColor(Color.TRANSPARENT);
				    bg_setting.setBackgroundColor(Color.TRANSPARENT);
					bg_trackBtn.setBackgroundResource(R.drawable.jfloat_tab_active);
					playerBtn.setColorFilter(Color.TRANSPARENT);
					pickupBtn.setColorFilter(Color.TRANSPARENT);
					trackBtn.setColorFilter(Color.parseColor("#ffffff"));
					settingBtn.setColorFilter(Color.TRANSPARENT);
					
					modeitems2.setVisibility(View.GONE);
					selectorItems.setVisibility(View.GONE);
					player.setVisibility(View.GONE);
					memory.setVisibility(View.GONE);
					track.setVisibility(View.VISIBLE);
					textview_subx.setText("Controls");
				}
			});
		
        settingBtn.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onClick(View v) {
                bg_pickupBtn.setBackgroundColor(Color.TRANSPARENT);
                bg_playerBtn.setBackgroundColor(Color.TRANSPARENT);
                bg_setting.setBackgroundResource(R.drawable.jfloat_tab_active);
				bg_trackBtn.setBackgroundColor(Color.TRANSPARENT);
				playerBtn.setColorFilter(Color.TRANSPARENT);
				pickupBtn.setColorFilter(Color.TRANSPARENT);
				trackBtn.setColorFilter(Color.TRANSPARENT);
				settingBtn.setColorFilter(Color.parseColor("#ffffff"));
				
                modeitems2.setVisibility(View.GONE);
                selectorItems.setVisibility(View.GONE);
                player.setVisibility(View.GONE);
				memory.setVisibility(View.VISIBLE);
				track.setVisibility(View.GONE);
                textview_subx.setText("Settings"); 
            }
        });

        vehicleBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                items.setVisibility(View.GONE);
                vehicle.setVisibility(View.VISIBLE);
                player.setVisibility(View.GONE);
				memory.setVisibility(View.GONE);
				track.setVisibility(View.GONE);
            }
        });

        itemBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                items.setVisibility(View.VISIBLE);
                vehicle.setVisibility(View.GONE);
                player.setVisibility(View.GONE);
				memory.setVisibility(View.GONE);
				track.setVisibility(View.GONE);
            }
        });

        //Floating window setting
		final GestureDetector gestureDetector = new GestureDetector(this, new SingleTapConfirm());
		mFloatingView.findViewById(R.id.relativeLayoutParent).setOnTouchListener(new View.OnTouchListener() {
				private int initialX;
				private int initialY;
				private float initialTouchX;
				private float initialTouchY;
				private ObjectAnimator alphaAnimator;

				@SuppressLint("ClickableViewAccessibility")
				@Override
				public boolean onTouch(View v, MotionEvent event) {
					if (gestureDetector.onTouchEvent(event)) {
						espView.setVisibility(View.VISIBLE);
						iconView.setVisibility(View.GONE);
						return true;
					} else {
						switch (event.getAction()) {
							case MotionEvent.ACTION_DOWN:
								initialX = params.x;
								initialY = params.y;
								initialTouchX = event.getRawX();
								initialTouchY = event.getRawY();
								pulse();
								// Set the alpha value to 0.5 (0.0 - fully transparent, 1.0 - fully opaque)
								v.setAlpha(1f);
								return true;
							case MotionEvent.ACTION_MOVE:
								params.x = initialX + (int) (event.getRawX() - initialTouchX);
								params.y = initialY + (int) (event.getRawY() - initialTouchY);
								mWindowManager.updateViewLayout(mFloatingView, params);
								return true;
							case MotionEvent.ACTION_UP:
								// Gradually restore transparency to normal
								alphaAnimator = ObjectAnimator.ofFloat(v, "alpha", 0.5f);
								alphaAnimator.setDuration(500); // Adjust the duration as desired
								alphaAnimator.start();
								return true;
						}
						return false;
					}
				}
			});
		
		
		
        mFloatingView.findViewById(R.id.espView).setOnTouchListener(new View.OnTouchListener() {
            private int initialX;
            private int initialY;
            private float initialTouchX;
            private float initialTouchY;

            @SuppressLint("ClickableViewAccessibility")
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        initialX = params.x;
                        initialY = params.y;
                        initialTouchX = event.getRawX();
                        initialTouchY = event.getRawY();
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        params.x = initialX + (int) (event.getRawX() - initialTouchX);
                        params.y = initialY + (int) (event.getRawY() - initialTouchY);
                        mWindowManager.updateViewLayout(mFloatingView, params);
                        return true;
                }
                return false;
            }
        });
    }

    // Cosmetic drag haptic. VIBRATE is intentionally not declared, so the call
    // is wrapped and lint is told the permission choice is deliberate.
    @SuppressLint("MissingPermission")
    private void pulse() {
        try {
            Object vib = getSystemService(Context.VIBRATOR_SERVICE);
            if (vib != null) ((android.os.Vibrator) vib).vibrate(100);
        } catch (Throwable ignored) {
            // No VIBRATE permission declared: haptics are best effort only.
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mFloatingView != null) {
			mWindowManager.removeView(mFloatingView);
		}
    }

    private void setValue(String key, boolean value) {
        SharedPreferences sp = getSharedPreferences("espValue", Context.MODE_PRIVATE);
        SharedPreferences.Editor ed = sp.edit();
        ed.putBoolean(key, value);
        ed.apply();
    }

    /**
     * First run only: enable the core player ESP so the overlay shows enemies
     * without a menu visit. The binders below push every saved pref into the
     * native config at service start; without a seed they would all push
     * false, overriding the native defaults (which are true) and leaving the
     * overlay drawing only the Clear/clock/FPS HUD. Never overwrites a user's
     * later choices (guarded by the seeded marker).
     */
    private void seedDefaultEspConfig() {
        SharedPreferences sp = getSharedPreferences("espValue", Context.MODE_PRIVATE);
        if (sp.getBoolean("espSeededV1", false)) return;
        SharedPreferences.Editor ed = sp.edit();
        for (String key : new String[]{
                "Name", "Team ID", "Distance", "Health",
                "Red dots", "Skeletons", "Edge warning", "Weapon", "Grenade alert"}) {
            if (!sp.contains(key)) ed.putBoolean(key, true);
        }
        ed.putBoolean("espSeededV1", true);
        ed.apply();
    }

    private boolean getConfig(String key) {
        SharedPreferences sp = getSharedPreferences("espValue", Context.MODE_PRIVATE);
        return sp.getBoolean(key, false);
    }

    private boolean getConfig(String key, boolean defValue) {
        SharedPreferences sp = getSharedPreferences("espValue", Context.MODE_PRIVATE);
        return sp.contains(key) ? sp.getBoolean(key, defValue) : defValue;
    }

    private void setIntValue(String key, int value) {
        SharedPreferences sp = getSharedPreferences("espValue", Context.MODE_PRIVATE);
        SharedPreferences.Editor ed = sp.edit();
        ed.putInt(key, value);
        ed.apply();
    }

    private int getIntConfig(String key, int defValue) {
        SharedPreferences sp = getSharedPreferences("espValue", Context.MODE_PRIVATE);
        return sp.getInt(key, defValue);
    }


    private void bindConfigCheckBox(int viewId) {
        final CheckBox cb = mFloatingView.findViewById(viewId);
        if (cb == null) return;
        cb.setChecked(getConfig(String.valueOf(cb.getText())));
        cb.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(cb.getText()), isChecked);
            }
        });
    }

    private void bindAdvancedSwitch(int viewId, final String key, final int nativeCode, boolean defValue) {
        final Switch sw = mFloatingView.findViewById(viewId);
        boolean val = getConfig(key, defValue);
        sw.setChecked(val);
        if (nativeLoaded) try { SettingValue(nativeCode, val); } catch (Throwable ignored) {}
        sw.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(key, isChecked);
                if (nativeLoaded) try { SettingValue(nativeCode, isChecked); } catch (Throwable ignored) {}
            }
        });
    }

    /** Arms exactly one aim mode (0 = none) and shows/hides the floating aim
     * icon accordingly. The icon's tap toggles the aim loop (openState) and
     * is intentionally mode-agnostic. */
    private void applyAimMode(int mode) {
        setIntValue("aimMode", mode);
        if (nativeLoaded) try { SettingValue(18, mode == 2); } catch (Throwable ignored) {}
        if (nativeLoaded) try { SettingValue(19, mode == 3); } catch (Throwable ignored) {}
        Context ctx = getApplicationContext();
        if (mode == 0) {
            if (nativeLoaded) try { SettingValue(11, false); } catch (Throwable ignored) {}
            AimTouchInjector.release();
            ctx.stopService(new Intent(ctx, FloatAim.class));
        } else {
            ctx.startService(new Intent(ctx, FloatAim.class));
        }
    }

    private void bindAdvancedSeek(int viewId, int valId, final String key, int defValue, final int nativeCode) {
        final SeekBar sb = mFloatingView.findViewById(viewId);
        final TextView valView = mFloatingView.findViewById(valId);
        int val = getIntConfig(key, defValue);
        sb.setProgress(val);
        if (valView != null) valView.setText(String.valueOf(val));
        if (nativeLoaded) try { SettingValueI(nativeCode, val); } catch (Throwable ignored) {}
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                setIntValue(key, progress);
                if (valView != null) valView.setText(String.valueOf(progress));
                if (nativeLoaded) try { SettingValueI(nativeCode, progress); } catch (Throwable ignored) {}
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    private void bindAdvancedRadio(int groupId, final String key, int defValue, final int nativeCode, final int[] ids, final int[] values) {
        final RadioGroup group = mFloatingView.findViewById(groupId);
        int saved = getIntConfig(key, defValue);
        for (int i = 0; i < ids.length; i++) {
            if (values[i] == saved) {
                group.check(ids[i]);
                break;
            }
        }
        if (nativeLoaded) try { SettingValueI(nativeCode, saved); } catch (Throwable ignored) {}
        group.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int checkedId) {
                for (int i = 0; i < ids.length; i++) {
                    if (ids[i] == checkedId) {
                        setIntValue(key, values[i]);
                        if (nativeLoaded) try { SettingValueI(nativeCode, values[i]); } catch (Throwable ignored) {}
                        break;
                    }
                }
            }
        });
    }

    @SuppressLint("UseSwitchCompatOrMaterialCode")
    void Init() {
        seedDefaultEspConfig();
        final CheckBox Buggy = mFloatingView.findViewById(R.id.Buggy);
        Buggy.setChecked(getConfig((String) Buggy.getText()));
        Buggy.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Buggy.getText()), Buggy.isChecked());
            }
        });
        final CheckBox UAZ = mFloatingView.findViewById(R.id.UAZ);
        UAZ.setChecked(getConfig((String) UAZ.getText()));
        UAZ.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(UAZ.getText()), UAZ.isChecked());
            }
        });
		final CheckBox UTV = mFloatingView.findViewById(R.id.UTV);
        UTV.setChecked(getConfig((String) UTV.getText()));
        UTV.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
				@Override
				public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
					setValue(String.valueOf(UTV.getText()), UTV.isChecked());
				}
			});
        final CheckBox Bike = mFloatingView.findViewById(R.id.Bike);
        Bike.setChecked(getConfig((String) Bike.getText()));
        Bike.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Bike.getText()), Bike.isChecked());
            }
        });
        final CheckBox Dacia = mFloatingView.findViewById(R.id.Dacia);
        Dacia.setChecked(getConfig((String) Dacia.getText()));
        Dacia.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Dacia.getText()), Dacia.isChecked());
            }
        });
		final CheckBox CoupeRB = mFloatingView.findViewById(R.id.CoupeRB);
        CoupeRB.setChecked(getConfig((String) CoupeRB.getText()));
        CoupeRB.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
			@Override
			public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
				setValue(String.valueOf(CoupeRB.getText()), CoupeRB.isChecked());
			}
		});
		final CheckBox ATV = mFloatingView.findViewById(R.id.ATV);
        ATV.setChecked(getConfig((String) ATV.getText()));
        ATV.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
			@Override
			public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
				setValue(String.valueOf(ATV.getText()), ATV.isChecked());
			}
		});
        final CheckBox AquaRail = mFloatingView.findViewById(R.id.AquaRail);
        AquaRail.setChecked(getConfig((String) AquaRail.getText()));
        AquaRail.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(AquaRail.getText()), AquaRail.isChecked());
            }
        });
        final CheckBox Boat = mFloatingView.findViewById(R.id.Boat);
        Boat.setChecked(getConfig((String) Boat.getText()));
        Boat.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Boat.getText()), Boat.isChecked());
            }
        });
        final CheckBox Scooter = mFloatingView.findViewById(R.id.Scooter);
        Scooter.setChecked(getConfig((String) Scooter.getText()));
        Scooter.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Scooter.getText()), Scooter.isChecked());
            }
        });
        final CheckBox Bus = mFloatingView.findViewById(R.id.Bus);
        Bus.setChecked(getConfig((String) Bus.getText()));
        Bus.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Bus.getText()), Bus.isChecked());
            }
        });
        final CheckBox Mirado = mFloatingView.findViewById(R.id.Mirado);
        Mirado.setChecked(getConfig((String) Mirado.getText()));
        Mirado.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Mirado.getText()), Mirado.isChecked());
            }
        });
        final CheckBox Rony = mFloatingView.findViewById(R.id.Rony);
        Rony.setChecked(getConfig((String) Rony.getText()));
        Rony.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Rony.getText()), Rony.isChecked());
            }
        });
        final CheckBox Snowbike = mFloatingView.findViewById(R.id.Snowbike);
        Snowbike.setChecked(getConfig((String) Snowbike.getText()));
        Snowbike.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Snowbike.getText()), Snowbike.isChecked());
            }
        });
        final CheckBox Snowmobile = mFloatingView.findViewById(R.id.Snowmobile);
        Snowmobile.setChecked(getConfig((String) Snowmobile.getText()));
        Snowmobile.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Snowmobile.getText()), Snowmobile.isChecked());
            }
        });
        final CheckBox Tuk = mFloatingView.findViewById(R.id.Tuk);
        Tuk.setChecked(getConfig((String) Tuk.getText()));
        Tuk.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Tuk.getText()), Tuk.isChecked());
            }
        });
        final CheckBox PickUp = mFloatingView.findViewById(R.id.PickUp);
        PickUp.setChecked(getConfig((String) PickUp.getText()));
        PickUp.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(PickUp.getText()), PickUp.isChecked());
            }
        });
        final CheckBox Bigfoot = mFloatingView.findViewById(R.id.Bigfoot);
        Bigfoot.setChecked(getConfig((String) Bigfoot.getText()));
        Bigfoot.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Bigfoot.getText()), Bigfoot.isChecked());
            }
        });
        final CheckBox BRDM = mFloatingView.findViewById(R.id.BRDM);
        BRDM.setChecked(getConfig((String) BRDM.getText()));
        BRDM.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(BRDM.getText()), BRDM.isChecked());
            }
        });
        final CheckBox LadaNiva = mFloatingView.findViewById(R.id.LadaNiva);
        LadaNiva.setChecked(getConfig((String) LadaNiva.getText()));
        LadaNiva.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(LadaNiva.getText()), LadaNiva.isChecked());
            }
        });
        final CheckBox CheekPad = mFloatingView.findViewById(R.id.CheekPad);
        CheekPad.setChecked(getConfig((String) CheekPad.getText()));
        CheekPad.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(CheekPad.getText()), CheekPad.isChecked());
            }
        });
        final CheckBox AirDrop = mFloatingView.findViewById(R.id.AirDrop);
        AirDrop.setChecked(getConfig((String) AirDrop.getText()));
        AirDrop.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(AirDrop.getText()), AirDrop.isChecked());
            }
        });
        final CheckBox Loot = mFloatingView.findViewById(R.id.Loot);
        Loot.setChecked(getConfig((String) Loot.getText()));
        Loot.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Loot.getText()), Loot.isChecked());
            }
        });
        final CheckBox DropPlane = mFloatingView.findViewById(R.id.DropPlane);
        DropPlane.setChecked(getConfig((String) DropPlane.getText()));
        DropPlane.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(DropPlane.getText()), DropPlane.isChecked());
            }
        });
        final CheckBox isEnemyWeapon = mFloatingView.findViewById(R.id.isEnemyWeapon);
        isEnemyWeapon.setChecked(getConfig((String) isEnemyWeapon.getText()));
        if (nativeLoaded) try { SettingValue(10, getConfig((String) isEnemyWeapon.getText())); } catch (Throwable ignored) {}
        isEnemyWeapon.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(isEnemyWeapon.getText()), isEnemyWeapon.isChecked());
                if (nativeLoaded) try { SettingValue(10, isEnemyWeapon.isChecked()); } catch (Throwable ignored) {}
            }
        });
        final CheckBox isGrenadeWarning = mFloatingView.findViewById(R.id.isGrenadeWarning);
        isGrenadeWarning.setChecked(getConfig((String) isGrenadeWarning.getText()));
        if (nativeLoaded) try { SettingValue(9, getConfig((String) isGrenadeWarning.getText())); } catch (Throwable ignored) {}
        isGrenadeWarning.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(isGrenadeWarning.getText()), isGrenadeWarning.isChecked());
                if (nativeLoaded) try { SettingValue(9, isGrenadeWarning.isChecked()); } catch (Throwable ignored) {}
            }
        });
        final CheckBox isSkelton = mFloatingView.findViewById(R.id.isSkelton);
        isSkelton.setChecked(getConfig((String) isSkelton.getText()));
        if (nativeLoaded) try { SettingValue(8, getConfig((String) isSkelton.getText())); } catch (Throwable ignored) {}
        isSkelton.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(isSkelton.getText()), isSkelton.isChecked());
                if (nativeLoaded) try { SettingValue(8, isSkelton.isChecked()); } catch (Throwable ignored) {}
            }
        });
        final CheckBox isHead = mFloatingView.findViewById(R.id.isHead);
        isHead.setChecked(getConfig((String) isHead.getText()));
        if (nativeLoaded) try { SettingValue(6, getConfig((String) isHead.getText())); } catch (Throwable ignored) {}
        isHead.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(isHead.getText()), isHead.isChecked());
                if (nativeLoaded) try { SettingValue(6, isHead.isChecked()); } catch (Throwable ignored) {}
            }
        });
        final CheckBox isBack = mFloatingView.findViewById(R.id.isBack);
        isBack.setChecked(getConfig((String) isBack.getText()));
        if (nativeLoaded) try { SettingValue(7, getConfig((String) isBack.getText())); } catch (Throwable ignored) {}
        isBack.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(isBack.getText()), isBack.isChecked());
                if (nativeLoaded) try { SettingValue(7, isBack.isChecked()); } catch (Throwable ignored) {}
            }
        });
        final CheckBox isHealth = mFloatingView.findViewById(R.id.isHealth);
        isHealth.setChecked(getConfig((String) isHealth.getText()));
        if (nativeLoaded) try { SettingValue(4, getConfig((String) isHealth.getText())); } catch (Throwable ignored) {}
        isHealth.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(isHealth.getText()), isHealth.isChecked());
                if (nativeLoaded) try { SettingValue(4, isHealth.isChecked()); } catch (Throwable ignored) {}
            }
        });
        final CheckBox isName = mFloatingView.findViewById(R.id.isName);
        isName.setChecked(getConfig((String) isName.getText()));
        if (nativeLoaded) try { SettingValue(5, getConfig((String) isName.getText())); } catch (Throwable ignored) {}
        isName.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(isName.getText()), isName.isChecked());
                if (nativeLoaded) try { SettingValue(5, isName.isChecked()); } catch (Throwable ignored) {}
            }
        });
		final CheckBox isTeamID = mFloatingView.findViewById(R.id.isTeamID);
        isTeamID.setChecked(getConfig((String) isTeamID.getText()));
		if (nativeLoaded) try { SettingValue(2, getConfig((String) isTeamID.getText())); } catch (Throwable ignored) {}
        isTeamID.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
			@Override
			public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
				setValue(String.valueOf(isTeamID.getText()), isTeamID.isChecked());
				if (nativeLoaded) try { SettingValue(2, getConfig((String) isTeamID.getText())); } catch (Throwable ignored) {}
			}
		});
        final CheckBox isDist = mFloatingView.findViewById(R.id.isDist);
        isDist.setChecked(getConfig((String) isDist.getText()));
        if (nativeLoaded) try { SettingValue(3, getConfig((String) isDist.getText())); } catch (Throwable ignored) {}
        isDist.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(isDist.getText()), isDist.isChecked());
                if (nativeLoaded) try { SettingValue(3, isDist.isChecked()); } catch (Throwable ignored) {}
            }
        });
        final CheckBox canted = mFloatingView.findViewById(R.id.canted);
        canted.setChecked(getConfig((String) canted.getText()));
        canted.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(canted.getText()), canted.isChecked());
            }
        });
        final CheckBox reddot = mFloatingView.findViewById(R.id.reddot);
        reddot.setChecked(getConfig((String) reddot.getText()));
        reddot.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(reddot.getText()), reddot.isChecked());
            }
        });
        final CheckBox hollow = mFloatingView.findViewById(R.id.hollow);
        hollow.setChecked(getConfig((String) hollow.getText()));
        hollow.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(hollow.getText()), hollow.isChecked());
            }
        });
        final CheckBox twox = mFloatingView.findViewById(R.id.twox);
        twox.setChecked(getConfig((String) twox.getText()));
        twox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(twox.getText()), twox.isChecked());
            }
        });
        final CheckBox threex = mFloatingView.findViewById(R.id.threex);
        threex.setChecked(getConfig((String) threex.getText()));
        threex.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(threex.getText()), threex.isChecked());
            }
        });
        final CheckBox fourx = mFloatingView.findViewById(R.id.fourx);
        fourx.setChecked(getConfig((String) fourx.getText()));
        fourx.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(fourx.getText()), fourx.isChecked());
            }
        });
        final CheckBox sixx = mFloatingView.findViewById(R.id.sixx);
        sixx.setChecked(getConfig((String) sixx.getText()));
        sixx.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(sixx.getText()), sixx.isChecked());
            }
        });
        final CheckBox eightx = mFloatingView.findViewById(R.id.eightx);
        eightx.setChecked(getConfig((String) eightx.getText()));
        eightx.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(eightx.getText()), eightx.isChecked());
            }
        });
        final CheckBox AWM = mFloatingView.findViewById(R.id.AWM);
        AWM.setChecked(getConfig((String) AWM.getText()));
        AWM.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(AWM.getText()), AWM.isChecked());
            }
        });
        final CheckBox QBU = mFloatingView.findViewById(R.id.QBU);
        QBU.setChecked(getConfig((String) QBU.getText()));
        QBU.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(QBU.getText()), QBU.isChecked());
            }
        });
        final CheckBox SLR = mFloatingView.findViewById(R.id.SLR);
        SLR.setChecked(getConfig((String) SLR.getText()));
        SLR.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(SLR.getText()), SLR.isChecked());
            }
        });
        final CheckBox SKS = mFloatingView.findViewById(R.id.SKS);
        SKS.setChecked(getConfig((String) SKS.getText()));
        SKS.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(SKS.getText()), SKS.isChecked());
            }
        });
        final CheckBox Mini14 = mFloatingView.findViewById(R.id.Mini14);
        Mini14.setChecked(getConfig((String) Mini14.getText()));
        Mini14.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Mini14.getText()), Mini14.isChecked());
            }
        });
        final CheckBox M24 = mFloatingView.findViewById(R.id.M24);
        M24.setChecked(getConfig((String) M24.getText()));
        M24.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(M24.getText()), M24.isChecked());
            }
        });
        final CheckBox Kar98k = mFloatingView.findViewById(R.id.Kar98k);
        Kar98k.setChecked(getConfig((String) Kar98k.getText()));
        Kar98k.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Kar98k.getText()), Kar98k.isChecked());
            }
        });
        final CheckBox VSS = mFloatingView.findViewById(R.id.VSS);
        VSS.setChecked(getConfig((String) VSS.getText()));
        VSS.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(VSS.getText()), VSS.isChecked());
            }
        });
        final CheckBox Win94 = mFloatingView.findViewById(R.id.Win94);
        Win94.setChecked(getConfig((String) Win94.getText()));
        Win94.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Win94.getText()), Win94.isChecked());
            }
        });
        final CheckBox AUG = mFloatingView.findViewById(R.id.AUG);
        AUG.setChecked(getConfig((String) AUG.getText()));
        AUG.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(AUG.getText()), AUG.isChecked());
            }
        });
        final CheckBox M762 = mFloatingView.findViewById(R.id.M762);
        M762.setChecked(getConfig((String) M762.getText()));
        M762.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(M762.getText()), M762.isChecked());
            }
        });
        final CheckBox SCARL = mFloatingView.findViewById(R.id.SCARL);
        SCARL.setChecked(getConfig((String) SCARL.getText()));
        SCARL.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(SCARL.getText()), SCARL.isChecked());
            }
        });
        final CheckBox M416 = mFloatingView.findViewById(R.id.M416);
        M416.setChecked(getConfig((String) M416.getText()));
        M416.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(M416.getText()), M416.isChecked());
            }
        });
        final CheckBox M16A4 = mFloatingView.findViewById(R.id.M16A4);
        M16A4.setChecked(getConfig((String) M16A4.getText()));
        M16A4.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(M16A4.getText()), M16A4.isChecked());
            }
        });
        final CheckBox Mk47Mutant = mFloatingView.findViewById(R.id.Mk47Mutant);
        Mk47Mutant.setChecked(getConfig((String) Mk47Mutant.getText()));
        Mk47Mutant.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Mk47Mutant.getText()), Mk47Mutant.isChecked());
            }
        });
        final CheckBox G36C = mFloatingView.findViewById(R.id.G36C);
        G36C.setChecked(getConfig((String) G36C.getText()));
        G36C.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(G36C.getText()), G36C.isChecked());
            }
        });
        final CheckBox QBZ = mFloatingView.findViewById(R.id.QBZ);
        QBZ.setChecked(getConfig((String) QBZ.getText()));
        QBZ.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(QBZ.getText()), QBZ.isChecked());
            }
        });
        final CheckBox AKM = mFloatingView.findViewById(R.id.AKM);
        AKM.setChecked(getConfig((String) AKM.getText()));
        AKM.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(AKM.getText()), AKM.isChecked());
            }
        });
        final CheckBox Groza = mFloatingView.findViewById(R.id.Groza);
        Groza.setChecked(getConfig((String) Groza.getText()));
        Groza.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Groza.getText()), Groza.isChecked());
            }
        });
        final CheckBox S12K = mFloatingView.findViewById(R.id.S12K);
        S12K.setChecked(getConfig((String) S12K.getText()));
        S12K.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(S12K.getText()), S12K.isChecked());
            }
        });
        final CheckBox DBS = mFloatingView.findViewById(R.id.DBS);
        DBS.setChecked(getConfig((String) DBS.getText()));
        DBS.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(DBS.getText()), DBS.isChecked());
            }
        });
        final CheckBox S686 = mFloatingView.findViewById(R.id.S686);
        S686.setChecked(getConfig((String) S686.getText()));
        S686.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(S686.getText()), S686.isChecked());
            }
        });
        final CheckBox S1897 = mFloatingView.findViewById(R.id.S1897);
        S1897.setChecked(getConfig((String) S1897.getText()));
        S1897.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(S1897.getText()), S1897.isChecked());
            }
        });
        final CheckBox SawedOff = mFloatingView.findViewById(R.id.SawedOff);
        SawedOff.setChecked(getConfig((String) SawedOff.getText()));
        SawedOff.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(SawedOff.getText()), SawedOff.isChecked());
            }
        });
        final CheckBox TommyGun = mFloatingView.findViewById(R.id.TommyGun);
        TommyGun.setChecked(getConfig((String) TommyGun.getText()));
        TommyGun.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(TommyGun.getText()), TommyGun.isChecked());
            }
        });
        final CheckBox MP5K = mFloatingView.findViewById(R.id.MP5K);
        MP5K.setChecked(getConfig((String) MP5K.getText()));
        MP5K.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(MP5K.getText()), MP5K.isChecked());
            }
        });
        final CheckBox Vector = mFloatingView.findViewById(R.id.Vector);
        Vector.setChecked(getConfig((String) Vector.getText()));
        Vector.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Vector.getText()), Vector.isChecked());
            }
        });
        final CheckBox Uzi = mFloatingView.findViewById(R.id.Uzi);
        Uzi.setChecked(getConfig((String) Uzi.getText()));
        Uzi.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Uzi.getText()), Uzi.isChecked());
            }
        });
        final CheckBox R1895 = mFloatingView.findViewById(R.id.R1895);
        R1895.setChecked(getConfig((String) R1895.getText()));
        R1895.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(R1895.getText()), R1895.isChecked());
            }
        });
        final CheckBox Vz61 = mFloatingView.findViewById(R.id.Vz61);
        Vz61.setChecked(getConfig((String) Vz61.getText()));
        Vz61.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Vz61.getText()), Vz61.isChecked());
            }
        });
        final CheckBox P92 = mFloatingView.findViewById(R.id.P92);
        P92.setChecked(getConfig((String) P92.getText()));
        P92.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(P92.getText()), P92.isChecked());
            }
        });
        final CheckBox P18C = mFloatingView.findViewById(R.id.P18C);
        P18C.setChecked(getConfig((String) P18C.getText()));
        P18C.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(P18C.getText()), P18C.isChecked());
            }
        });
        final CheckBox R45 = mFloatingView.findViewById(R.id.R45);
        R45.setChecked(getConfig((String) R45.getText()));
        R45.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(R45.getText()), R45.isChecked());
            }
        });
        final CheckBox P1911 = mFloatingView.findViewById(R.id.P1911);
        P1911.setChecked(getConfig((String) P1911.getText()));
        P1911.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(P1911.getText()), P1911.isChecked());
            }
        });
        final CheckBox DesertEagle = mFloatingView.findViewById(R.id.DesertEagle);
        DesertEagle.setChecked(getConfig((String) DesertEagle.getText()));
        DesertEagle.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(DesertEagle.getText()), DesertEagle.isChecked());
            }
        });
        final CheckBox Sickle = mFloatingView.findViewById(R.id.Sickle);
        Sickle.setChecked(getConfig((String) Sickle.getText()));
        Sickle.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Sickle.getText()), Sickle.isChecked());
            }
        });
        final CheckBox Machete = mFloatingView.findViewById(R.id.Machete);
        Machete.setChecked(getConfig((String) Machete.getText()));
        Machete.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Machete.getText()), Machete.isChecked());
            }
        });
        final CheckBox Pan = mFloatingView.findViewById(R.id.Pan);
        Pan.setChecked(getConfig((String) Pan.getText()));
        Pan.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Pan.getText()), Pan.isChecked());
            }
        });
        final CheckBox Mk14 = mFloatingView.findViewById(R.id.Mk14);
        Mk14.setChecked(getConfig((String) Mk14.getText()));
        Mk14.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Mk14.getText()), Mk14.isChecked());
            }
        });
        final CheckBox sst = mFloatingView.findViewById(R.id.sst);
        sst.setChecked(getConfig((String) sst.getText()));
        sst.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(sst.getText()), sst.isChecked());
            }
        });
        final CheckBox ffACP = mFloatingView.findViewById(R.id.ffACP);
        ffACP.setChecked(getConfig((String) ffACP.getText()));
        ffACP.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(ffACP.getText()), ffACP.isChecked());
            }
        });
        final CheckBox ffs = mFloatingView.findViewById(R.id.ffs);
        ffs.setChecked(getConfig((String) ffs.getText()));
        ffs.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(ffs.getText()), ffs.isChecked());
            }
        });
        final CheckBox nmm = mFloatingView.findViewById(R.id.nmm);
        nmm.setChecked(getConfig((String) nmm.getText()));
        nmm.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(nmm.getText()), nmm.isChecked());
            }
        });
        final CheckBox tzzMagnum = mFloatingView.findViewById(R.id.tzzMagnum);
        tzzMagnum.setChecked(getConfig((String) tzzMagnum.getText()));
        tzzMagnum.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(tzzMagnum.getText()), tzzMagnum.isChecked());
            }
        });
        final CheckBox otGuage = mFloatingView.findViewById(R.id.otGuage);
        otGuage.setChecked(getConfig((String) otGuage.getText()));
        otGuage.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(otGuage.getText()), otGuage.isChecked());
            }
        });
        final CheckBox Choke = mFloatingView.findViewById(R.id.Choke);
        Choke.setChecked(getConfig((String) Choke.getText()));
        Choke.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Choke.getText()), Choke.isChecked());
            }
        });
        final CheckBox SniperCompensator = mFloatingView.findViewById(R.id.SniperCompensator);
        SniperCompensator.setChecked(getConfig((String) SniperCompensator.getText()));
        SniperCompensator.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(SniperCompensator.getText()), SniperCompensator.isChecked());
            }
        });
        final CheckBox DP28 = mFloatingView.findViewById(R.id.DP28);
        DP28.setChecked(getConfig((String) DP28.getText()));
        DP28.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(DP28.getText()), DP28.isChecked());
            }
        });
        final CheckBox M249 = mFloatingView.findViewById(R.id.M249);
        M249.setChecked(getConfig((String) M249.getText()));
        M249.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(M249.getText()), M249.isChecked());
            }
        });
        final CheckBox Grenade = mFloatingView.findViewById(R.id.Grenade);
        Grenade.setChecked(getConfig((String) Grenade.getText()));
        Grenade.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Grenade.getText()), Grenade.isChecked());
            }
        });
        final CheckBox Smoke = mFloatingView.findViewById(R.id.Smoke);
        Smoke.setChecked(getConfig((String) Smoke.getText()));
        Smoke.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Smoke.getText()), Smoke.isChecked());
            }
        });
        final CheckBox Molotov = mFloatingView.findViewById(R.id.Molotov);
        Molotov.setChecked(getConfig((String) Molotov.getText()));
        Molotov.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Molotov.getText()), Molotov.isChecked());
            }
        });
        final CheckBox Painkiller = mFloatingView.findViewById(R.id.Painkiller);
        Painkiller.setChecked(getConfig((String) Painkiller.getText()));
        Painkiller.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Painkiller.getText()), Painkiller.isChecked());
            }
        });
        final CheckBox Adrenaline = mFloatingView.findViewById(R.id.Adrenaline);
        Adrenaline.setChecked(getConfig((String) Adrenaline.getText()));
        Adrenaline.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Adrenaline.getText()), Adrenaline.isChecked());
            }
        });
        final CheckBox EnergyDrink = mFloatingView.findViewById(R.id.EnergyDrink);
        EnergyDrink.setChecked(getConfig((String) EnergyDrink.getText()));
        EnergyDrink.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(EnergyDrink.getText()), EnergyDrink.isChecked());
            }
        });
        final CheckBox FirstAidKit = mFloatingView.findViewById(R.id.FirstAidKit);
        FirstAidKit.setChecked(getConfig((String) FirstAidKit.getText()));
        FirstAidKit.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(FirstAidKit.getText()), FirstAidKit.isChecked());
            }
        });
        final CheckBox Bandage = mFloatingView.findViewById(R.id.Bandage);
        Bandage.setChecked(getConfig((String) Bandage.getText()));
        Bandage.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Bandage.getText()), Bandage.isChecked());
            }
        });
        final CheckBox Medkit = mFloatingView.findViewById(R.id.Medkit);
        Medkit.setChecked(getConfig((String) Medkit.getText()));
        Medkit.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Medkit.getText()), Medkit.isChecked());
            }
        });
        final CheckBox FlareGun = mFloatingView.findViewById(R.id.FlareGun);
        FlareGun.setChecked(getConfig((String) FlareGun.getText()));
        FlareGun.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(FlareGun.getText()), FlareGun.isChecked());
            }
        });
        final CheckBox GhillieSuit = mFloatingView.findViewById(R.id.GhillieSuit);
        GhillieSuit.setChecked(getConfig((String) GhillieSuit.getText()));
        GhillieSuit.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(GhillieSuit.getText()), GhillieSuit.isChecked());
            }
        });
        final CheckBox UMP = mFloatingView.findViewById(R.id.UMP);
        UMP.setChecked(getConfig((String) UMP.getText()));
        UMP.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(UMP.getText()), UMP.isChecked());
            }
        });
        final CheckBox Bizon = mFloatingView.findViewById(R.id.Bizon);
        Bizon.setChecked(getConfig((String) Bizon.getText()));
        Bizon.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Bizon.getText()), Bizon.isChecked());
            }
        });
        final CheckBox CompensatorSMG = mFloatingView.findViewById(R.id.CompensatorSMG);
        CompensatorSMG.setChecked(getConfig((String) CompensatorSMG.getText()));
        CompensatorSMG.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(CompensatorSMG.getText()), CompensatorSMG.isChecked());
            }
        });
        final CheckBox FlashHiderSMG = mFloatingView.findViewById(R.id.FlashHiderSMG);
        FlashHiderSMG.setChecked(getConfig((String) FlashHiderSMG.getText()));
        FlashHiderSMG.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(FlashHiderSMG.getText()), FlashHiderSMG.isChecked());
            }
        });
        final CheckBox FlashHiderAr = mFloatingView.findViewById(R.id.FlashHiderAr);
        FlashHiderAr.setChecked(getConfig((String) FlashHiderAr.getText()));
        FlashHiderAr.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(FlashHiderAr.getText()), FlashHiderAr.isChecked());
            }
        });
        final CheckBox ArCompensator = mFloatingView.findViewById(R.id.ArCompensator);
        ArCompensator.setChecked(getConfig((String) ArCompensator.getText()));
        ArCompensator.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(ArCompensator.getText()), ArCompensator.isChecked());
            }
        });
        final CheckBox TacticalStock = mFloatingView.findViewById(R.id.TacticalStock);
        TacticalStock.setChecked(getConfig((String) TacticalStock.getText()));
        TacticalStock.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(TacticalStock.getText()), TacticalStock.isChecked());
            }
        });
        final CheckBox Duckbill = mFloatingView.findViewById(R.id.Duckbill);
        Duckbill.setChecked(getConfig((String) Duckbill.getText()));
        Duckbill.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Duckbill.getText()), Duckbill.isChecked());
            }
        });
        final CheckBox FlashHiderSniper = mFloatingView.findViewById(R.id.FlashHiderSniper);
        FlashHiderSniper.setChecked(getConfig((String) FlashHiderSniper.getText()));
        FlashHiderSniper.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(FlashHiderSniper.getText()), FlashHiderSniper.isChecked());
            }
        });
        final CheckBox SuppressorSMG = mFloatingView.findViewById(R.id.SuppressorSMG);
        SuppressorSMG.setChecked(getConfig((String) SuppressorSMG.getText()));
        SuppressorSMG.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(SuppressorSMG.getText()), SuppressorSMG.isChecked());
            }
        });
        final CheckBox HalfGrip = mFloatingView.findViewById(R.id.HalfGrip);
        HalfGrip.setChecked(getConfig((String) HalfGrip.getText()));
        HalfGrip.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(HalfGrip.getText()), HalfGrip.isChecked());
            }
        });
        final CheckBox StockMicroUZI = mFloatingView.findViewById(R.id.StockMicroUZI);
        StockMicroUZI.setChecked(getConfig((String) StockMicroUZI.getText()));
        StockMicroUZI.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(StockMicroUZI.getText()), StockMicroUZI.isChecked());
            }
        });
        final CheckBox SuppressorSniper = mFloatingView.findViewById(R.id.SuppressorSniper);
        SuppressorSniper.setChecked(getConfig((String) SuppressorSniper.getText()));
        SuppressorSniper.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(SuppressorSniper.getText()), SuppressorSniper.isChecked());
            }
        });
        final CheckBox SuppressorAr = mFloatingView.findViewById(R.id.SuppressorAr);
        SuppressorAr.setChecked(getConfig((String) SuppressorAr.getText()));
        SuppressorAr.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(SuppressorAr.getText()), SuppressorAr.isChecked());
            }
        });
        final CheckBox ExQdSniper = mFloatingView.findViewById(R.id.ExQdSniper);
        ExQdSniper.setChecked(getConfig((String) ExQdSniper.getText()));
        ExQdSniper.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(ExQdSniper.getText()), ExQdSniper.isChecked());
            }
        });
        final CheckBox QdSMG = mFloatingView.findViewById(R.id.QdSMG);
        QdSMG.setChecked(getConfig((String) QdSMG.getText()));
        QdSMG.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(QdSMG.getText()), QdSMG.isChecked());
            }
        });
        final CheckBox ExSMG = mFloatingView.findViewById(R.id.ExSMG);
        ExSMG.setChecked(getConfig((String) ExSMG.getText()));
        ExSMG.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(ExSMG.getText()), ExSMG.isChecked());
            }
        });
        final CheckBox QdSniper = mFloatingView.findViewById(R.id.QdSniper);
        QdSniper.setChecked(getConfig((String) QdSniper.getText()));
        QdSniper.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(QdSniper.getText()), QdSniper.isChecked());
            }
        });
        final CheckBox ExSniper = mFloatingView.findViewById(R.id.ExSniper);
        ExSniper.setChecked(getConfig((String) ExSniper.getText()));
        ExSniper.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(ExSniper.getText()), ExSniper.isChecked());
            }
        });
        final CheckBox ExAr = mFloatingView.findViewById(R.id.ExAr);
        ExAr.setChecked(getConfig((String) ExAr.getText()));
        ExAr.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(ExAr.getText()), ExAr.isChecked());
            }
        });
        final CheckBox ExQdAr = mFloatingView.findViewById(R.id.ExQdAr);
        ExQdAr.setChecked(getConfig((String) ExQdAr.getText()));
        ExQdAr.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(ExQdAr.getText()), ExQdAr.isChecked());
            }
        });
        final CheckBox QdAr = mFloatingView.findViewById(R.id.QdAr);
        QdAr.setChecked(getConfig((String) QdAr.getText()));
        QdAr.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(QdAr.getText()), QdAr.isChecked());
            }
        });
        final CheckBox ExQdSMG = mFloatingView.findViewById(R.id.ExQdSMG);
        ExQdSMG.setChecked(getConfig((String) ExQdSMG.getText()));
        ExQdSMG.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(ExQdSMG.getText()), ExQdSMG.isChecked());
            }
        });
        final CheckBox QuiverCrossBow = mFloatingView.findViewById(R.id.QuiverCrossBow);
        QuiverCrossBow.setChecked(getConfig((String) QuiverCrossBow.getText()));
        QuiverCrossBow.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(QuiverCrossBow.getText()), QuiverCrossBow.isChecked());
            }
        });
        final CheckBox BulletLoop = mFloatingView.findViewById(R.id.BulletLoop);
        BulletLoop.setChecked(getConfig((String) BulletLoop.getText()));
        BulletLoop.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(BulletLoop.getText()), BulletLoop.isChecked());
            }
        });
        final CheckBox ThumbGrip = mFloatingView.findViewById(R.id.ThumbGrip);
        ThumbGrip.setChecked(getConfig((String) ThumbGrip.getText()));
        ThumbGrip.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(ThumbGrip.getText()), ThumbGrip.isChecked());
            }
        });
        final CheckBox LaserSight = mFloatingView.findViewById(R.id.LaserSight);
        LaserSight.setChecked(getConfig((String) LaserSight.getText()));
        LaserSight.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(LaserSight.getText()), LaserSight.isChecked());
            }
        });
        final CheckBox AngledGrip = mFloatingView.findViewById(R.id.AngledGrip);
        AngledGrip.setChecked(getConfig((String) AngledGrip.getText()));
        AngledGrip.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(AngledGrip.getText()), AngledGrip.isChecked());
            }
        });
        final CheckBox LightGrip = mFloatingView.findViewById(R.id.LightGrip);
        LightGrip.setChecked(getConfig((String) LightGrip.getText()));
        LightGrip.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(LightGrip.getText()), LightGrip.isChecked());
            }
        });
        final CheckBox VerticalGrip = mFloatingView.findViewById(R.id.VerticalGrip);
        VerticalGrip.setChecked(getConfig((String) VerticalGrip.getText()));
        VerticalGrip.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(VerticalGrip.getText()), VerticalGrip.isChecked());
            }
        });
        final CheckBox GasCan = mFloatingView.findViewById(R.id.GasCan);
        GasCan.setChecked(getConfig((String) GasCan.getText()));
        GasCan.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(GasCan.getText()), GasCan.isChecked());
            }
        });
        final CheckBox Arrow = mFloatingView.findViewById(R.id.Arrow);
        Arrow.setChecked(getConfig((String) Arrow.getText()));
        Arrow.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Arrow.getText()), Arrow.isChecked());
            }
        });
        final CheckBox CrossBow = mFloatingView.findViewById(R.id.CrossBow);
        CrossBow.setChecked(getConfig((String) CrossBow.getText()));
        CrossBow.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(CrossBow.getText()), CrossBow.isChecked());
            }
        });
        final CheckBox Baglvl1 = mFloatingView.findViewById(R.id.Baglvl1);
        Baglvl1.setChecked(getConfig((String) Baglvl1.getText()));
        Baglvl1.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Baglvl1.getText()), Baglvl1.isChecked());
            }
        });
        final CheckBox Baglvl2 = mFloatingView.findViewById(R.id.Baglvl2);
        Baglvl2.setChecked(getConfig((String) Baglvl2.getText()));
        Baglvl2.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Baglvl2.getText()), Baglvl2.isChecked());
            }
        });
        final CheckBox Baglvl3 = mFloatingView.findViewById(R.id.Baglvl3);
        Baglvl3.setChecked(getConfig((String) Baglvl3.getText()));
        Baglvl3.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Baglvl3.getText()), Baglvl3.isChecked());
            }
        });
        final CheckBox Helmetlvl1 = mFloatingView.findViewById(R.id.Helmetlvl1);
        Helmetlvl1.setChecked(getConfig((String) Helmetlvl1.getText()));
        Helmetlvl1.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Helmetlvl1.getText()), Helmetlvl1.isChecked());
            }
        });
        final CheckBox Helmetlvl2 = mFloatingView.findViewById(R.id.Helmetlvl2);
        Helmetlvl2.setChecked(getConfig((String) Helmetlvl2.getText()));
        Helmetlvl2.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Helmetlvl2.getText()), Helmetlvl2.isChecked());
            }
        });
        final CheckBox Helmetlvl3 = mFloatingView.findViewById(R.id.Helmetlvl3);
        Helmetlvl3.setChecked(getConfig((String) Helmetlvl3.getText()));
        Helmetlvl3.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Helmetlvl3.getText()), Helmetlvl3.isChecked());
            }
        });
        final CheckBox Vestlvl1 = mFloatingView.findViewById(R.id.Vestlvl1);
        Vestlvl1.setChecked(getConfig((String) Vestlvl1.getText()));
        Vestlvl1.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Vestlvl1.getText()), Vestlvl1.isChecked());
            }
        });
        final CheckBox Vestlvl2 = mFloatingView.findViewById(R.id.Vestlvl2);
        Vestlvl2.setChecked(getConfig((String) Vestlvl2.getText()));
        Vestlvl2.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Vestlvl2.getText()), Vestlvl2.isChecked());
            }
        });
        final CheckBox Vestlvl3 = mFloatingView.findViewById(R.id.Vestlvl3);
        Vestlvl3.setChecked(getConfig((String) Vestlvl3.getText()));
        Vestlvl3.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Vestlvl3.getText()), Vestlvl3.isChecked());
            }
        });
        final CheckBox Stung = mFloatingView.findViewById(R.id.Stung);
        Stung.setChecked(getConfig((String) Stung.getText()));
        Stung.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Stung.getText()), Stung.isChecked());
            }
        });
        final CheckBox Crowbar = mFloatingView.findViewById(R.id.Crowbar);
        Crowbar.setChecked(getConfig((String) Crowbar.getText()));
        Crowbar.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue(String.valueOf(Crowbar.getText()), Crowbar.isChecked());
            }
        });

        final RadioGroup radioFPS = mFloatingView.findViewById(R.id.radioFPS);
        radioFPS.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (checkedId == R.id.fps30) {
                    ESPView.ChangeFps(15);
                } else if (checkedId == R.id.fps45) {
                    ESPView.ChangeFps(30);
                } else if (checkedId == R.id.fps60) {
                    ESPView.ChangeFps(45);
                } else if (checkedId == R.id.fps90) {
                    ESPView.ChangeFps(60);
                } else if (checkedId == R.id.fps120) {
                    ESPView.ChangeFps(90);
                }
            }
        });

        final RadioGroup radiooBox = mFloatingView.findViewById(R.id.radiooBox);
        radiooBox.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int i) {
                int chkdId = radiooBox.getCheckedRadioButtonId();
                RadioButton btn = mFloatingView.findViewById(chkdId);
                if (nativeLoaded) try { SettingValueI(1, Integer.parseInt(btn.getTag().toString())); } catch (Throwable ignored) {}
            }
        });
        // Native isPlayerBox starts at 0 (off) and the radio is not persisted:
        // without a default the box ESP never draws until the user picks a style.
        if (radiooBox.getCheckedRadioButtonId() == -1) radiooBox.check(R.id.BoxStroke);

        final RadioGroup radiooLine = mFloatingView.findViewById(R.id.radiooLine);
        radiooLine.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int i) {
                int chkdId = radiooLine.getCheckedRadioButtonId();
                RadioButton btn = mFloatingView.findViewById(chkdId);
                if (nativeLoaded) try { SettingValueI(2, Integer.parseInt(btn.getTag().toString())); } catch (Throwable ignored) {}
            }
        });
        // Same for the line ESP: default to a top line.
        if (radiooLine.getCheckedRadioButtonId() == -1) radiooLine.check(R.id.LineTop);
		final SeekBar wideView = mFloatingView.findViewById(R.id.wideView);
		final TextView wideViewVal = mFloatingView.findViewById(R.id.wideViewVal);
		if (wideViewVal != null) wideViewVal.setText(String.valueOf(wideView.getProgress()));
        wideView.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
		    @Override
			public void onProgressChanged(SeekBar seekBar, int i, boolean b) {
				if (wideViewVal != null) wideViewVal.setText(String.valueOf(i));
				if (nativeLoaded) try { WideView(wideView.getProgress()); } catch (Throwable ignored) {}
			}

			@Override
			public void onStartTrackingTouch(SeekBar seekBar) {

			}

		    @Override
			public void onStopTrackingTouch(SeekBar seekBar) {

			}
		});
		
		final CheckBox smallCross = mFloatingView.findViewById(R.id.smallCross); // Antiban
        smallCross.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
			@Override
			public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
				if (nativeLoaded) try { SettingMemory(4, isChecked); } catch (Throwable ignored) {}
			}
		});
		
		
		final SeekBar range = mFloatingView.findViewById(R.id.range);
		final TextView rangeVal = mFloatingView.findViewById(R.id.rangeVal);
		if (rangeVal != null) rangeVal.setText(String.valueOf(range.getProgress()));
        range.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
			@Override
			public void onProgressChanged(SeekBar seekBar, int i, boolean b) {
				if (rangeVal != null) rangeVal.setText(String.valueOf(i));
				if (nativeLoaded) try { Range(range.getProgress()); } catch (Throwable ignored) {}
			}

			@Override
			public void onStartTrackingTouch(SeekBar seekBar) {

			}

			@Override
			public void onStopTrackingTouch(SeekBar seekBar) {
					
			}
		});

		final RadioGroup aimby=mFloatingView.findViewById(R.id.aimby);
        aimby.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
			@Override
			public void onCheckedChanged(RadioGroup radioGroup, int i) {
				int chkdId = aimby.getCheckedRadioButtonId();
				RadioButton btn = mFloatingView.findViewById(chkdId);
				if (nativeLoaded) try { AimBy(Integer.parseInt(btn.getTag().toString())); } catch (Throwable ignored) {}
			}
		});
			
        final RadioGroup aimbotmode=mFloatingView.findViewById(R.id.aimbotmode);
        aimbotmode.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
			@Override
			public void onCheckedChanged(RadioGroup radioGroup, int i) {
			int chkdId = aimbotmode.getCheckedRadioButtonId();
				RadioButton btn = mFloatingView.findViewById(chkdId);
				if (nativeLoaded) try { Target(Integer.parseInt(btn.getTag().toString())); } catch (Throwable ignored) {}
			}
		});
		
		// Aim mode selector: exactly one of Aimbot 3.0 / Aim Touch / Bullet
		// Track can be armed at a time. Arming a mode shows the floating aim
		// icon (tap it to actually engage/disengage the aim loop - unchanged
		// for all three modes); tapping the armed pill again disarms and hides
		// the icon.
		final RadioGroup aimModeGroup = mFloatingView.findViewById(R.id.aimModeGroup);
		final RadioButton aimModeBot = mFloatingView.findViewById(R.id.aimModeBot);
		final RadioButton aimModeTouch = mFloatingView.findViewById(R.id.aimModeTouch);
		final RadioButton aimModeBullet = mFloatingView.findViewById(R.id.aimModeBullet);
		int savedAimMode = getIntConfig("aimMode", 0);
		if (savedAimMode == 0 && getConfig("Aim Touch")) savedAimMode = 2;
		if (savedAimMode == 0 && getConfig("PSilent")) savedAimMode = 3;
		applyAimMode(savedAimMode);
		if (savedAimMode == 1) aimModeGroup.check(R.id.aimModeBot);
		else if (savedAimMode == 2) aimModeGroup.check(R.id.aimModeTouch);
		else if (savedAimMode == 3) aimModeGroup.check(R.id.aimModeBullet);
		View.OnClickListener aimPillClick = new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				int mode = v.getId() == R.id.aimModeBot ? 1 : v.getId() == R.id.aimModeTouch ? 2 : 3;
				if (getIntConfig("aimMode", 0) == mode) {
					// Tapping the armed pill disarms it (radio groups cannot
					// uncheck on their own).
					aimModeGroup.clearCheck();
					applyAimMode(0);
				} else {
					applyAimMode(mode);
				}
			}
		};
		aimModeBot.setOnClickListener(aimPillClick);
		aimModeTouch.setOnClickListener(aimPillClick);
		aimModeBullet.setOnClickListener(aimPillClick);

        final Switch aimknocked = mFloatingView.findViewById(R.id.aimknocked);
        aimknocked.setChecked(getConfig((String) aimknocked.getText()));
        if (nativeLoaded) try { SettingValue(13, getConfig((String) aimknocked.getText())); } catch (Throwable ignored) {}
        aimknocked.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
			@Override
			public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
				setValue(String.valueOf(aimknocked.getText()), aimknocked.isChecked());
				if (nativeLoaded) try { SettingValue(13, aimknocked.isChecked()); } catch (Throwable ignored) {}
			}
		});

        bindAdvancedSeek(R.id.aimDist, R.id.aimDistVal, "aimDist", 600, 3);
        bindAdvancedRadio(R.id.aimWhen, "aimWhen", 3, 4, new int[]{R.id.aimWhenAds, R.id.aimWhenFire, R.id.aimWhenBoth}, new int[]{1, 2, 3});
        bindAdvancedSwitch(R.id.aimAI, "Aim AI", 16, true);
        bindAdvancedSwitch(R.id.prediction, "Prediction", 17, false);
        bindAdvancedSeek(R.id.aimSpeed, R.id.aimSpeedVal, "aimSpeed", 660, 5);
        bindAdvancedSeek(R.id.aimSmooth, R.id.aimSmoothVal, "aimSmooth", 18, 6);
        bindAdvancedSeek(R.id.touchRange, R.id.touchRangeVal, "touchRange", 300, 7);
        bindAdvancedSeek(R.id.touchX, R.id.touchXVal, "touchX", 650, 8);
        bindAdvancedSeek(R.id.touchY, R.id.touchYVal, "touchY", 1400, 9);
        bindAdvancedSeek(R.id.aimingSpeed, R.id.aimingSpeedVal, "aimingSpeed", 20, 10);
        bindAdvancedSeek(R.id.recCom, R.id.recComVal, "recCom", 50, 11);
        bindAdvancedSeek(R.id.recCom1, R.id.recCom1Val, "recCom1", 35, 12);
        bindAdvancedSeek(R.id.recCom2, R.id.recCom2Val, "recCom2", 35, 13);
        final Switch customScope = mFloatingView.findViewById(R.id.customScope);
        final View customScopePanel = mFloatingView.findViewById(R.id.customScopePanel);
        boolean scopeOn = getConfig("Custom Scope", false);
        customScope.setChecked(scopeOn);
        if (customScopePanel != null) customScopePanel.setVisibility(scopeOn ? View.VISIBLE : View.GONE);
        if (nativeLoaded) try { SettingValue(20, scopeOn); } catch (Throwable ignored) {}
        customScope.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                setValue("Custom Scope", isChecked);
                // The 9 scope-recoil sliders only make sense with custom scope on.
                if (customScopePanel != null) customScopePanel.setVisibility(isChecked ? View.VISIBLE : View.GONE);
                if (nativeLoaded) try { SettingValue(20, isChecked); } catch (Throwable ignored) {}
            }
        });
        bindAdvancedSeek(R.id.scope0, R.id.scope0Val, "scope0", 0, 14);
        bindAdvancedSeek(R.id.scope1, R.id.scope1Val, "scope1", 0, 15);
        bindAdvancedSeek(R.id.scope2, R.id.scope2Val, "scope2", 0, 16);
        bindAdvancedSeek(R.id.scope3, R.id.scope3Val, "scope3", 0, 17);
        bindAdvancedSeek(R.id.scope4, R.id.scope4Val, "scope4", 0, 18);
        bindAdvancedSeek(R.id.scope5, R.id.scope5Val, "scope5", 0, 19);
        bindAdvancedSeek(R.id.scope6, R.id.scope6Val, "scope6", 0, 20);
        bindAdvancedSeek(R.id.scope7, R.id.scope7Val, "scope7", 0, 21);
        bindAdvancedSeek(R.id.scope8, R.id.scope8Val, "scope8", 0, 22);
        int[] extraItemAndVehicleIds = {
                R.id.Trike, R.id.Jet, R.id.MotorGlider, R.id.Tempo, R.id.Truck, R.id.Monster,
                R.id.Crate, R.id.HoneyBadger, R.id.FAMAS, R.id.ACE32, R.id.P90, R.id.MG3,
                R.id.Mosin, R.id.Mk12, R.id.LynxAMR, R.id.M1014, R.id.NS2000, R.id.Scorpion, R.id.Knife
        };
        for (int id : extraItemAndVehicleIds) {
            bindConfigCheckBox(id);
        }
    }
	public native void WideView(int view);
	public native void Range(int range);
    public native void Target(int target);
    public native void AimBy(int aimby);
}

class SingleTapConfirm extends GestureDetector.SimpleOnGestureListener {
    @Override
    public boolean onSingleTapUp(MotionEvent event) {
        return true;
    }
}
