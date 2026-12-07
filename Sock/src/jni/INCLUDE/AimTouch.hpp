#include <unistd.h>
#include <cstdlib>
#include <fcntl.h>
#include <dirent.h>
#include <pthread.h>
#include <fstream>
#include <cstring>
#include <ctime>
#include <malloc.h>
#include <iostream>
#include <fstream>
#include <sys/system_properties.h>
#include <ctime>
#include <atomic>
#include <cmath>
#include "TouchInput.hpp"

std::atomic<float> ScrWidth{0.f}, ScrHeight{0.f};
std::atomic<bool> aimTouch{false};
std::atomic<float> aimSmooth{18.f};
std::atomic<float> aim_x{0.f}, aim_y{0.f};
std::atomic<bool> isAim{false};
std::atomic<bool> ChargingPortLeft{false};
std::atomic<float> aimingSpeed{20.f};
std::atomic<float> touchRange{300.f};
std::atomic<float> touchX{650.f};
std::atomic<float> touchY{1400.f};
CameraView MinimalViewInfo{};
bool isDown = false;

[[noreturn]] void *AimBotAuto(void *) {

    sleep(5);

    float lastDisplayWidth = 0.f;
    float lastDisplayHeight = 0.f;
    double tx = touchX.load(), ty = touchY.load();

    while (true) {
        const float currentScrWidth = ScrWidth.load();
        const float currentScrHeight = ScrHeight.load();
        const float currentTouchX = touchX.load();
        const float currentTouchY = touchY.load();
        const float currentTouchRange = touchRange.load();
        const float currentAimSmooth = aimSmooth.load();
        const float currentAimingSpeed = aimingSpeed.load();
        const bool currentChargingPortLeft = ChargingPortLeft.load();
        const bool currentAimTouch = aimTouch.load();

        const float ScreenX = currentScrHeight;
        const float ScreenY = currentScrWidth;
        const float ScrXH = currentScrHeight * 0.5f;
        const float ScrYH = currentScrWidth * 0.5f;
        const float py = currentScrHeight * 0.5f;
        const float px = currentScrWidth * 0.5f;

        if (currentScrHeight > 0.f && currentScrWidth > 0.f &&
            (currentScrWidth != lastDisplayWidth || currentScrHeight != lastDisplayHeight)) {
            TouchInput::touchInputStart((int)currentScrHeight, (int)currentScrWidth);
            lastDisplayWidth = currentScrWidth;
            lastDisplayHeight = currentScrHeight;
            tx = currentTouchX;
            ty = currentTouchY;
        }

        if (!currentAimTouch) {
            isAim.store(false);
        }

        const float currentAimX = aim_x.load();
        const float currentAimY = aim_y.load();
        bool localIsAim = isAim.load();
        float TargetX = 0.f;
        float TargetY = 0.f;
        float zm_x = 0.f, zm_y = 0.f;

        const float AimDs = sqrtf(((px - currentAimX) * (px - currentAimX)) + ((py - currentAimY) * (py - currentAimY)));
        zm_y = currentAimX;
        zm_x = ScreenX - currentAimY;
        if (zm_x <= 0.f || zm_x >= ScreenX || zm_y <= 0.f || zm_y >= ScreenY) {
            localIsAim = false;
            isAim.store(false);
        }

        if (localIsAim) {
            if (!isDown) {
                if (!currentChargingPortLeft)
                    TouchInput::sendTouchMove((int) tx, (int) ty);
                else
                    TouchInput::sendTouchMove((int)(py * 2.f - (float) tx), (int)(px * 2.f - (float) ty));
                isDown = true;
            }

            float Aimspeace = currentAimingSpeed;
            if (AimDs < 1.f)
                Aimspeace = currentAimingSpeed / 0.09f;
            else if (AimDs < 2.f)
                Aimspeace = currentAimingSpeed / 0.11f;
            else if (AimDs < 3.f)
                Aimspeace = currentAimingSpeed / 0.12f;
            else if (AimDs < 5.f)
                Aimspeace = currentAimingSpeed / 0.15f;
            else if (AimDs < 10.f)
                Aimspeace = currentAimingSpeed / 0.25f;
            else if (AimDs < 15.f)
                Aimspeace = currentAimingSpeed / 0.4f;
            else if (AimDs < 20.f)
                Aimspeace = currentAimingSpeed / 0.5f;
            else if (AimDs < 25.f)
                Aimspeace = currentAimingSpeed / 0.6f;
            else if (AimDs < 30.f)
                Aimspeace = currentAimingSpeed / 0.7f;
            else if (AimDs < 40.f)
                Aimspeace = currentAimingSpeed / 0.75f;
            else if (AimDs < 50.f)
                Aimspeace = currentAimingSpeed / 0.8f;
            else if (AimDs < 60.f)
                Aimspeace = currentAimingSpeed / 0.85f;
            else if (AimDs < 70.f)
                Aimspeace = currentAimingSpeed / 0.9f;
            else if (AimDs < 80.f)
                Aimspeace = currentAimingSpeed / 0.95f;
            else if (AimDs < 90.f)
                Aimspeace = currentAimingSpeed / 1.0f;
            else if (AimDs < 100.f)
                Aimspeace = currentAimingSpeed / 1.05f;
            else if (AimDs < 150.f)
                Aimspeace = currentAimingSpeed / 1.25f;
            else if (AimDs < 200.f)
                Aimspeace = currentAimingSpeed / 1.5f;
            else
                Aimspeace = currentAimingSpeed / 1.55f;

            if (Aimspeace <= 0.f) {
                Aimspeace = 1.f;
            }

            if (zm_x > ScrXH) {
                TargetX = -(ScrXH - zm_x);
                TargetX /= Aimspeace;
                if (TargetX + ScrXH > ScrXH * 2.f)
                    TargetX = 0.f;
            } else if (zm_x < ScrXH) {
                TargetX = zm_x - ScrXH;
                TargetX /= Aimspeace;
                if (TargetX + ScrXH < 0.f)
                    TargetX = 0.f;
            }

            if (zm_y > ScrYH) {
                TargetY = -(ScrYH - zm_y);
                TargetY /= Aimspeace;
                if (TargetY + ScrYH > ScrYH * 2.f)
                    TargetY = 0.f;
            } else if (zm_y < ScrYH) {
                TargetY = zm_y - ScrYH;
                TargetY /= Aimspeace;
                if (TargetY + ScrYH < 0.f)
                    TargetY = 0.f;
            }

            if (TargetY >= 35.f || TargetX >= 35.f || TargetY <= -35.f || TargetX <= -35.f) {
                if (isDown) {
                    tx = currentTouchX;
                    ty = currentTouchY;
                    TouchInput::sendTouchUp();
                    isDown = false;
                }
                usleep((useconds_t)(currentAimSmooth * 1000.f));
                continue;
            }
// Updated by : @Armp1337
            tx += TargetX;
            ty += TargetY;

            if (tx <= currentTouchX - currentTouchRange || tx >= currentTouchX + currentTouchRange ||
                ty <= currentTouchY - currentTouchRange || ty >= currentTouchY + currentTouchRange) {
                tx = currentTouchX;
                ty = currentTouchY;
                TouchInput::sendTouchUp();
                isDown = false;
                usleep((useconds_t)(currentAimSmooth * 1000.f));
                continue;
            }

            if (!currentChargingPortLeft)
                TouchInput::sendTouchMove((int) tx, (int) ty);
            else
                TouchInput::sendTouchMove((int)(py * 2.f - (float) tx), (int)(px * 2.f - (float) ty));
        } else {
            if (isDown) {
                tx = currentTouchX;
                ty = currentTouchY;
                TouchInput::sendTouchUp();
                isDown = false;
            }
        }
        usleep((useconds_t)(currentAimSmooth * 1000.f));
    }
}