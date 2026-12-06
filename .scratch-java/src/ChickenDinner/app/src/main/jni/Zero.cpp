#include <jni.h>
#include <string>
#include "obfuscate.h"
#include "ESP.h"
#include "Hacks.h"
ESP espOverlay;
int type = 1, utype = 2;

extern "C" JNIEXPORT void JNICALL
Java_com_zero_cheat_Overlay_DrawOn(JNIEnv * env, jclass, jobject espView, jobject canvas) {
	espOverlay = ESP(env, espView, canvas);
	if (espOverlay.isValid()) {
		DrawESP(espOverlay, espOverlay.getWidth(), espOverlay.getHeight());
	}
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_zero_cheat_MainActivity_TELEGRAM(JNIEnv * env, jobject thiz) {
	return env->NewStringUTF(OBFUSCATE("https://t.me/NullPter"));
}

extern "C" JNIEXPORT void JNICALL 
Java_com_zero_cheat_Overlay_Close(JNIEnv *, jobject) {
	Close();
}

extern "C" JNIEXPORT void JNICALL
Java_com_zero_cheat_FloatLogo_SettingValue(JNIEnv *, jobject, jint code, jboolean jboolean1) {
	switch ((int)code) {
	case 2:
		isPlayerTeamID = jboolean1;
		break;
	case 3:
		isPlayerDist = jboolean1;
		break;
	case 4:
		isPlayerHealth = jboolean1;
		break;
	case 5:
		isPlayerName = jboolean1;
		break;
	case 6:
		isPlayerHead = jboolean1;
		break;
	case 7:
		isr360Alert = jboolean1;
		break;
	case 8:
		isSkelton = jboolean1;
		break;
	case 9:
		isGrenadeWarning = jboolean1;
		break;
	case 10:
		isEnemyWeapon = jboolean1;
		break;
	case 11:
		if (jboolean1 != 0)
			options.openState = 0;
		else
			options.openState = -1;
		break;
	case 12:
		options.tracingStatus = jboolean1;
		break;
	case 13:
		options.pour = jboolean1;
		break;
	case 14:
		options.isMetroMode = jboolean1;
		break;
	case 15:
		options.isRadar = jboolean1;
		break;
	case 16:
		options.aimAI = jboolean1;
		break;
	case 17:
		options.prediction = jboolean1;
		break;
	case 18:
		options.aimTouch = jboolean1;
		break;
	case 19:
		options.psilent = jboolean1;
		break;
	case 20:
		options.customScope = jboolean1;
		break;
	}
}

extern "C" JNIEXPORT void JNICALL
Java_com_zero_cheat_FloatLogo_SettingMemory(JNIEnv *, jobject, jint code, jboolean is_true) {
	switch ((int)code) {
	case 4:
		request.memory.SmallCrosshair = is_true; // Antiban
		break;
	}
}

extern "C" JNIEXPORT void JNICALL
Java_com_zero_cheat_FloatLogo_SettingValueI(JNIEnv *, jobject, jint code, jint number) {
	switch ((int)code) {
	case 1:
		isPlayerBox = number;
		break;
	case 2:
		isPlayerLine = number;
		break;
	case 3:
		options.aimDist = number;
		break;
	case 4:
		options.aimWhen = number;
		break;
	case 5:
		options.aimSpeed = number;
		break;
	case 6:
		options.aimSmooth = number;
		break;
	case 7:
		options.touchRange = number;
		break;
	case 8:
		options.touchX = number;
		break;
	case 9:
		options.touchY = number;
		break;
	case 10:
		options.aimingSpeed = number;
		break;
	case 11:
		options.recCom = number;
		break;
	case 12:
		options.recCom1 = number;
		break;
	case 13:
		options.recCom2 = number;
		break;
	case 14: case 15: case 16: case 17: case 18: case 19: case 20: case 21: case 22:
		options.recScope[(int)code - 14] = number;
		break;
	}
}

extern "C" JNIEXPORT void JNICALL
Java_com_zero_cheat_FloatAim_AimbotFOV(JNIEnv *, jclass, jboolean isTrue)
{
	if (isTrue)
		options.openState = 0;
	else
		options.openState = -1;
}

extern "C" JNIEXPORT void JNICALL
Java_com_zero_cheat_FloatLogo_WideView(JNIEnv *, jobject, jint view) {
	options.wideView = view;
}

extern "C" JNIEXPORT void JNICALL
Java_com_zero_cheat_FloatLogo_Range(JNIEnv *, jobject, jint range) {
	options.aimingRange = 1 + range;
}

extern "C" JNIEXPORT void JNICALL
Java_com_zero_cheat_FloatLogo_Target(JNIEnv *, jobject, jint target) {
	options.aimbotmode = target;
}

extern "C" JNIEXPORT void JNICALL
Java_com_zero_cheat_FloatLogo_AimBy(JNIEnv *, jobject, jint aimby) {
	options.priority = aimby;
}

extern "C" JNIEXPORT jboolean JNICALL
Java_com_zero_cheat_Overlay_getReady(JNIEnv *, jobject) {
	int sockCheck = 1;
	if (!Create()) {
		perror("Creation failed");
		return false;
	}
	
	setsockopt(sock, SOL_SOCKET, SO_REUSEADDR, &sockCheck, sizeof(int));
	if (!Bind()) {
		perror("Bind failed");
		return false;
	}

	if (!Listen()) {
		perror("Listen failed");
		return false;
	}
	
	if (Accept()) {
		return true;
	}
}