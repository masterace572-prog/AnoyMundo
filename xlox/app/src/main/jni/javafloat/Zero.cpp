// Java floating mode (2.5.0): app-side half of the floating ESP overlay.
//
// This is the Anoy port of the ChickenDinner float template's Zero.cpp. It
// builds libJavaFloat.so, which owns the Unix-socket SERVER ("\0somethingf",
// see socket.h) that the game-side payload (libJava.so, loaded into the game
// by the virtual container) connects to, and forwards every draw call to the
// overlay View's Canvas. The length-prefixed Request/Response protocol in
// struct.h / socket.h is unchanged so existing payloads keep working.
//
// JNI names moved from com.zero.cheat to com.xlox.jfloat; the Telegram/help
// export from the original MainActivity is intentionally gone.

#include <jni.h>
#include <string>
#include <cstdio>
#include "obfuscate.h"
#include "ESP.h"
#include "Hacks.h"

ESP espOverlay;

extern "C" JNIEXPORT void JNICALL
Java_com_xlox_jfloat_Overlay_DrawOn(JNIEnv * env, jclass, jobject espView, jobject canvas) {
	espOverlay = ESP(env, espView, canvas);
	if (espOverlay.isValid()) {
		DrawESP(espOverlay, espOverlay.getWidth(), espOverlay.getHeight());
	}
}

extern "C" JNIEXPORT void JNICALL
Java_com_xlox_jfloat_Overlay_Close(JNIEnv *, jobject) {
	Close();
}

extern "C" JNIEXPORT jboolean JNICALL
Java_com_xlox_jfloat_Overlay_getReady(JNIEnv *, jobject) {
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

	// Serve clients for the lifetime of the service: when the game dies or
	// restarts, the draw loop drops the client and we accept the next one.
	// Returns only when the server socket itself dies (service teardown).
	while (Accept()) {
		g_connected = 1;
		while (g_connected) {
			usleep(150 * 1000);
		}
		CloseClient();
	}
	return false;
}

extern "C" JNIEXPORT jboolean JNICALL
Java_com_xlox_jfloat_Overlay_isConnected(JNIEnv *, jclass) {
	return g_connected ? JNI_TRUE : JNI_FALSE;
}

extern "C" JNIEXPORT void JNICALL
Java_com_xlox_jfloat_FloatMenu_SettingValue(JNIEnv *, jobject, jint code, jboolean jboolean1) {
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
Java_com_xlox_jfloat_FloatMenu_SettingMemory(JNIEnv *, jobject, jint code, jboolean is_true) {
	switch ((int)code) {
	case 4:
		request.memory.SmallCrosshair = is_true; // Antiban
		break;
	}
}

extern "C" JNIEXPORT void JNICALL
Java_com_xlox_jfloat_FloatMenu_SettingValueI(JNIEnv *, jobject, jint code, jint number) {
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
Java_com_xlox_jfloat_FloatAim_AimbotFOV(JNIEnv *, jclass, jboolean isTrue)
{
	if (isTrue)
		options.openState = 0;
	else
		options.openState = -1;
}

extern "C" JNIEXPORT void JNICALL
Java_com_xlox_jfloat_FloatMenu_WideView(JNIEnv *, jobject, jint view) {
	options.wideView = view;
}

extern "C" JNIEXPORT void JNICALL
Java_com_xlox_jfloat_FloatMenu_Range(JNIEnv *, jobject, jint range) {
	options.aimingRange = 1 + range;
}

extern "C" JNIEXPORT void JNICALL
Java_com_xlox_jfloat_FloatMenu_Target(JNIEnv *, jobject, jint target) {
	options.aimbotmode = target;
}

extern "C" JNIEXPORT void JNICALL
Java_com_xlox_jfloat_FloatMenu_AimBy(JNIEnv *, jobject, jint aimby) {
	options.priority = aimby;
}
