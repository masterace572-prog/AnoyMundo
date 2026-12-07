#include "INCLUDE/struct.h"
#include "INCLUDE/CameraView.h"
#include "INCLUDE/Offsets2.h"
#include "INCLUDE/Offsets.h"
#include "INCLUDE/AimTouch.hpp"
#include "INCLUDE/Log.h"

int typeeee = 1;
int32_t gGMemFD = -1;
bool gEnable = false;
bool Trigger = false;
// Updated by : @Armp1337

static Vec2 BuildOffscreenLocation(const FCameraCacheEntry &cameraCache, const Vec3 &enemyPos, float screenWidth, float screenHeight) {
    const Vec3 cameraLoc = cameraCache.POV.Location;
    const float deltaX = enemyPos.X - cameraLoc.X;
    const float deltaY = enemyPos.Y - cameraLoc.Y;
    const float yaw = cameraCache.POV.Rotation.Yaw * (3.14159265358979323846f / 180.0f);
    const float cosYaw = cosf(yaw);
    const float sinYaw = sinf(yaw);

    float relX = deltaY * (-cosYaw) + deltaX * sinYaw;
    float relY = deltaX * (-cosYaw) - deltaY * sinYaw;
    relY = -relY;
    relX = -relX;

    float len = sqrtf((relX * relX) + (relY * relY));
    if (len < 0.001f) {
        return {screenWidth * 0.5f, -32.0f};
    }

    relX /= len;
    relY /= len;

    const float halfW = screenWidth * 0.5f;
    const float halfH = screenHeight * 0.5f;
    const float scale = 1.08f / fmaxf(fabsf(relX), fabsf(relY));
    return {
        halfW + (relX * halfW * scale),
        halfH - (relY * halfH * scale)
    };
}

static bool IsTargetBehindCamera(const FCameraCacheEntry &cameraCache, const Vec3 &enemyPos) {
    const Vec3 cameraLoc = cameraCache.POV.Location;
    const float deltaX = enemyPos.X - cameraLoc.X;
    const float deltaY = enemyPos.Y - cameraLoc.Y;
    const float len = sqrtf((deltaX * deltaX) + (deltaY * deltaY));
    if (len < 0.001f) {
        return false;
    }

    const float yaw = cameraCache.POV.Rotation.Yaw * (3.14159265358979323846f / 180.0f);
    const float cosYaw = cosf(yaw);
    const float sinYaw = sinf(yaw);
    const float dirX = deltaX / len;
    const float dirY = deltaY / len;
    const float dot = (cosYaw * dirX) + (sinYaw * dirY);
    return dot < 0.0f;
}

FRotator RotatorRotation(Vec3 camera, Vec3 xyz) {
    Vec3 vecDelta = Vec3((camera.X - xyz.X), (camera.Y - xyz.Y), (camera.Z - xyz.Z));
    float hyp = sqrt(vecDelta.X * vecDelta.X + vecDelta.Y * vecDelta.Y);

    FRotator ViewAngles = FRotator();
    ViewAngles.Pitch = -(float) atan(vecDelta.Z / hyp) * (float) (180.0f / PI);
    ViewAngles.Yaw = (float) atan(vecDelta.Y / vecDelta.X) * (float) (180.0f / PI);
    ViewAngles.Roll = (float) 0;

    if (vecDelta.X >= 0.0f)
        ViewAngles.Yaw += 180.0f;

    return ViewAngles;
}

struct Vec2 GetBonePosToScreen(uintptr_t pBase, int bones, CameraView &cameraView) {
    Vec2 zero{};
    uintptr_t meshAddr = getA(pBase + OffsetsAll64::Mesh);
    if (!isValid64(meshAddr))
        return zero;
    uintptr_t boneAddr = getA(meshAddr + OffsetsAll64::MinLOD);
    if (!isValid64(boneAddr))
        return zero;
    struct D3DMatrix baseMatrix = getOMatrix(meshAddr + OffsetsGame::FixAttachInfoList);
    struct D3DMatrix oMatrix = getOMatrix(boneAddr + (bones) * 48);
    return World2ScreenMain(cameraView, mat2Cord(oMatrix, baseMatrix));
}

struct Vec3 GetBoneFromIndx(uintptr_t actor, int idx) {
    Vec3 zero{};
    uintptr_t meshAddr = getA(actor + OffsetsAll64::Mesh);
    if (!isValid64(meshAddr))
        return zero;
    uintptr_t boneAddr = getA(meshAddr + OffsetsAll64::MinLOD);
    if (!isValid64(boneAddr))
        return zero;
    struct D3DMatrix baseMatrix = getOMatrix(meshAddr + OffsetsGame::FixAttachInfoList);
    struct D3DMatrix oMatrix = getOMatrix(boneAddr + (idx * 48));
    return mat2Cord(oMatrix, baseMatrix);
}

static struct D3DMatrix getOMatrixScaled(uintptr_t boneAddr, float factor) {
    float matrix[11]{};
    vm_readv(boneAddr, matrix, sizeof(matrix));

    struct Vec4 rot{};
    rot.X = matrix[0];
    rot.Y = matrix[1];
    rot.Z = matrix[2];
    rot.W = matrix[3];

    struct Vec3 translation{};
    translation.X = matrix[4];
    translation.Y = matrix[5];
    translation.Z = matrix[6];

    struct Vec3 scale{};
    scale.X = matrix[8] * factor;
    scale.Y = matrix[9] * factor;
    scale.Z = matrix[10] * factor;

    return ToMatrixWithScale(translation, scale, rot);
}

PlayerWeapon getPlayerWeapon(uintptr_t base) {
    PlayerWeapon current{};

    uintptr_t weaponManager = getA(base + OffsetsAll64::WeaponManagerComponent);
    if (!isValid64(weaponManager)) {
        return current;
    }

    uintptr_t currentWeapon = getA(weaponManager + OffsetsAll64::CurrentWeaponReplicated);
    if (!isValid64(currentWeapon)) {
        return current;
    }

    uintptr_t weaponEntity = getA(currentWeapon + OffsetsAll64::WeaponEntityComp);
    if (!isValid64(weaponEntity)) {
        return current;
    }

    int weaponId = getI(weaponEntity + OffsetsAll64::WeaponId);
    int ammo = getI(currentWeapon + OffsetsAll64::CurBulletNumInClip);
    if (weaponId <= 0 && ammo <= 0) {
        return current;
    }

    current.isWeapon = true;
    current.id = weaponId > 0 ? weaponId : 0;
    current.ammo = ammo > 0 ? ammo : 0;
    return current;
}


PlayerBone getPlayerBone(uintptr_t pBase, CameraView &cameraView, bool isTrainingModel, bool isMetroMode) {
    PlayerBone b;
    b.isBone = true;
    int bones[16] = {6, 5, 4, 1, 12, 33, 13, 34, 14, 35, 53, 57, 54, 58, 55, 59};
    if (isMetroMode) {
        int metroBones[16] = {6, 5, 4, 1, 8, 14, 9, 15, 10, 16, 19, 22, 20, 23, 21, 24};
        std::copy(std::begin(metroBones), std::end(metroBones), std::begin(bones));
    }else if (isTrainingModel) {
        int trainingBones[16] = {6, 5, 4, 1, 14, 35, 15, 36, 16, 37, 55, 59, 56, 60, 57, 61};
        std::copy(std::begin(trainingBones), std::end(trainingBones), std::begin(bones));
    }
    b.head = GetBonePosToScreen(pBase, bones[0], cameraView);
    b.neck = GetBonePosToScreen(pBase, bones[1], cameraView);
    b.cheast = GetBonePosToScreen(pBase, bones[2], cameraView);
    b.pelvis = GetBonePosToScreen(pBase, bones[3], cameraView);
    b.lSh = GetBonePosToScreen(pBase, bones[4], cameraView);
    b.rSh = GetBonePosToScreen(pBase, bones[5], cameraView);
    b.lElb = GetBonePosToScreen(pBase, bones[6], cameraView);
    b.rElb = GetBonePosToScreen(pBase, bones[7], cameraView);
    b.lWr = GetBonePosToScreen(pBase, bones[8], cameraView);
    b.rWr = GetBonePosToScreen(pBase, bones[9], cameraView);
    b.lTh = GetBonePosToScreen(pBase, bones[10], cameraView);
    b.rTh = GetBonePosToScreen(pBase, bones[11], cameraView);
    b.lKn = GetBonePosToScreen(pBase, bones[12], cameraView);
    b.rKn = GetBonePosToScreen(pBase, bones[13], cameraView);
    b.lAn = GetBonePosToScreen(pBase, bones[14], cameraView);
    b.rAn = GetBonePosToScreen(pBase, bones[15], cameraView);
    return b;
}

static inline int ResolveAimBoneIndex(int aimFor, bool /*isTrainingModel*/, bool /*isMetroMode*/) {
    if (aimFor == 1) {
        return 6; // Head
    }
    if (aimFor == 2) {
        return 4; // Chest / upper torso
    }
    return 1; // Waist / pelvis
}

static inline bool IsAimActivationActive(int aimWhen, bool isADS, bool isFiring) {
    if (aimWhen == 1) {
        return isADS;
    }
    if (aimWhen == 2) {
        return isFiring;
    }
    return (isADS || isFiring);
}

struct PawnComponent {
    uintptr_t Controller;
    PawnComponent (uintptr_t pBase) {
        Controller = getA(pBase + OffsetsAll64::Controller);
    }
    void setShowDamage() {
        Write(Controller + OffsetsAll64::GameReplayType, "2", TYPE_DWORD);
    }
    bool isValid() {
        return (Controller != 0);
    }
};

struct ShootWeaponBase {
    uintptr_t FromBase;
    uintptr_t Base;
    uintptr_t ShootWeaponEntity;
    uintptr_t CurrentVehicle;
    int bIsWeaponFiring;

    ShootWeaponBase(uintptr_t pBase) {
        FromBase = getA(pBase + OffsetsAll64::WeaponManagerComponent);
        Base = getA(FromBase + OffsetsAll64::CurrentWeaponReplicated);
        ShootWeaponEntity = getA(Base + OffsetsAll64::ShootWeaponEntityComp);
        bIsWeaponFiring = getI(pBase + OffsetsAll64::bIsWeaponFiring);
        CurrentVehicle = getA(pBase + OffsetsAll64::CurrentVehicle);

    }

    void bypassBT() {
        // Updated by : @Armp1337
    }   
    
    bool isFiring() const {
        return (bIsWeaponFiring != 0);
    }

    bool isValid() const {
        return (Base != 0);
    }
};

struct SceneComponent {
    uintptr_t CameraComponent;
    SceneComponent(uintptr_t pBase) {
        CameraComponent = getA(pBase + OffsetsAll64::ThirdPersonCameraComponent);
    }
    void setWideView(float fov) {
        if (getI(CameraComponent + OffsetsAll64::FieldOfView) != 0.0) {
            Write(CameraComponent + OffsetsAll64::FieldOfView, std::to_string(fov).c_str(), TYPE_FLOAT);
        }
    }
    bool isValid() const {
        return (CameraComponent != 0);
    }
};

void CheckPackage()
{
  
    if (!isapkrunning("Updated by : @Armp1337") &&
        !isapkrunning("Updated by : @Armp1337") &&
        !isapkrunning("Updated by : @Armp1337") &&
      !isapkrunning("Updated by : @Armp1337") &&
        !isapkrunning("Updated by : @Armp1337"))
    {
  
        exit(1);
    }
}

int main(int argc, char **argv) {
	//CheckPackage();
    if (!Create()) {
        perror("Creation Failed");
        return 0;
    }
    if (!Connect()) {
        perror("Connection Failed");
        return 0;
    }
    // The ZERO host passes the hosted game's real PID as argv[1] - the
    // container virtualizes /proc/self/cmdline, so a name scan can miss.
    pid = 0;
    if (argc > 1) {
        pid = atoi(argv[1]);
        typeeee = 3; // BGMI branch offsets when the host hands us the PID
    }
    if (pid <= 0)
    pid = getPid("com.tencent.ig");
    typeeee = 1;
    if (pid == 0) {
        pid = getPid("com.pubg.krmobile");
        typeeee = 1;
        if (pid == 0) {
            pid = getPid("com.vng.pubgmobile");
            typeeee = 2;
            if (pid == 0) {
                pid = getPid("com.rekoo.pubgm");
                typeeee = 1;
                if (pid == 0) {
                    pid = getPid("com.pubg.imobile");
                    typeeee = 3;
                    if (pid == 0) {
                        printf("\nGame is not running");
                        Close();
                        return 0;
                    }
                }
            }
        }
    }

    uintptr_t base = getBase();
    Request request{};
    char lj[64];
    sprintf(lj, "/proc/%d/mem", pid);
    gGMemFD = open(lj, O_RDWR);
    lseek(gGMemFD, 0, SEEK_SET);
    OffsetsAll64::GameType64(typeeee);
    OffsetsGame::GameOffset(typeeee);
    OffsetsAllBt64::GameType64(typeeee);
    using namespace OffsetsAllBt64;

    bool aimbot = true;
    bool aimKnoced = false;
    bool isAvlive = true;
    bool aimAI = true;
    bool checkWideView = false;
    bool clothesskin = false;
    bool isShowDamage = false;
    bool predicitionaim = true;

    int aimBy = 1, aimFor = 1, aimWhen = 3;
    bool firing = false, ads = false, adsfiring = false, trigger = false;
    float aimRadius = 200, aimDist = 50, aimSpeed = 660, recCom = 50, RadarSize = 0;
    FRotator aimRotation;
    Vec3 pointingAngle;
    uint64_t cameraManager;
    struct Vec3 cam;
    uint64_t yawPitch = 0;
    float xy0, xy1;
    float timeToTravel;
    struct Vec2 RadarPosition = {static_cast<float>(width / 4), static_cast<float>(height / 4)};
    struct Vec3 sex,predicted, bonePos, velocity, MyPos, ObjPos, targetLoc, targetLocBt, targetAimTouch;
    struct D3DMatrix vMat;
    int isBack = 0, type = 69;
    int changed = 1;
    int myteamID = 101;
    char loaded[0x4000], loadedpn[20];
    char weaponData[100], name[100];
    int weaponID = 0;
    FVector3D targetLocked;
    FMinimalViewInfo POV = FMinimalViewInfo();
    struct FCameraCacheEntry CameraCache;
    Response response{};
    Response emptyResponse{};
    uintptr_t FromBase;
    uintptr_t Base;
    uintptr_t ShootWeaponEntity;
    uintptr_t CameraComponent;
    int bIsWeaponFiring;
    static bool psilent_aim_patch = false;
    struct Vec2 headPos, rootPos;
    bool psilent_aim = false;
    bool customScope = false;
    bool isVisibility = false;
    float recScope[9] = {};
    uintptr_t slot = 0;
    uintptr_t weaponSlot = 0;
    int recCom2 = 35, recoilTouch = 35;
    int recCom1 = 35;
    bool showdamage = false;
    uintptr_t gname_buff[30];
    pthread_t aim_thread;
    pthread_create(&aim_thread, NULL, AimBotAuto, NULL);


    while ((receive((void *) &request) > 0)) {

        auto uWorld = getA(getA(base + OffsetsGame::GWorld) - 0x20);
        auto level = getA(uWorld + OffsetsAll64::PersistentLevel);
        auto playerController = getA(getA(getA(uWorld + OffsetsAll64::NetDriver) +
                                          OffsetsAll64::ServerConnection) +
                                     OffsetsAll64::PlayerController);
        auto uMyObject = getA(
                playerController + OffsetsAll64::STExtraBaseCharacter);
        auto gname = getA(getA(base + OffsetsGame::GNames) + OffsetsGame::GnamePtr);
        auto CameraManager = getA(
                playerController + OffsetsAll64::PlayerCameraManager);
        auto LocalPlayer = getA(playerController + OffsetsAll64::AcknowledgedPawn);


        FMinimalViewInfo POV = FMinimalViewInfo();
        FCameraCacheEntry CameraCache = FCameraCacheEntry();

        if (CameraManager) {
            CameraCache = Read<FCameraCacheEntry>(
                    CameraManager + OffsetsAll64::CameraCache);
            POV = CameraCache.POV;
        }

        if (request.Mode == InitMode) {
            height = request.ScreenHeight;
            width = request.ScreenWidth;

            aimRadius = (float) request.options.aimingRange;
            aimDist = request.options.aimingDist > 0 ? (float) request.options.aimingDist : 600.0f;
            aimSpeed = request.options.aimingSpeed > 0 ? (float) request.options.aimingSpeed : 0.0f;
            aimFor = request.options.aimbotmode;
            aimWhen = (request.options.aimingState >= 1 && request.options.aimingState <= 3) ? request.options.aimingState : 3;
            aimBy = request.options.priority;
            aimKnoced = request.options.pour;
            aimAI = !request.options.ignoreAi;
            recCom = (float) request.options.recCompe;
            aimbot = request.options.openState == 0;
            predicitionaim = request.options.prediction;
            gEnable = request.options.aimBullet == 0;

            aimTouch.store(request.options.aimT == 0);
            ScrWidth.store(request.ScreenWidth);
            ScrHeight.store(request.ScreenHeight);
            aimSmooth.store(request.options.Smoothing > 0 ? request.options.Smoothing : 18.0f);
            touchRange.store(request.options.touchSize > 0 ? (float) request.options.touchSize : 300.0f);
            touchX.store(request.options.touchX > 0 ? (float) request.options.touchX : 650.0f);
            touchY.store(request.options.touchY > 0 ? (float) request.options.touchY : 1400.0f);
            ChargingPortLeft.store(false);
            aimingSpeed.store(request.options.touchSpeed > 0 ? (float) request.options.touchSpeed : 20.0f);
            for (int i = 0; i < 9; ++i) recScope[i] = request.options.recScope[i];
            recCom1 = request.options.recCompe1 > 0 ? request.options.recCompe1 : 35;
            recCom2 = request.options.recCompe2 > 0 ? request.options.recCompe2 : 35;
            customScope = request.options.customScope;

            RadarPosition = {static_cast<float>(request.ScreenWidth / 4), static_cast<float>(request.ScreenHeight / 4)};
            RadarSize = 0.0f;

            isSmallCrosshair = request.otherFeature.SmallCrosshair;
            isWideView = request.otherFeature.WideView;
            isClothes = 0;
            isBag = 0;
            isHelmet = 0;
        }

        response.Success = false;
        response.InLobby = true;
        response.PlayerCount = 0;
        response.VehicleCount = 0;
        response.ItemsCount = 0;
        response.GrenadeCount = 0;
        response.BoxItemsCount = 0;
        bool inLobby = false;
        firing = false;
        ads = false;
        targetAimTouch = Vec3::Zero();

        auto ActorArray = Read<TArray<uint64_t>>(DecryptActorsArray64(level, 0xA0, 0x448));
        strcpy(loaded, "");
        float nearest = -1.0f;
        for (int i = 0; i < ActorArray.count; i++) {
            uintptr_t pBase = ActorArray[i];

            if (!isValid64(pBase))
                continue;
            if (getI(pBase + SIZE) != 8)
                continue;


            cameraView = getCameraView(
                    getA(playerController + OffsetsAll64::PlayerCameraManager) +
                    OffsetsAll64::CameraCache + OffsetsAll64::POV);
            MyPos = cameraView.Location;

          getGNameRes(gname, pBase, name);
			if (strlen(name) < 5)
				continue;

            if (strstr(name, "Lobby") || strstr(name, "Lobby_") || strstr(name, "_Lobby")) {
                inLobby = true;
            }

            if (strstr(name, "BP_PlayerPawn") || strstr(name, "BP_PlayerCharacter") || strstr(name, "CharacterModelTaget") || strstr(name, "BP_CharacterModelTaget_C") || strstr(name, "BP_PlayerCharacter_Mecha") || strstr(name, "BP_PlayerPawn_ST_C") || strstr(name, "BP_PlayerPawn_HT_AI_C") || strstr(name, "BP_PlayerPawn_ST_AI_C") || strstr(name, "PlanET_FakePlayer")) {
                if (getI(pBase + OffsetsAll64::bDead))
                    continue;
                if (response.PlayerCount >= maxplayerCount)
                    continue;

                uintptr_t meshCheck = getA(pBase + OffsetsAll64::Mesh);
                if (!isValid64(meshCheck))
                    continue;

                vm_readv(pBase + OffsetsAll64::Health, healthbuff, sizeof(healthbuff));

                PlayerData *data = &response.Players[response.PlayerCount];
                memset(data, 0, sizeof(PlayerData));
                data->Health = (healthbuff[1] > 0.0f) ? (healthbuff[0] / healthbuff[1] * 100.0f) : 0.0f;
                if (data->Health < 0.0f) data->Health = 0.0f;
                if (data->Health > 100.0f) data->Health = 100.0f;
                data->TeamID = getI(pBase + OffsetsAll64::TeamID);
                uintptr_t me = getI(pBase + OffsetsAll64::Role);
                bool aiFlag = false;
                vm_readv(pBase + OffsetsAll64::bIsAI, &aiFlag, sizeof(aiFlag));
                bool isTrainingModel = strstr(name, "CharacterModelTaget") || strstr(name, "BP_PlayerCharacter_Mecha") || strstr(name, "Target") || strstr(name, "Training");
                bool isMetroMode = strstr(name, "PlayerPawn_TPlanAI");

                if (me == 258) {

                    if (aimbot || aimTouch.load()) {
                        uintptr_t control = getA(pBase + OffsetsAll64::STPlayerController);
                        cameraManager = getA(control + OffsetsAll64::PlayerCameraManager);

                        firing = false;
                        ads = false;

                        vm_readv(pBase + OffsetsAll64::bIsWeaponFiring, &firing, 1);
                        vm_readv(pBase + OffsetsAll64::bIsGunADS, &ads, 1);
                        adsfiring = (ads && firing);
                    } else {
                        firing = false;
                        ads = false;
                        adsfiring = false;
                    }

                    if (gEnable) {
                        if (aimWhen == 3) {
                            Trigger = true;
                        } else if (aimWhen == 1) {
                            Trigger = Read<bool>(pBase + OffsetsAll64::bIsWeaponFiring); //SCOPE
                        } else if (aimWhen == 2) {
                            Trigger = !Read<bool>(pBase + OffsetsAll64::bIsGunADS); //NO SCOPE
                        }
                    }

                    slot = getI(FromBase + OffsetsAll64::CurUseWeaponLogicSocketRep);
                    ShootWeaponBase shootWeaponBase(pBase);
                    
                    if (shootWeaponBase.isValid()) {
                        shootWeaponBase.bypassBT();

                        
                        if (isSmallCrosshair) { //Antiban
                            shootWeaponBase.bypassBT();
                        }
                        
                      }                                                                  
     
                    SceneComponent sceneComponent(pBase);
                    if (sceneComponent.isValid()) {
                        if (isWideView == 0 && checkWideView) {
                            checkWideView = false;
                            sceneComponent.setWideView(85.0f);
                        } else if (isWideView >= 1 && isWideView <= 8) {
                            checkWideView = true;
                            static const float fovValues[] = {85.0f, 90.0f, 95.0f, 100.0f, 110.0f, 120.0f, 130.0f, 140.0f};
                            if (isWideView < sizeof(fovValues) / sizeof(fovValues[0])) {
                                sceneComponent.setWideView(fovValues[isWideView]);
                            }
                        }
                    }

                    myteamID = data->TeamID;
                    continue;

                    if (data->Health > 100)
                        continue;

                } else if (me != 257 && me != 0 && me != 1 && !isTrainingModel && !aiFlag)
                    continue;
                if (!isTrainingModel && !aiFlag && data->TeamID == myteamID && myteamID <= 100)
                    continue;

                intptr_t Mesh = meshCheck;
                uintptr_t LocalMesh = getA(LocalPlayer + OffsetsAll64::Mesh);
                isVisibility = true;
                if (isValid64(LocalMesh)) {
                    float EntityRenderTime = getF(Mesh + OffsetsAll64::LastRenderTime);
                    float LocalRenderTime = getF(LocalMesh + OffsetsAll64::LastRenderTime);
                    isVisibility = (EntityRenderTime == LocalRenderTime);
                }

                uintptr_t rootComp = getA(pBase + OffsetsAll64::RootComponent);
                Vec3 rootWorld{};
                if (isValid64(rootComp)) {
                    vm_readv(rootComp + OffsetsGame::Position, &rootWorld, sizeof(rootWorld));
                }

                Vec3 headWorld = GetBoneFromIndx(pBase, 6);
                Vec3 pelvisWorld = GetBoneFromIndx(pBase, 1);
                Vec3 headScreen = World2Screen(cameraView, headWorld);
                Vec3 pelvisScreen3D = World2Screen(cameraView, pelvisWorld);
                Vec3 rootScreen3D = World2Screen(cameraView, rootWorld);

                bool headOk = (headScreen.Z != 1.0f);
                bool pelvisOk = (pelvisScreen3D.Z != 1.0f);
                bool rootOk = (rootScreen3D.Z != 1.0f);

                Vec3 radarWorld = headOk ? headWorld : (rootOk ? rootWorld : pelvisWorld);
                Vec2 visibleLocation = rootOk ? Vec2{rootScreen3D.X, rootScreen3D.Y}
                                            : (headOk ? Vec2{headScreen.X, headScreen.Y}
                                                      : Vec2{pelvisScreen3D.X, pelvisScreen3D.Y});

                auto isValidPosition = [](const Vec2 &location) -> bool {
                    return (location.X < width && location.Y < height && location.X > 0 && location.Y > 0);
                };

                const bool targetBehind = IsTargetBehindCamera(CameraCache, radarWorld);
                if (targetBehind) {
                    Vec2 off = BuildOffscreenLocation(CameraCache, radarWorld, static_cast<float>(width), static_cast<float>(height));
                    data->HeadLocation = Vec3(off.X, off.Y, 0.0f);
                } else {
                    // ZERO draws from HeadLocation: screen x/y plus the
                    // behind-camera flag in z (1.0f = do not draw).
                    data->HeadLocation = headScreen;
                }
                data->Distance = getDistance(MyPos, radarWorld);
                data->isVisible = isVisibility;
                data->Healthy = data->Health;

                bool canBuildSkeleton = isValidPosition(visibleLocation);
                if (canBuildSkeleton) {
                    data->Bone = getPlayerBone(pBase, cameraView, isTrainingModel, isMetroMode);

                    uintptr_t boneMesh = getA(pBase + OffsetsAll64::Mesh);
                    if (isValid64(boneMesh)) {
                        uintptr_t boneArray = getA(boneMesh + OffsetsAll64::MinLOD);
                        if (isValid64(boneArray)) {
                            Vec3 preciseHeadWorld = mat2Cord(getOMatrixScaled(boneArray + (6 * 48), 1.15f), getOMatrixScaled(boneMesh + OffsetsGame::FixAttachInfoList, 1.15f));
                            Vec2 preciseHead = World2ScreenMain(cameraView, preciseHeadWorld);
                            Vec2 preciseRoot = GetBonePosToScreen(pBase, 0, cameraView);
                            data->Precise = getPrecise(data->Bone, preciseHead, preciseRoot);
                        }
                    }
                }

                data->RadarLocation = World2RadarRound(CameraCache, radarWorld, RadarPosition, RadarSize);

                if (data->Distance > 800.0f)
                    continue;

                if (getA(pBase + 0x9e9) != 0) {
                    vm_readv(pBase + 0x9e9, &data->isBot, sizeof(data->isBot));
                } else if (getA(pBase + 0x9d0) != 0) {
                    vm_readv(pBase + 0x9d0, &data->isBot, sizeof(data->isBot));
                }

                float nearDeathBreath = 0.0f;
                vm_readv(pBase + OffsetsAll64::NearDeathBreath, &nearDeathBreath, sizeof(nearDeathBreath));

                data->isBot = aiFlag;

                bool isKnocked = (data->Health <= 0.1f && nearDeathBreath > 0.1f);

                if (isTrainingModel) {
                    data->isBot = true;
                    isKnocked = false;
                }

                memset(data->PlayerNameByte, 0, sizeof(data->PlayerNameByte));
                strcpy(data->PlayerNameByte, data->isBot ? "BOT" : "Enemy");
                data->Weapon.id = 0;
                data->Weapon.ammo = 0;

                if (!data->isBot) {
                    uintptr_t namePtr = getA(pBase + OffsetsAll64::PlayerName);
                    if (isValid64(namePtr)) {
                        const char *nm = getNameByte(namePtr);
                        if (nm) {
                            strncpy(data->PlayerNameByte, nm, sizeof(data->PlayerNameByte) - 1);
                            data->PlayerNameByte[sizeof(data->PlayerNameByte) - 1] = '\0';
                            if (strlen(data->PlayerNameByte) < 2)
                                strcpy(data->PlayerNameByte, "Enemy");
                        }
                    }
                } else {
                    strcpy(data->PlayerNameByte, "BOT");
                }
                data->Weapon = {};
                if (isValid64(pBase)) {
                    data->Weapon = getPlayerWeapon(pBase);
                }
                if (data->Weapon.id < 0) data->Weapon.id = 0;
                if (data->Weapon.ammo < 0) data->Weapon.ammo = 0;

                if (response.PlayerCount >= maxplayerCount)
                    continue;
                if (headScreen.Z != 1.0f && (aimKnoced || !isKnocked) && data->Distance <= aimDist && isVisibility == 1 && (aimAI || !data->isBot) && (aimbot || gEnable || aimTouch.load()))
                {
                    float centerDist = sqrt((headScreen.X - width / 2) * (headScreen.X - width / 2) + (headScreen.Y - height / 2) * (headScreen.Y - height / 2));
                    if (centerDist < aimRadius)
                    {
                        if (aimBy != 1)
                            centerDist = data->Distance;
                        if (nearest > centerDist || nearest < 0)
                        {
                            nearest = centerDist;

                            const int aimBoneIndex = ResolveAimBoneIndex(aimFor, isTrainingModel, isMetroMode);
                            targetLoc = GetBoneFromIndx(pBase, aimBoneIndex);

                            if (!std::isfinite(targetLoc.X) || !std::isfinite(targetLoc.Y) || !std::isfinite(targetLoc.Z) ||
                                (targetLoc.X == 0.f && targetLoc.Y == 0.f && targetLoc.Z == 0.f)) {
                                targetLoc = GetBoneFromIndx(pBase, 6);
                            }

                            if(predicitionaim && aimSpeed > 0) {
                                uintptr_t MovementComponent = getA(pBase + OffsetsAll64::CharacterMovement);
                                uintptr_t CurrentVehicle = getA(pBase + OffsetsAll64::CurrentVehicle);
                                const float Dist = getDistance(MyPos, targetLoc);
                                const auto timeToTravel = Dist / aimSpeed;

                                if (isValid64(CurrentVehicle)) {
                                    Vec3 LinearVelocity = getVec3(CurrentVehicle + OffsetsAll64::ReplicatedMovement);
                                    targetLoc = Add_VectorVector(targetLoc, Multiply_VectorFloat(LinearVelocity, timeToTravel));
                                } else if (isValid64(MovementComponent)) {
                                    auto Velocity = getVec3(MovementComponent + OffsetsAll64::Velocity);
                                    targetLoc = Add_VectorVector(targetLoc, Multiply_VectorFloat(Velocity, timeToTravel));
                                }
                            }

                            if (psilent_aim_patch && gEnable) {
                                targetLocBt = targetLoc;
                                iovec iov{&targetLocBt, sizeof(targetLocBt)};
                                if (syscall(SYS_pwritev, gGMemFD, &iov, 1, base  + ps_Global_TargetFunc + ps_ShellCode_Aim3DPosition, 0) == sizeof(targetLocBt)){
                                    psilent_aim=true;
                                }
                            }

                            if(aimTouch.load()) {
                                targetAimTouch = World2Screen(cameraView, targetLoc);
                                const float centerX = width * 0.5f;
                                const float centerY = height * 0.5f;
                                const float deltaX = targetAimTouch.X - centerX;
                                const float deltaY = targetAimTouch.Y - centerY;
                                const float Dist = sqrtf((deltaX * deltaX) + (deltaY * deltaY));
                                const float scope = cameraView.FOV;
                                float ok = 0.f;

                                if (Dist > 350.f)
                                    ok = Dist / 5.f;
                                else if (Dist > 270.f)
                                    ok = Dist / 8.f;
                                else if (Dist > 180.f)
                                    ok = Dist / 16.f;
                                else if (Dist > 80.f)
                                    ok = 1.f;

                                if(slot == 2) {
                                    recoilTouch = 0;
                                    if(firing) {
                                        recoilTouch = recCom2;
                                    }
                                } else {
                                    recoilTouch = 0;
                                    if(firing) {
                                        recoilTouch = recCom1;
                                    }
                                }
                                if(!customScope) {
                                    targetAimTouch.Y += GetPitch(scope,recoilTouch,ok);
                                } else {
                                    targetAimTouch.Y += GetPitchCustom(scope,recoilTouch,ok,recScope);
                                }

                            }
                            cam = getVec3(cameraManager + OffsetsAll64::CameraCache + 0x10 + 0x0);
                            pointingAngle = CalcMousePos(targetLoc,cam);
                            pointingAngle.Y -= recCom / 100;
                        }
                    }
                }

                response.PlayerCount++;
            } else if (strstr(name, "VH") || (strstr(name, "PickUp_") && !strstr(name, "BP")) || strstr(name, "Rony") || strstr(name, "Mirado") || strstr(name, "LadaNiva") || strstr(name, "AquaRail")) {
                VehicleData* data = &response.Vehicles[response.VehicleCount];
                vm_readv(getA(pBase + OffsetsAll64::RootComponent) + OffsetsGame::Position, &ObjPos, sizeof(ObjPos));
                uintptr_t Vehicle = getA(pBase + OffsetsAll64::VehicleCommon);
                Vec3 vehicleScreen = World2Screen(cameraView, ObjPos);
                data->Location = {vehicleScreen.X, vehicleScreen.Y, vehicleScreen.Z};
                if (vehicleScreen.Z == 1.0f || vehicleScreen.X > width + 200 || vehicleScreen.X < -200)
                    continue;
                data->Distance = getDistance(MyPos, ObjPos);
                data->Fuel = getF(Vehicle + OffsetsAll64::VFuel) * 100 / getF(Vehicle + OffsetsAll64::VFuelMax);
                data->Health = getF(Vehicle + OffsetsAll64::VHealth) * 100 / getF(Vehicle + OffsetsAll64::VHealthMax);
                strcpy(data->VehicleName, name);
                if (response.VehicleCount >= maxvehicleCount) {
                    continue;
                }
                response.VehicleCount++;
            } else if (strstr(name, "Pickup_C") || strstr(name, "PickUp") || strstr(name, "BP_Ammo") || strstr(name, "BP_QK") || strstr(name, "Wrapper")) {
                ItemData *data = &response.Items[response.ItemsCount];
                vm_readv(getA(pBase + OffsetsAll64::RootComponent) + OffsetsGame::Position,
                         &ObjPos, sizeof(ObjPos));
                Vec3 itemScreen = World2Screen(cameraView, ObjPos);
                data->Location = {itemScreen.X, itemScreen.Y, itemScreen.Z};
                if (itemScreen.Z == 1.0f || itemScreen.X > width + 100 ||
                    itemScreen.X < -50)
                    continue;
                data->Distance = getDistance(MyPos, ObjPos);
                if (data->Distance > 1000.0f)
                    continue;
                strcpy(data->ItemName, name);
                if (response.ItemsCount >= maxitemsCount)
                    continue;
                response.ItemsCount++;
            }else if (strstr(name, "AirDropPlane") || strstr(name, "PlayerDeadInventoryBox_C") || strstr(name, "AirDropBox") || strstr(name, "AirDropSpacecraft")) {
                ItemData *data = &response.Items[response.ItemsCount];
                vm_readv(getA(pBase + OffsetsAll64::RootComponent) + OffsetsGame::Position,
                         &ObjPos, sizeof(ObjPos));
                Vec3 dropScreen = World2Screen(cameraView, ObjPos);
                data->Location = {dropScreen.X, dropScreen.Y, dropScreen.Z};
                if (dropScreen.Z == 1.0f || dropScreen.X > width + 100 ||
                    dropScreen.X < -50)
                    continue;
                data->Distance = getDistance(MyPos, ObjPos);
                strcpy(data->ItemName, name);
                if (response.ItemsCount >= maxitemsCount)
                    continue;
                response.ItemsCount++;
            } else if (strstr(name, "BP_Projectile_FragGrenade_C") || strstr(name, "BP_Grenade_Burn_C") || strstr(name, "BP_Projectile_BurnGrenade_C") || strstr(name, "BP_Projectile_StunGrenade_C") || strstr(name, "BP_Projectile_SmokeBomb_C")) {                       

                GrenadeData *data = &response.Grenade[response.GrenadeCount];
                vm_readv(getA(pBase + OffsetsAll64::RootComponent) + OffsetsGame::Position,
                         &ObjPos, sizeof(ObjPos));
                Vec3 grenadeScreen = World2Screen(cameraView, ObjPos);
                data->Location = {grenadeScreen.X, grenadeScreen.Y, grenadeScreen.Z};
                data->Distance = getDistance(MyPos, ObjPos);
                if (data->Distance > 150.0f)
                    continue;
                if (strstr(name, "BP_Projectile_FragGrenade_C") || strstr(name, "FragGrenade") || strstr(name, "Shoulei"))
                    data->type = 1;
                else if (strstr(name, "BP_Grenade_Burn_C") || strstr(name, "BP_Projectile_BurnGrenade_C") || strstr(name, "Burn"))
                    data->type = 2;
                else if (strstr(name, "BP_Projectile_StunGrenade_C") || strstr(name, "Stun"))
                    data->type = 3;
                else if (strstr(name, "BP_Projectile_SmokeBomb_C") || strstr(name, "Smoke"))
                    data->type = 4;
                else
                    data->type = 1;
				if (response.GrenadeCount >= maxgrenadeCount)
				{
					continue;
				}
				response.GrenadeCount++;
			} 
					
            
            if (strstr(name, "PickUpListWrapperActor") || strstr(name, "AirDropListWrapperActor")) {
                BoxItemData *data = &response.BoxItems[response.BoxItemsCount];
                vm_readv(getA(pBase + OffsetsAll64::RootComponent) + OffsetsGame::Position, &ObjPos, sizeof(ObjPos));
                Vec3 boxScreen = World2Screen(cameraView, ObjPos);
                data->Location = {boxScreen.X, boxScreen.Y, boxScreen.Z};
                if (boxScreen.Z == 1.0f || boxScreen.X > width + 100 || boxScreen.X < -50)
                    continue;
                float boxDistance = getDistance(MyPos, ObjPos);
                if (boxDistance > 150.0f)
                    continue;
                auto PickUpData = getA(pBase + OffsetsAll64::PickUpDataList);
                data->itemCount = getI(pBase + OffsetsAll64::PickUpDataList + sizeof(uintptr_t));
                if (data->itemCount > 50) data->itemCount = 50;
                data->Distance = boxDistance;
                for (int ij = 0; ij < data->itemCount; ij++) {
                    data->itemID[ij] = getI(PickUpData + (ij * 0x38 + 0x4));
                }
                if (response.BoxItemsCount >= maxboxitemsCount) {
                    continue;
                }
                response.BoxItemsCount++;
            }

        }


        response.InLobby = inLobby;
        response.fov = cameraView.FOV;
        if (response.PlayerCount + response.ItemsCount + response.VehicleCount +
            response.GrenadeCount + response.BoxItemsCount > 0)
            response.Success = true;
        send((void *) &response, sizeof(response));

        const bool aimActivationActive = IsAimActivationActive(aimWhen, ads, firing);

	    if (aimActivationActive && nearest > 0 && aimbot && !aimTouch.load() && !gEnable) {
                Writes(cameraManager + OffsetsAll64::ViewPitchMin,pointingAngle.Y);
                Writes(cameraManager + OffsetsAll64::ViewPitchMax,pointingAngle.Y);
                Writes(cameraManager + OffsetsAll64::ViewYawMin,pointingAngle.X);
                Writes(cameraManager + OffsetsAll64::ViewYawMax,pointingAngle.X);
            } else {		
                Writes(cameraManager + OffsetsAll64::ViewPitchMin, -70.f);
                Writes(cameraManager + OffsetsAll64::ViewPitchMax, 75.f);
                Writes(cameraManager + OffsetsAll64::ViewYawMin, 0.0f);
                Writes(cameraManager + OffsetsAll64::ViewYawMax, 359.99899291992f);
            }

        if (aimActivationActive && nearest > 0 && aimTouch.load()) {
            if (targetAimTouch != Vec3::Zero()) {
                aim_x.store(targetAimTouch.X);
                aim_y.store(targetAimTouch.Y);
            }
            isAim.store(true);
        } else {
            aim_x.store(0.f);
            aim_y.store(0.f);
            isAim.store(false);

        }

        if(gEnable) {
            if (Trigger && nearest > 0) {
                uint32_t first_word_in_target_func = 0x00000000;
                iovec iov{&first_word_in_target_func, sizeof(uint32_t)};
                if (syscall(SYS_preadv, gGMemFD, &iov, 1, base + ps_Global_TargetFunc, 0) == sizeof(uint32_t) && first_word_in_target_func == kTargetFuncOrigCode[0])
                {
                    iov = iovec{kTargetFuncShellCode, sizeof(kTargetFuncShellCode)};
                    iovec iovpatch{BypassBT_patch, sizeof(BypassBT_patch)};
                    if (syscall(SYS_pwritev, gGMemFD, &iov, 1, base + ps_Global_TargetFunc, 0) == sizeof(kTargetFuncShellCode) && syscall(SYS_pwritev, gGMemFD, &iovpatch, 1, base + ps_Global_Patch1, 0) == sizeof(BypassBT_patch))
                    {
                        psilent_aim_patch = true;
                    }
                }
            } else {
                iovec iov{kTargetFuncOrigCode, sizeof(kTargetFuncOrigCode)};
                syscall(SYS_pwritev, gGMemFD, &iov, 1, base + ps_Global_TargetFunc, 0);
                iovec iovpatch{BypassBT_orig, sizeof(BypassBT_orig)};
                syscall(SYS_pwritev, gGMemFD, &iovpatch, 1, base + ps_Global_Patch1, 0);
                psilent_aim_patch = false;
            }
        } else if(!gEnable) {
            uint32_t first_word_in_target_func = 0x00000000;
            iovec iov{&first_word_in_target_func, sizeof(uint32_t)};
            if (syscall(SYS_preadv, gGMemFD, &iov, 1, base + ps_Global_TargetFunc, 0) == sizeof(uint32_t) && first_word_in_target_func != kTargetFuncOrigCode[0]) {
                iovec iov{kTargetFuncOrigCode, sizeof(kTargetFuncOrigCode)};
                syscall(SYS_pwritev, gGMemFD, &iov, 1, base + ps_Global_TargetFunc, 0);
                iovec iovpatch{BypassBT_orig, sizeof(BypassBT_orig)};
                syscall(SYS_pwritev, gGMemFD, &iovpatch, 1, base + ps_Global_Patch1, 0);
                psilent_aim_patch = false;
            }

        }

// Updated by : @Armp1337
    }
}