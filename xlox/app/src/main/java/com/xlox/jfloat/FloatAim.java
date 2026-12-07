package com.xlox.jfloat;

import com.xlox.R;

import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.WindowManager.LayoutParams;
import android.widget.ImageView;
import android.widget.RelativeLayout;

public class FloatAim extends Service {

	private boolean checkStatus;
	private View mainView;
	private RelativeLayout miniFloatView;
	private WindowManager windowManager;
	private LayoutParams paramsView;

	public static native void AimbotFOV(boolean value);

	static volatile boolean nativeLoaded;

	static {
		try {
			System.loadLibrary("JavaFloat");
			nativeLoaded = true;
		} catch (UnsatisfiedLinkError e) {
			nativeLoaded = false;
		}
	}

	@Override
	public IBinder onBind(Intent intent) {
		return null;
	}

	// Never restarted on its own: the overlay must not resurrect mid-game.
    @Override
    public int onStartCommand(android.content.Intent intent, int flags, int startId) {
        return START_NOT_STICKY;
    }

	@Override
	public void onCreate() {
		super.onCreate();
		ShowMainView();
	}

	private void ShowMainView() {
		mainView = LayoutInflater.from(this).inflate(R.layout.jfloat_aim, null);
		paramsView = getParaams();
		windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
		windowManager.addView(mainView, paramsView);
		InitShowMainView();
	}

	private WindowManager.LayoutParams getParaams() {
		final WindowManager.LayoutParams params =
			new WindowManager.LayoutParams(LayoutParams.WRAP_CONTENT,
										   LayoutParams.WRAP_CONTENT, getLayoutType(), WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
		params.gravity = Gravity.CENTER | Gravity.CENTER;
		params.x = 0;
		params.y = 0;
		return params;
	}

	private static int getLayoutType() {
		int LAYOUT_FLAG;
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
			LAYOUT_FLAG = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
		} else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
			LAYOUT_FLAG = WindowManager.LayoutParams.TYPE_PHONE;
		} else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
			LAYOUT_FLAG = WindowManager.LayoutParams.TYPE_TOAST;
		} else {
			LAYOUT_FLAG = WindowManager.LayoutParams.TYPE_SYSTEM_ALERT;
		}
		return LAYOUT_FLAG;
	}

	private void InitShowMainView() {
		miniFloatView = mainView.findViewById(R.id.miniFloatMenu);
		RelativeLayout layoutView = mainView.findViewById(R.id.layoutControlView);
		final ImageView myImageView = mainView.findViewById(R.id.imgAimbot);

		layoutView.setOnTouchListener(new View.OnTouchListener() {
				private int initialX;
				private int initialY;
				private float initialTouchX;
				private float initialTouchY;

				@Override
				public boolean onTouch(View v, MotionEvent event) {
					switch (event.getAction()) {
						case MotionEvent.ACTION_DOWN:
							initialX = paramsView.x;
							initialY = paramsView.y;
							initialTouchX = event.getRawX();
							initialTouchY = event.getRawY();
							return true;

						case MotionEvent.ACTION_UP:
							int Xdiff = (int) (event.getRawX() - initialTouchX);
							int Ydiff = (int) (event.getRawY() - initialTouchY);
							if (Xdiff < 5 && Ydiff < 5) {
								if (miniFloatView.getVisibility() == View.VISIBLE) {
									if (!checkStatus) {
										checkStatus = true;
										if (nativeLoaded) try { AimbotFOV(true); } catch (Throwable ignored) {}
										myImageView.animate().rotationBy(0).rotation(-45);
										myImageView.setColorFilter(0xFFa1e36f, PorterDuff.Mode.SRC_ATOP);
									} else {
										checkStatus = false;
										if (nativeLoaded) try { AimbotFOV(false); } catch (Throwable ignored) {}
										myImageView.animate().rotationBy(-45).rotation(0);
										myImageView.setColorFilter(0xFFb5b5b5, PorterDuff.Mode.SRC_ATOP);
									}
								}
							}
							return true;

						case MotionEvent.ACTION_MOVE:
							paramsView.x = initialX + (int) (event.getRawX() - initialTouchX);
							paramsView.y = initialY + (int) (event.getRawY() - initialTouchY);
							windowManager.updateViewLayout(mainView, paramsView);
							return true;
					}
					return false;
				}
			});
	}

	@Override
	public void onDestroy() {
		super.onDestroy();
		checkStatus = false;
		if (nativeLoaded) try { AimbotFOV(false); } catch (Throwable ignored) {}
		if (mainView != null)
			windowManager.removeView(mainView);
	}
}

