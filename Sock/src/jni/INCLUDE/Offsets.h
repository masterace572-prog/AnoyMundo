#ifndef STRUCT_OFFSETS_H
#define STRUCT_OFFSETS_H

// Updated by : @Armp1337

namespace OffsetsAll64 {

    uintptr_t NetDriver = 0;
    uintptr_t GameReplayType = 0;
    uintptr_t X = 0;
    uintptr_t Z = 0;
    uintptr_t Y = 0;
    uintptr_t PersistentLevel = 0;
    uintptr_t POV = 0;
    uintptr_t NearDeathBreath = 0;
    uintptr_t CharacterMovement = 0;
    uintptr_t CurrentWeaponReplicated = 0;
    uintptr_t WeaponId = 0;
    uintptr_t WeaponEntityComp = 0;
    uintptr_t LastRenderTime = 0;
    uintptr_t CurUseWeaponLogicSocketRep = 0;
    uintptr_t AcknowledgedPawn = 0;
    uintptr_t Controller = 0;
    uintptr_t ServerConnection = 0;
    uintptr_t PlayerController = 0;
    uintptr_t STExtraBaseCharacter = 0;
    uintptr_t Mesh = 0;
    uintptr_t MinLOD = 0;
    uintptr_t Children = 0;
    uintptr_t CurBulletNumInClip = 0;
    uintptr_t bDead = 0;
    uintptr_t Health = 0;
    uintptr_t TeamID = 0;
    uintptr_t Role = 0;
    uintptr_t bIsAI = 0;
    uintptr_t PlayerName = 0;
    uintptr_t bIsWeaponFiring = 0;
    uintptr_t bIsGunADS = 0;
    uintptr_t STPlayerController = 0;
    uintptr_t PlayerCameraManager = 0;
    uintptr_t CameraCache = 0;
    uintptr_t MinimalViewInfo = 0;
    uintptr_t CurrentVehicle = 0;
    uintptr_t ReplicatedMovement = 0;
    uintptr_t Velocity = 0;
    uintptr_t RootComponent = 0;
    uintptr_t PickUpDataList = 0;
    uintptr_t ThirdPersonCameraComponent = 0;
    uintptr_t FieldOfView = 0;
    uintptr_t WeaponManagerComponent = 0;
    uintptr_t ShootWeaponEntityComp = 0;
    uintptr_t BulletFireSpeed = 0;
    uintptr_t ShootInterval = 0;
    uintptr_t GameDeviationFactor = 0;
    uintptr_t ExtraHitPerformScale = 0;
    uintptr_t AnimationKick = 0;
    uintptr_t SRecoilInfo = 0;
    uintptr_t AutoAimingConfig = 0;
    uintptr_t SwitchWeaponSpeedScale = 0;
    uintptr_t VehicleCommon = 0;
    uintptr_t VHealth = 0;
    uintptr_t VHealthMax = 0;
    uintptr_t VFuel = 0;
    uintptr_t VFuelMax = 0;
    uintptr_t ViewPitchMin =0;
    uintptr_t ViewPitchMax = 0;
    uintptr_t ViewYawMin = 0;
    uintptr_t ViewYawMax = 0;
    
 void GameType64(int a){
    if(a == 1){   //Global 64bit
    
    NetDriver = 0x38; //NetDriver* NetDriver;//[Offset:
        GameReplayType = 0xa1c; //int GameReplayType;//[Offset:
        X = 0x98; //float X;//[Offset:
        Z = 0xa0; //float Z;//[Offset:
        Y = 0x9c; //float Y;//[Offset:
        PersistentLevel = 0x30; //Level* PersistentLevel;//[Offset:
        POV = 0x10; //MinimalViewInfo POV;//[Offset:
        NearDeathBreath = 0x1cb0;  //float NearDeathBreath;//[Offset: //Class: STExtraBaseCharacter.STExtraCharacter.UAECharacter.Character.Pawn.Actor.Object
        CharacterMovement = 0x518; //CharacterMovementComponent* CharacterMovement;//[Offset:
        CurrentWeaponReplicated = 0x5e8; //STExtraWeapon* CurrentWeaponReplicated;//[Offset:
        WeaponId = 0x1e0; //int WeaponId;//[Offset: //Class: WeaponEntity.WeaponLogicBaseComponent.ActorComponent.Object
        WeaponEntityComp = 0x868; //WeaponEntity* WeaponEntityComp;//[Offset: //Class: STExtraWeapon.LuaActor.Actor.Object
        LastRenderTime = 0x488; //float LastRenderTime;//[Offset: //Class: PrimitiveComponent.SceneComponent.ActorComponent.Object
        CurUseWeaponLogicSocketRep = 0x320; //byte CurUseWeaponLogicSocketRep;//[Offset: //Class: WeaponManagerComponent.ActorComponent.Object
        AcknowledgedPawn = 0x528; //Pawn* AcknowledgedPawn;//[Offset:
        Controller = 0x4e8; //Controller* Controller;//[Offset: //Class: Pawn.Actor.Object
        ServerConnection = 0x78; //NetConnection* ServerConnection;//[Offset:
        PlayerController = 0x30; //PlayerController* PlayerController;//[Offset:
        STExtraBaseCharacter = 0x29f8; //STExtraBaseCharacter* STExtraBaseCharacter;//[Offset:
        Mesh = 0x510; //SkeletalMeshComponent* Mesh;//[Offset: //Class: Character.Pawn.Actor.Object
        MinLOD = 0xa30; //StaticMesh* StaticMesh;//[Offset:
        Children = 0x1f8; //Actor*[] Children;//[Offset:
        CurBulletNumInClip = 0x0; //int CurBulletNumInClip;//[Offset: //Class: BulletInClip
        bDead = 0xe8c; //bool bDead;//(ByteOffset: 0, ByteMask: 1, FieldMask: 1)[Offset:
        Health = 0xe70; //float Health;//[Offset: //Class: STExtraCharacter.UAECharacter.Character.Pawn.Actor.Object
        TeamID = 0x9a8; //int TeamID;//[Offset: //Class: UAECharacter.Character.Pawn.Actor.Object
        Role = 0x1a8; //byte Role;//[Offset:
        bIsAI = 0xa69; //bool bEnsure;//(ByteOffset: 0, ByteMask: 1, FieldMask: 255)[Offset:
        PlayerName = 0x960; //FString PlayerName;//[Offset: //Class: UAECharacter.Character.Pawn.Actor.Object
        bIsWeaponFiring = 0x18b0; //bool bIsWeaponFiring;//(ByteOffset: 0, ByteMask: 1, FieldMask: 255)[Offset:
        bIsGunADS = 0x114c; //bool bIsGunADS;
        STPlayerController = 0x4cf8; //STExtraPlayerController* STPlayerController;//[Offset:
        PlayerCameraManager = 0x548; //PlayerCameraManager* PlayerCameraManager;//[Offset:
        CameraCache = 0x520; //CameraCacheEntry CameraCache;//[Offset:
        MinimalViewInfo = 0x10; //MinimalViewInfo POV;//[Offset:
        CurrentVehicle = 0xec0; //STExtraVehicleBase* CurrentVehicle;//[Offset: //Class: STExtraCharacter.UAECharacter.Character.Pawn.Actor.Object
        ReplicatedMovement = 0x110; //RepMovement ReplicatedMovement;//[Offset:
        Velocity = 0x18c; //Vector Velocity;//[Offset: //Class: MovementComponent.ActorComponent.Object
        RootComponent = 0x208; //SceneComponent* RootComponent;//[Offset:
        PickUpDataList = 0x968; //PickUpItemData[] PickUpDataList;//[Offset: //Class: PickUpListWrapperActor.PickUpWrapperActor.UAENetActor.LuaActor.Actor.Object
        ThirdPersonCameraComponent = 0x1df8; //CameraComponent* ThirdPersonCameraComponent;//[Offset:
        FieldOfView = 0x39c; //float FieldOfView;//[Offset: //Class: CameraComponent.SceneComponent.ActorComponent.Object
        WeaponManagerComponent = 0x2768; //CharacterWeaponManagerComponent* WeaponManagerComponent;//[Offset:
        ShootWeaponEntityComp = 0x13b8; //ShootWeaponEntity* ShootWeaponEntityComp;//[Offset:
        BulletFireSpeed = 0x570; //float BulletFireSpeed;//[Offset: //Class: ShootWeaponEntity.WeaponEntity.WeaponLogicBaseComponent.ActorComponent.Object
        ShootInterval = 0x5b0; //float ShootInterval;//[Offset: //Class: ShootWeaponEntity.WeaponEntity.WeaponLogicBaseComponent.ActorComponent.Object
        GameDeviationFactor = 0xc5c; //float GameDeviationFactor;//[Offset: //Class: ShootWeaponEntity.WeaponEntity.WeaponLogicBaseComponent.ActorComponent.Object
        ExtraHitPerformScale = 0xd28; //float ExtraHitPerformScale;//[Offset: //Class: ShootWeaponEntity.WeaponEntity.WeaponLogicBaseComponent.ActorComponent.Object
        AnimationKick = 0xd24; //float AnimationKick;//[Offset: //Class: ShootWeaponEntity.WeaponEntity.WeaponLogicBaseComponent.ActorComponent.Object
        VehicleCommon = 0xc08; //VehicleCommonComponent* VehicleCommon;//[Offset: //Class: STExtraVehicleBase.Pawn.Actor.Object
        VHealth = 0x354; //float HP;//[Offset:
        VHealthMax = 0x350;//float HPMax;//[Offset:
        VFuel = 0x43c; //float Fuel;//[Offset:
        VFuelMax = 0x438; //float FuelMax;//[Offset:
        ViewPitchMin = 0x1d4c; // float ViewPitchMin;//[Offset:
        ViewPitchMax = 0x1d50; // float ViewPitchMax;//[Offset:
        ViewYawMin = 0x1d54; // float ViewYawMin;//[Offset:
        ViewYawMax = 0x1d58; // float ViewYawMax;//[Offset:
        
    
 } else if(a == 2) {   //Vietnam 64bit

        NetDriver = 0x38; //NetDriver* NetDriver;//[Offset:
        GameReplayType = 0xa1c; //int GameReplayType;//[Offset:
        X = 0x98; //float X;//[Offset:
        Z = 0xa0; //float Z;//[Offset:
        Y = 0x9c; //float Y;//[Offset:
        PersistentLevel = 0x30; //Level* PersistentLevel;//[Offset:
        POV = 0x10; //MinimalViewInfo POV;//[Offset:
        NearDeathBreath = 0x1cb0;  //float NearDeathBreath;//[Offset: //Class: STExtraBaseCharacter.STExtraCharacter.UAECharacter.Character.Pawn.Actor.Object
        CharacterMovement = 0x518; //CharacterMovementComponent* CharacterMovement;//[Offset:
        CurrentWeaponReplicated = 0x5e8; //STExtraWeapon* CurrentWeaponReplicated;//[Offset:
        WeaponId = 0x1e0; //int WeaponId;//[Offset: //Class: WeaponEntity.WeaponLogicBaseComponent.ActorComponent.Object
        WeaponEntityComp = 0x868; //WeaponEntity* WeaponEntityComp;//[Offset: //Class: STExtraWeapon.LuaActor.Actor.Object
        LastRenderTime = 0x488; //float LastRenderTime;//[Offset: //Class: PrimitiveComponent.SceneComponent.ActorComponent.Object
        CurUseWeaponLogicSocketRep = 0x320; //byte CurUseWeaponLogicSocketRep;//[Offset: //Class: WeaponManagerComponent.ActorComponent.Object
        AcknowledgedPawn = 0x528; //Pawn* AcknowledgedPawn;//[Offset:
        Controller = 0x4e8; //Controller* Controller;//[Offset: //Class: Pawn.Actor.Object
        ServerConnection = 0x78; //NetConnection* ServerConnection;//[Offset:
        PlayerController = 0x30; //PlayerController* PlayerController;//[Offset:
        STExtraBaseCharacter = 0x29f8; //STExtraBaseCharacter* STExtraBaseCharacter;//[Offset:
        Mesh = 0x510; //SkeletalMeshComponent* Mesh;//[Offset: //Class: Character.Pawn.Actor.Object
        MinLOD = 0xa30; //StaticMesh* StaticMesh;//[Offset:
        Children = 0x1f8; //Actor*[] Children;//[Offset:
        CurBulletNumInClip = 0x0; //int CurBulletNumInClip;//[Offset: //Class: BulletInClip
        bDead = 0xe8c; //bool bDead;//(ByteOffset: 0, ByteMask: 1, FieldMask: 1)[Offset:
        Health = 0xe70; //float Health;//[Offset: //Class: STExtraCharacter.UAECharacter.Character.Pawn.Actor.Object
        TeamID = 0x9a8; //int TeamID;//[Offset: //Class: UAECharacter.Character.Pawn.Actor.Object
        Role = 0x1a8; //byte Role;//[Offset:
        bIsAI = 0xa69; //bool bEnsure;//(ByteOffset: 0, ByteMask: 1, FieldMask: 255)[Offset:
        PlayerName = 0x960; //FString PlayerName;//[Offset: //Class: UAECharacter.Character.Pawn.Actor.Object
        bIsWeaponFiring = 0x18b0; //bool bIsWeaponFiring;//(ByteOffset: 0, ByteMask: 1, FieldMask: 255)[Offset:
        bIsGunADS = 0x114c; //bool bIsGunADS;
        STPlayerController = 0x4cf8; //STExtraPlayerController* STPlayerController;//[Offset:
        PlayerCameraManager = 0x548; //PlayerCameraManager* PlayerCameraManager;//[Offset:
        CameraCache = 0x520; //CameraCacheEntry CameraCache;//[Offset:
        MinimalViewInfo = 0x10; //MinimalViewInfo POV;//[Offset:
        CurrentVehicle = 0xec0; //STExtraVehicleBase* CurrentVehicle;//[Offset: //Class: STExtraCharacter.UAECharacter.Character.Pawn.Actor.Object
        ReplicatedMovement = 0x110; //RepMovement ReplicatedMovement;//[Offset:
        Velocity = 0x18c; //Vector Velocity;//[Offset: //Class: MovementComponent.ActorComponent.Object
        RootComponent = 0x208; //SceneComponent* RootComponent;//[Offset:
        PickUpDataList = 0x968; //PickUpItemData[] PickUpDataList;//[Offset: //Class: PickUpListWrapperActor.PickUpWrapperActor.UAENetActor.LuaActor.Actor.Object
        ThirdPersonCameraComponent = 0x1df8; //CameraComponent* ThirdPersonCameraComponent;//[Offset:
        FieldOfView = 0x39c; //float FieldOfView;//[Offset: //Class: CameraComponent.SceneComponent.ActorComponent.Object
        WeaponManagerComponent = 0x2768; //CharacterWeaponManagerComponent* WeaponManagerComponent;//[Offset:
        ShootWeaponEntityComp = 0x13b8; //ShootWeaponEntity* ShootWeaponEntityComp;//[Offset:
        BulletFireSpeed = 0x570; //float BulletFireSpeed;//[Offset: //Class: ShootWeaponEntity.WeaponEntity.WeaponLogicBaseComponent.ActorComponent.Object
        ShootInterval = 0x5b0; //float ShootInterval;//[Offset: //Class: ShootWeaponEntity.WeaponEntity.WeaponLogicBaseComponent.ActorComponent.Object
        GameDeviationFactor = 0xc5c; //float GameDeviationFactor;//[Offset: //Class: ShootWeaponEntity.WeaponEntity.WeaponLogicBaseComponent.ActorComponent.Object
        ExtraHitPerformScale = 0xd28; //float ExtraHitPerformScale;//[Offset: //Class: ShootWeaponEntity.WeaponEntity.WeaponLogicBaseComponent.ActorComponent.Object
        AnimationKick = 0xd24; //float AnimationKick;//[Offset: //Class: ShootWeaponEntity.WeaponEntity.WeaponLogicBaseComponent.ActorComponent.Object
        VehicleCommon = 0xc08; //VehicleCommonComponent* VehicleCommon;//[Offset: //Class: STExtraVehicleBase.Pawn.Actor.Object
        VHealth = 0x354; //float HP;//[Offset:
        VHealthMax = 0x350;//float HPMax;//[Offset:
        VFuel = 0x43c; //float Fuel;//[Offset:
        VFuelMax = 0x438; //float FuelMax;//[Offset:
        ViewPitchMin = 0x1d4c; // float ViewPitchMin;//[Offset:
        ViewPitchMax = 0x1d50; // float ViewPitchMax;//[Offset:
        ViewYawMin = 0x1d54; // float ViewYawMin;//[Offset:
        ViewYawMax = 0x1d58; // float ViewYawMax;//[Offset:
        
    
 } else if (a == 3) {   //BGMİ 64

        NetDriver = 0x38; //NetDriver* NetDriver;//[Offset:
        GameReplayType = 0xa1c; //int GameReplayType;//[Offset:
        X = 0x98; //float X;//[Offset:
        Z = 0xa0; //float Z;//[Offset:
        Y = 0x9c; //float Y;//[Offset:
        PersistentLevel = 0x30; //Level* PersistentLevel;//[Offset:
        POV = 0x10; //MinimalViewInfo POV;//[Offset:
        NearDeathBreath = 0x1cb0;  //float NearDeathBreath;//[Offset: //Class: STExtraBaseCharacter.STExtraCharacter.UAECharacter.Character.Pawn.Actor.Object
        CharacterMovement = 0x518; //CharacterMovementComponent* CharacterMovement;//[Offset:
        CurrentWeaponReplicated = 0x5e8; //STExtraWeapon* CurrentWeaponReplicated;//[Offset:
        WeaponId = 0x1e0; //int WeaponId;//[Offset: //Class: WeaponEntity.WeaponLogicBaseComponent.ActorComponent.Object
        WeaponEntityComp = 0x868; //WeaponEntity* WeaponEntityComp;//[Offset: //Class: STExtraWeapon.LuaActor.Actor.Object
        LastRenderTime = 0x488; //float LastRenderTime;//[Offset: //Class: PrimitiveComponent.SceneComponent.ActorComponent.Object
        CurUseWeaponLogicSocketRep = 0x320; //byte CurUseWeaponLogicSocketRep;//[Offset: //Class: WeaponManagerComponent.ActorComponent.Object
        AcknowledgedPawn = 0x528; //Pawn* AcknowledgedPawn;//[Offset:
        Controller = 0x4e8; //Controller* Controller;//[Offset: //Class: Pawn.Actor.Object
        ServerConnection = 0x78; //NetConnection* ServerConnection;//[Offset:
        PlayerController = 0x30; //PlayerController* PlayerController;//[Offset:
        STExtraBaseCharacter = 0x29f8; //STExtraBaseCharacter* STExtraBaseCharacter;//[Offset:
        Mesh = 0x510; //SkeletalMeshComponent* Mesh;//[Offset: //Class: Character.Pawn.Actor.Object
        MinLOD = 0xa30; //StaticMesh* StaticMesh;//[Offset:
        Children = 0x1f8; //Actor*[] Children;//[Offset:
        CurBulletNumInClip = 0x0; //int CurBulletNumInClip;//[Offset: //Class: BulletInClip
        bDead = 0xe8c; //bool bDead;//(ByteOffset: 0, ByteMask: 1, FieldMask: 1)[Offset:
        Health = 0xe70; //float Health;//[Offset: //Class: STExtraCharacter.UAECharacter.Character.Pawn.Actor.Object
        TeamID = 0x9a8; //int TeamID;//[Offset: //Class: UAECharacter.Character.Pawn.Actor.Object
        Role = 0x1a8; //byte Role;//[Offset:
        bIsAI = 0xa69; //bool bEnsure;//(ByteOffset: 0, ByteMask: 1, FieldMask: 255)[Offset:
        PlayerName = 0x960; //FString PlayerName;//[Offset: //Class: UAECharacter.Character.Pawn.Actor.Object
        bIsWeaponFiring = 0x18b0; //bool bIsWeaponFiring;//(ByteOffset: 0, ByteMask: 1, FieldMask: 255)[Offset:
        bIsGunADS = 0x114c; //bool bIsGunADS;
        STPlayerController = 0x4cf8; //STExtraPlayerController* STPlayerController;//[Offset:
        PlayerCameraManager = 0x548; //PlayerCameraManager* PlayerCameraManager;//[Offset:
        CameraCache = 0x520; //CameraCacheEntry CameraCache;//[Offset:
        MinimalViewInfo = 0x10; //MinimalViewInfo POV;//[Offset:
        CurrentVehicle = 0xec0; //STExtraVehicleBase* CurrentVehicle;//[Offset: //Class: STExtraCharacter.UAECharacter.Character.Pawn.Actor.Object
        ReplicatedMovement = 0x110; //RepMovement ReplicatedMovement;//[Offset:
        Velocity = 0x18c; //Vector Velocity;//[Offset: //Class: MovementComponent.ActorComponent.Object
        RootComponent = 0x208; //SceneComponent* RootComponent;//[Offset:
        PickUpDataList = 0x968; //PickUpItemData[] PickUpDataList;//[Offset: //Class: PickUpListWrapperActor.PickUpWrapperActor.UAENetActor.LuaActor.Actor.Object
        ThirdPersonCameraComponent = 0x1df8; //CameraComponent* ThirdPersonCameraComponent;//[Offset:
        FieldOfView = 0x39c; //float FieldOfView;//[Offset: //Class: CameraComponent.SceneComponent.ActorComponent.Object
        WeaponManagerComponent = 0x2768; //CharacterWeaponManagerComponent* WeaponManagerComponent;//[Offset:
        ShootWeaponEntityComp = 0x13b8; //ShootWeaponEntity* ShootWeaponEntityComp;//[Offset:
        BulletFireSpeed = 0x570; //float BulletFireSpeed;//[Offset: //Class: ShootWeaponEntity.WeaponEntity.WeaponLogicBaseComponent.ActorComponent.Object
        ShootInterval = 0x5b0; //float ShootInterval;//[Offset: //Class: ShootWeaponEntity.WeaponEntity.WeaponLogicBaseComponent.ActorComponent.Object
        GameDeviationFactor = 0xc5c; //float GameDeviationFactor;//[Offset: //Class: ShootWeaponEntity.WeaponEntity.WeaponLogicBaseComponent.ActorComponent.Object
        ExtraHitPerformScale = 0xd28; //float ExtraHitPerformScale;//[Offset: //Class: ShootWeaponEntity.WeaponEntity.WeaponLogicBaseComponent.ActorComponent.Object
        AnimationKick = 0xd24; //float AnimationKick;//[Offset: //Class: ShootWeaponEntity.WeaponEntity.WeaponLogicBaseComponent.ActorComponent.Object
        VehicleCommon = 0xc08; //VehicleCommonComponent* VehicleCommon;//[Offset: //Class: STExtraVehicleBase.Pawn.Actor.Object
        VHealth = 0x354; //float HP;//[Offset:
        VHealthMax = 0x350;//float HPMax;//[Offset:
        VFuel = 0x43c; //float Fuel;//[Offset:
        VFuelMax = 0x438; //float FuelMax;//[Offset:
        ViewPitchMin = 0x1d4c; // float ViewPitchMin;//[Offset:
        ViewPitchMax = 0x1d50; // float ViewPitchMax;//[Offset:
        ViewYawMin = 0x1d54; // float ViewYawMin;//[Offset:
        ViewYawMax = 0x1d58; // float ViewYawMax;//[Offset:
        
    
       }
    }
 }
 
#endif //STRUCT_OFFSETS_H