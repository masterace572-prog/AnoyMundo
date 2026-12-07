#ifndef STRUCT_H
#define STRUCT_H

#include "support.h"
#include "obfuscate.h"
#include "init.h"

// Wire format: this is the ZERO overlay's protocol (ESP/struct.h in the ZERO
// project). The daemon and the overlay exchange raw structs over the socket,
// so both sides must agree byte-for-byte. Keep this file identical in layout
// to ZERO/app/src/main/jni/ESP/struct.h.

#define maxplayerCount 100
#define maxvehicleCount 50
#define maxitemsCount 400
#define maxgrenadeCount 10
#define maxzonesCount 10
#define maxboxitemsCount 10

struct PlayerBone {
    bool isBone = false;
    Vec2 neck;
    Vec2 cheast;
    Vec2 pelvis;
    Vec2 lSh;
    Vec2 rSh;
    Vec2 lElb;
    Vec2 rElb;
    Vec2 lWr;
    Vec2 rWr;
    Vec2 lTh;
    Vec2 rTh;
    Vec2 lKn;
    Vec2 rKn;
    Vec2 lAn;
    Vec2 rAn;
    Vec2 head;
};

// Precise box from the bone cloud (head/root come in separately because the
// wire PlayerBone layout does not carry the root joint).
inline Vec4 getPrecise(PlayerBone b, Vec2 head, Vec2 root) {
    float minX = 3000.0f;
    float minY = 3000.0f;
    float maxX = 0.0f;
    float maxY = 0.0f;

    float x[40]{};
    PlayerBone n = b;

    int iter = 0;
    x[30] = root.X;
    x[31] = root.Y;
    x[32] = head.X;
    x[33] = head.Y;
    memcpy(&x, &n.neck, 120);

    for (int k = 0; k < 17; k++) {
        minX = std::min(minX, x[iter]);
        minY = std::min(minY, x[iter + 1]);
        maxX = std::max(maxX, x[iter]);
        maxY = std::max(maxY, x[iter + 1]);
        iter += 2;
    }

    return { minX - 5.0f, minY - 5.0f, maxX + 5.0f, maxY + 5.0f };
}

struct PlayerWeapon {
    bool isWeapon = false;
    int id;
    int ammo;
};

enum Mode {
    InitMode = 1,
    ESPMode = 2,
    HackMode = 3,
    StopMode = 4,
};

struct Options {
    int aimbotmode;
    int openState;
    int aimT;
    int aimingState;
    bool ignoreBot;
    bool tracingStatus;
    int priority;
    bool pour;
    int aimingRange;
    int aimingDist;
    int aimingSpeed;
    int touchSpeed;
    int recCompe;
    int aimBullet;
    bool ignoreAi;
    float Smoothing;
    bool InputInversion;
    int touchSize;
    int touchX;
    int touchY;
    int recCompe1;
    int recCompe2;
    float recScope[9];
    bool customScope;
    bool prediction;
    bool rayansyed77;
    bool bypassssss;
    bool crashfixcc;
    bool lololol;
};

struct OtherFeature {
    bool SmallCrosshair;
    bool NoShake;
    bool Aimbot;
    int WideView;
    bool ShowDamage;
    int clothes;
    int bag;
    int helmet;
};

struct Request {
    int Mode;
    Options options;
    OtherFeature otherFeature;
    int ScreenWidth;
    int ScreenHeight;
    Vec2 radarPos;
    float radarSize;
};

struct VehicleData {
    char VehicleName[50];
    float Distance;
    float Fuel;
    float Health;
    Vec3 Location;
};

struct ItemData {
    char ItemName[50];
    float Distance;
    Vec3 Location;
};

struct GrenadeData {
    int type;
    float Distance;
    Vec3 Location;
};

struct ZoneData {
    float Distance;
    Vec3 Location;
};

struct PlayerData {
    char PlayerNameByte[100];
    char PlayerNation[100];
    char PlayerUID[100];
    int TeamID;
    int States;
    float Health;
    float Healthy;
    float Distance;
    bool isBot;
    bool isVisible;
    Vec4 Precise;
    Vec3 HeadLocation;
    Vec2 RadarLocation;
    PlayerWeapon Weapon;
    PlayerBone Bone;
    int StatusPlayer;
    bool rayansyed77;
    bool bypassssss;
    bool crashfixcc;
    bool lololol;
};

struct BoxItemData {
    int itemCount;
    int itemID[50];
    float Distance;
    Vec3 Location;
};

struct Response {
    bool Success;
    bool InLobby;
    int PlayerCount;
    int VehicleCount;
    int ItemsCount;
    int BoxItemsCount;
    int GrenadeCount;
    int ZoneCount;
    float fov;
    bool rayansyed77;
    bool bypassssss;
    bool crashfixcc;
    bool lololol;

    PlayerData Players[maxplayerCount];
    VehicleData Vehicles[maxvehicleCount];
    ItemData Items[maxitemsCount];
    GrenadeData Grenade[maxgrenadeCount];
    ZoneData Zones[maxzonesCount];
    BoxItemData BoxItems[maxboxitemsCount];
};

#endif // STRUCT_H
