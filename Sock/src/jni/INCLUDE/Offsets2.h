#ifndef ZERO_PV_OTHEROFFSET_H
#define ZERO_PV_OTHEROFFSET_H

#include <stdint.h>

namespace OffsetsGame {
    uintptr_t GNames;
    uintptr_t GnamePtr;
    uintptr_t GWorld;
    uintptr_t FixAttachInfoList;
    uintptr_t Position;
    uintptr_t DrawShootLineTime;

    void GameOffset(int a) {
        if (a == 1){
            GNames = 0xe776400;
            GnamePtr = 0x110;
            GWorld = 0xecf4540;
            FixAttachInfoList = 0x210;
            Position = 0x1e4;
            DrawShootLineTime = 0x13c;
        }else if (a == 2){
            GNames = 0xE4B2300;
            GnamePtr = 0x110;
            GWorld = 0xEA2CB70;
            FixAttachInfoList = 0x210;
            Position = 0x1c8;
            DrawShootLineTime = 0x13c;
        }else if (a == 3){
            GNames = 0xEDDC120;
            GnamePtr = 0x110;
            GWorld = 0xF386000;
            FixAttachInfoList = 0x210;
            Position = 0x1e4;
            DrawShootLineTime = 0x194;
        }
    }
}

namespace OffsetsAllBt64 {
    uint32_t kTargetFuncShellCode[11] = {0x10000100, 0xBD400003, 0xBD400404, 0xBD400805, 0x4EA31C60, 0x4EA41C81, 0x4EA51CA2, 0xD65F03C0, 0x00000000, 0x00000000, 0x00000000};
    uint32_t kTargetFuncOrigCode[11] ={};
    uint32_t BypassBT_patch[2] = {0x910003FF, 0x8A010021};
    uint32_t BypassBT_orig[2]={};
    uintptr_t ps_ShellCode_Aim3DPosition = 0;
    uintptr_t ps_Global_TargetFunc = 0;
    uintptr_t ps_Global_Patch1 = 0;
    uintptr_t ps_ASTExtraCharacter_PartHitComponent =0;
    uintptr_t ps_UPartHitComponent_ConfigCollisionDistSqAngles =0;


void GameType64(int a) {
   if(a == 1) {   //PUBGM Global 64Bit

    uint32_t sori[11] = {0xD10743FF, 0xFD00B3EA, 0x6D1723E9, 0xA9187BFD, 0xA91967FC, 0xA91A5FF8, 0xA91B57F6, 0xA91C4FF4, 0x910603FD, 0xAA0003F3, 0xF9416800};
    uint32_t bori[2] = {0xBD002BE2, 0x97d75a7f};
    std::copy(bori, bori + 2, BypassBT_orig);
    std::copy(sori, sori + 11, kTargetFuncOrigCode);
    ps_ShellCode_Aim3DPosition = 0x20;
    ps_Global_TargetFunc = 0x6a85a30;
    ps_Global_Patch1 = 0x6a854c4;
    ps_ASTExtraCharacter_PartHitComponent = 0x10d8;
    ps_UPartHitComponent_ConfigCollisionDistSqAngles =0x1f8;
   
   } else if(a == 2) {   //PUBGM Vietnam 64Bit

    uint32_t sori[11] = {0xD10743FF, 0xFD00B3EA, 0x6D1723E9, 0xA9187BFD, 0xA91967FC, 0xA91A5FF8, 0xA91B57F6, 0xA91C4FF4, 0x910603FD, 0xAA0003F3, 0xF9416800};
    uint32_t bori[2] = {0xBD002BE2, 0x97D75481};
    std::copy(bori, bori + 2, BypassBT_orig);
    std::copy(sori, sori + 11, kTargetFuncOrigCode);
    ps_ShellCode_Aim3DPosition = 0x20;
    ps_Global_TargetFunc = 0x6a92228;
    ps_Global_Patch1 = 0x6a91cbc;
    ps_ASTExtraCharacter_PartHitComponent = 0x10d8;
    ps_UPartHitComponent_ConfigCollisionDistSqAngles =0x1f8;

   } else if(a==3) {	//PUBGM BGMI 64Bit
		
    uint32_t sori[11] = {0xD10743FF, 0xFD00B3EA, 0x6D1723E9, 0xA9187BFD, 0xA91967FC, 0xA91A5FF8, 0xA91B57F6, 0xA91C4FF4, 0x910603FD, 0xAA0003F3, 0xF9416800};
    uint32_t bori[2] = {0xBD002BE2, 0x97D66EE0};
    std::copy(bori, bori + 2, BypassBT_orig);
    std::copy(sori, sori + 11, kTargetFuncOrigCode);
    ps_ShellCode_Aim3DPosition = 0x20;
    ps_Global_TargetFunc = 0x70F26E8;
    ps_Global_Patch1 =  0x70F20CC;

        }
    }
}

#endif //ZERO_PV_OTHEROFFSET_H