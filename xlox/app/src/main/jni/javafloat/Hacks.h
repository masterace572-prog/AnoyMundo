#ifndef HACK_H
#define HACK_H

#include "socket.h"
#include <cmath>

Request request;
Response response;
char extra[30];
int botCount, playerCount;
Color clrEnemy, clrFilled, clrEdge, clrBox, clrSkeleton;
Options options { 1, -1, false, 1, false, 201, false };

// ---- App-side aim touch ----------------------------------------------------
// The game-side payload simulates touch through /dev/input, which needs
// root. This overlay-side implementation drags a virtual finger injected
// straight into the game window (same uid in the container - no root).
// Finger state persists across frames; the finger lifts as soon as the mode
// is disarmed or no valid target is inside the FOV circle.
static float aimFingerX = -1.0f, aimFingerY = -1.0f;
static bool aimFingerDown = false;

static void aimTouchRelease(ESP &esp) {
    if (aimFingerDown) {
        esp.AimTouch(0, 0, false);
        aimFingerDown = false;
    }
    aimFingerX = aimFingerY = -1.0f;
}

void runAimTouch(ESP esp, const Response &resp, Vec2 center) {
    if (!options.aimTouch || options.openState != 0 || !resp.Success) {
        aimTouchRelease(esp);
        return;
    }
    // Base point of the virtual finger: the right-side camera area
    // (user-tuned via the Touch X / Touch Y sliders).
    float baseX = options.touchX > 0 ? (float) options.touchX : center.x * 1.5f;
    float baseY = options.touchY > 0 ? (float) options.touchY : center.y;

    // Best target: crosshair or distance priority (Aim By), head/body/pelvis
    // point (Target), inside the FOV circle only.
    float bestScore = 1e9f;
    bool found = false;
    Vec2 target = Vec2(0, 0);
    for (int i = 0; i < resp.PlayerCount; i++) {
        const PlayerData &pl = resp.Players[i];
        if (pl.isBot && !options.aimAI) continue;
        if (pl.isKnocked && !options.pour) continue;
        Vec2 tp;
        if (options.aimbotmode == 1 && pl.Bone.isBone) {
            tp = pl.Bone.head;
        } else if (options.aimbotmode == 1) {
            tp = Vec2((pl.Precise.X + pl.Precise.Z) / 2.0f, pl.Precise.Y);
        } else if (options.aimbotmode == 3) {
            tp = Vec2((pl.Precise.X + pl.Precise.Z) / 2.0f,
                      pl.Precise.Y + (pl.Precise.W - pl.Precise.Y) * 0.75f);
        } else {
            tp = Vec2((pl.Precise.X + pl.Precise.Z) / 2.0f,
                      pl.Precise.Y + (pl.Precise.W - pl.Precise.Y) * 0.4f);
        }
        float errX = tp.x - center.x, errY = tp.y - center.y;
        float err = sqrtf(errX * errX + errY * errY);
        if (options.aimingRange > 0 && err > (float) options.aimingRange) continue;
        float score = (options.priority == 1) ? err : pl.Distance;
        if (score < bestScore) {
            bestScore = score;
            target = tp;
            found = true;
        }
    }
    if (!found) {
        aimTouchRelease(esp);
        return;
    }

    // Drag towards the target: error-scaled step, smoothed, per-frame clamp;
    // the finger never leaves the Touch Range circle around its base point.
    float ex = target.x - center.x, ey = target.y - center.y;
    float speed = (float) (options.aimingSpeed > 0 ? options.aimingSpeed : 20) / 40.0f;
    float smooth = 1.0f - (float) (options.aimSmooth > 0 ? options.aimSmooth : 18) / 150.0f;
    float stepX = ex * speed * smooth;
    float stepY = ey * speed * smooth;
    const float maxStep = 90.0f;
    if (stepX > maxStep) stepX = maxStep; else if (stepX < -maxStep) stepX = -maxStep;
    if (stepY > maxStep) stepY = maxStep; else if (stepY < -maxStep) stepY = -maxStep;

    if (aimFingerX < 0.0f) {
        aimFingerX = baseX;
        aimFingerY = baseY;
    }
    aimFingerX += stepX;
    aimFingerY += stepY;
    float dx = aimFingerX - baseX, dy = aimFingerY - baseY;
    float rr = sqrtf(dx * dx + dy * dy);
    float maxR = options.touchRange > 0 ? (float) options.touchRange : 300.0f;
    if (rr > maxR) {
        aimFingerX = baseX + dx / rr * maxR;
        aimFingerY = baseY + dy / rr * maxR;
    }
    esp.AimTouch(aimFingerX, aimFingerY, true);
    aimFingerDown = true;
}

bool isPositionValid(Vec2 position) {
    return (position.x > request.ScreenWidth || position.y > request.ScreenHeight || position.x < 0.0f || position.y < 0.0f);
}

bool isDotUnderCircle(Vec2 pos, float radius) {
    float diffX = abs(pos.x), diffY = abs(pos.y);
    return (diffX * diffX + diffY * diffY) <= radius;
}

int isOutsideSafezone(Vec2 pos, Vec2 screen) {
    Vec2 mSafezoneTopLeft(screen.x * 0.04f, screen.y * 0.04f);
    Vec2 mSafezoneBottomRight(screen.x * 0.96f, screen.y * 0.96f);

    int result = 0;
    if (pos.y < mSafezoneTopLeft.y) {
        result |= 1;
    }
    if (pos.x > mSafezoneBottomRight.x) {
        result |= 2;
    }
    if (pos.y > mSafezoneBottomRight.y) {
        result |= 4;
    }
    if (pos.x < mSafezoneTopLeft.x) {
        result |= 8;
    }
    return result;
}

Vec2 pushToScreenBorder(Vec2 Pos, Vec2 screen, int borders, int offset) {
    int x = (int) Pos.x;
    int y = (int) Pos.y;
    if ((borders & 1) == 1) {
        y = 0 - offset;
    }
    if ((borders & 2) == 2) {
        x = (int) screen.x + offset;
    }
    if ((borders & 4) == 4) {
        y = (int) screen.y + offset;
    }
    if ((borders & 8) == 8) {
        x = 0 - offset;
    }
    return Vec2(x, y);
}

void DrawESP(ESP esp, int screenWidth, int screenHeight) {
    botCount = 0;
    playerCount = 0;
    // No game client yet: draw nothing. Without this guard the very first
    // frame would do socket I/O on an invalid descriptor and tear down the
    // listening server before libJava.so ever connects.
    if (!g_connected || clientD <= 2) {
        return;
    }
    request.ScreenHeight = screenHeight;
    request.ScreenWidth = screenWidth;
    request.options = options;
    // Touch simulation runs overlay-side now (same-uid input injection, no
    // root): never let the game side double-drag the camera.
    request.options.aimTouch = false;
    request.Mode = InitMode;

    send((void *) &request, sizeof(request));
    if ((int) receive((void *) &response) <= 0) {
        // Game side went away mid-frame; drop the connection so the server
        // accepts the next one instead of drawing garbage.
        g_connected = 0;
        CloseClient();
        return;
    }

    float mScaleX = screenWidth / (float) 2340;
    float mScaleY = screenHeight / (float) 1080;
    Vec2 screen = Vec2(screenWidth, screenHeight);
    Vec2 center = Vec2(screenWidth / 2, screenHeight / 2);

	esp.DrawTextName(Color(255, 0, 0, 255), Vec2(210, 50), (mScaleY * 35), response.Identified);
	
    if (response.Success) {
	    if (options.openState == 0) {
            esp.DrawCircle(Color(250, 0, 0), center, request.options.aimingRange, (mScaleY * 1.4f));
        }

        for (int i = 0; i < response.PlayerCount; i++) {
            PlayerData player = response.Players[i];
			
            if (player.isBot) {
                botCount++;
                clrFilled = Color(255, 255, 255, 40);
                clrEnemy = Color(255, 255, 255,255);
                clrEdge = Color(255, 255, 255, 150);
                clrSkeleton = Color(255, 255, 255, 200);
                clrBox = Color(255, 255, 255,200);
            }
			else {
                playerCount++;
                clrFilled = Color::Transform(player.Distance, 40);
                clrEnemy = Color::Transform(player.Distance, 255);
                clrEdge = Color::Transform(player.Distance, 150);
                clrSkeleton = Color::Transform(player.Distance, 200);
                clrBox = Color::Transform(player.Distance, 200);
            }

            if (player.Precise.X < center.x && player.Precise.Z > center.x && player.Precise.Y < center.y && player.Precise.W > center.y) {
                clrEnemy = Color(0, 255, 0, 255);
                clrSkeleton = Color(0, 255, 0, 200);
                clrBox = Color(0, 255, 0, 200);
                clrFilled = Color(0, 255, 0, 30);
            }

            if (isPositionValid(player.Location)) {
                int borders = isOutsideSafezone(player.Location, screen);
                if (isr360Alert && borders != 0) {
                    Vec2 hintDotRenderPos = pushToScreenBorder(player.Location, screen, borders, (int)(mScaleY * 25));
                    Vec2 hintTextRenderPos = pushToScreenBorder(player.Location, screen, borders, -(int)(mScaleY * 40));
                    esp.DrawFilledCircle(clrEdge, hintDotRenderPos, (mScaleY * 100));
                    sprintf(extra, "%0.0fm", player.Distance);
                    if (player.isBot) {
                    	esp.DrawText(Color(0, 0 ,0, 150), extra, hintTextRenderPos, (mScaleY * 30));
            		}
					else {
						esp.DrawText(Color(255, 255, 255, 150), extra, hintTextRenderPos, (mScaleY * 30));
                	}
		    	}
            }
			else {
                if (isSkelton && player.Bone.isBone) {
					float skelSize = (mScaleY * 3.5f);
					float headsize = (mScaleY * 7.0f);
					float distanceFromCamera = player.Distance;
					float minHeadSize = (mScaleY * 2.0f);
					// Decrease headsize by 0.1 for every unit beyond 10 meters, with a minimum size of 4.0
					headsize = std::max(minHeadSize, headsize - std::min((distanceFromCamera - 10.0f) * 0.1f, 0.1f));
					esp.DrawFilledCircle(clrSkeleton, player.Bone.head, static_cast<int>(headsize));
                    esp.DrawLine(clrSkeleton, skelSize,
					    Vec2(player.Bone.head.x, player.Bone.head.y),
                        Vec2(player.Bone.neck.x, player.Bone.neck.y));
                    esp.DrawLine(clrSkeleton, skelSize,
                        Vec2(player.Bone.neck.x, player.Bone.neck.y),
                        Vec2(player.Bone.cheast.x, player.Bone.cheast.y));
                    esp.DrawLine(clrSkeleton, skelSize,
                        Vec2(player.Bone.cheast.x, player.Bone.cheast.y),
                        Vec2(player.Bone.pelvis.x, player.Bone.pelvis.y));
                    esp.DrawLine(clrSkeleton, skelSize,
                        Vec2(player.Bone.neck.x, player.Bone.neck.y),
                        Vec2(player.Bone.lSh.x, player.Bone.lSh.y));
                    esp.DrawLine(clrSkeleton, skelSize,
                        Vec2(player.Bone.neck.x, player.Bone.neck.y),
                        Vec2(player.Bone.rSh.x, player.Bone.rSh.y));
                    esp.DrawLine(clrSkeleton, skelSize,
                        Vec2(player.Bone.lSh.x, player.Bone.lSh.y),
                        Vec2(player.Bone.lElb.x, player.Bone.lElb.y));
                    esp.DrawLine(clrSkeleton, skelSize,
                        Vec2(player.Bone.rSh.x, player.Bone.rSh.y),
                        Vec2(player.Bone.rElb.x, player.Bone.rElb.y));
                    esp.DrawLine(clrSkeleton, skelSize,
                        Vec2(player.Bone.lElb.x, player.Bone.lElb.y),
                        Vec2(player.Bone.lWr.x, player.Bone.lWr.y));
                    esp.DrawLine(clrSkeleton, skelSize,
                        Vec2(player.Bone.rElb.x, player.Bone.rElb.y),
                        Vec2(player.Bone.rWr.x, player.Bone.rWr.y));
                    esp.DrawLine(clrSkeleton, skelSize,
                        Vec2(player.Bone.pelvis.x, player.Bone.pelvis.y),
                        Vec2(player.Bone.lTh.x, player.Bone.lTh.y));
                    esp.DrawLine(clrSkeleton, skelSize,
                        Vec2(player.Bone.pelvis.x, player.Bone.pelvis.y),
                        Vec2(player.Bone.rTh.x, player.Bone.rTh.y));
                    esp.DrawLine(clrSkeleton, skelSize,
                        Vec2(player.Bone.lTh.x, player.Bone.lTh.y),
                        Vec2(player.Bone.lKn.x, player.Bone.lKn.y));
                    esp.DrawLine(clrSkeleton, skelSize,
                        Vec2(player.Bone.rTh.x, player.Bone.rTh.y),
                        Vec2(player.Bone.rKn.x, player.Bone.rKn.y));
                    esp.DrawLine(clrSkeleton, skelSize,
                        Vec2(player.Bone.lKn.x, player.Bone.lKn.y),
                        Vec2(player.Bone.lAn.x, player.Bone.lAn.y));
                    esp.DrawLine(clrSkeleton, skelSize,
                        Vec2(player.Bone.rKn.x, player.Bone.rKn.y),
                        Vec2(player.Bone.rAn.x, player.Bone.rAn.y));
                }
				
				if (isPlayerHead) {
					clrEnemy.a = 150;
                    esp.DrawFilledCircle(clrEnemy, player.Bone.pelvis, (7.5f * mScaleY)); clrEnemy.a = 255;
				}

                if (isPlayerBox == 1) {
                    esp.DrawRect(clrBox, (mScaleY * 3.5f), Vec2(player.Precise.X, player.Precise.Y), Vec2(player.Precise.Z, player.Precise.W));
                    esp.DrawFilledRect(clrFilled, Vec2(player.Precise.X, player.Precise.Y), Vec2(player.Precise.Z, player.Precise.W));
                }
                else if (isPlayerBox == 2) {
                    esp.DrawRect(clrBox, (mScaleY * 3.5f), Vec2(player.Precise.X, player.Precise.Y), Vec2(player.Precise.Z, player.Precise.W));
                }

                if (!player.isKnocked) {
                    if (isPlayerLine == 1) {
                        if (isPlayerHealth) {
                            esp.DrawLine(clrEnemy, (mScaleY * 1.6f), Vec2(center.x, (mScaleY * 118)), Vec2(player.Bone.head.x,player.Precise.Y - (mScaleY * 85)));
                        }
						else {
                            esp.DrawLine(clrEnemy, (mScaleY * 1.6f), Vec2(center.x, (mScaleY * 118)), Vec2(player.Bone.head.x,player.Precise.Y - (mScaleY * 85)));
                        }
                    }
					else if (isPlayerLine == 2) {
                        esp.DrawLine(clrEnemy, (mScaleY * 1.6f), center, Vec2(player.Bone.head.x, player.Precise.Y));
                    }
					else if (isPlayerLine == 3) {
                        esp.DrawLine(clrEnemy, (mScaleY * 1.6f), Vec2(center.x, screenHeight), Vec2(player.Bone.head.x, player.Precise.W));
                    }
                }

                float boxCenterX = (player.Precise.X + player.Precise.Z) / 2;
				
				if (isPlayerHealth && !player.isKnocked) {
                    float length = (mScaleY * 112);
          			esp.DrawFilledRect(Color(0, 0, 0, 40),
                        Vec2(boxCenterX - length, player.Precise.Y - (mScaleY * 86)),
                        Vec2(boxCenterX + length, player.Precise.Y - (mScaleY * 42)));
          			esp.DrawRect(Color(0, 0, 0, 120), (3 * mScaleY),
                        Vec2(boxCenterX - length, player.Precise.Y - (mScaleY * 86)),
                        Vec2(boxCenterX + length, player.Precise.Y - (mScaleY * 42)));
          			esp.DrawFilledRect(Color(0, 255, 0, 80),
                        Vec2(boxCenterX - length, player.Precise.Y - (mScaleY * 85)),
                        Vec2(boxCenterX - length + (2 * length) * player.Health / 100, player.Precise.Y - (mScaleY * 43)));
                }

                if (isPlayerName || isPlayerTeamID) {
                    esp.DrawFixName(player.PlayerNameByte, player.TeamID, Vec2(boxCenterX, player.Precise.Y - (mScaleY * 22)));
                }

                if (isPlayerDist) {
                    esp.DrawDistance(player.Distance, Vec2(boxCenterX, player.Precise.Y - (mScaleY * 10)), mScaleY * 24);
                }

                if (isEnemyWeapon) {
                    esp.DrawWeapon(Color::GetColor(player.TeamID), player.Weapon.id, player.Weapon.ammo, player.Weapon.maxammo, Vec2(boxCenterX, player.Precise.W + (mScaleY * 30)), mScaleY * 24);
                }
            }
        }
 
        if (isGrenadeWarning) {
            for (int i = 0; i < response.GrenadeCount; i++) {
                Vec2 grenadePos = response.Grenade[i].Location;
                bool offscreen = isPositionValid(grenadePos);
                if (offscreen) {
                    int borders = isOutsideSafezone(grenadePos, screen);
                    if (borders != 0) {
                        grenadePos = pushToScreenBorder(grenadePos, screen, borders, static_cast<int>(mScaleY * 28));
                    }
                }

                const char *grenadeLabel = "Grenade";
                const char *warningLabel = "[ WARNING ] : GRENADES NEAR YOU !!";
                Color grenadeColor = FRAGColor();
                Color labelColor = FRAGColor();
                Color warningColor = Color(255, 0, 0);
                bool showWarningLabel = true;
                float warningY = screenHeight / 5.0f;
                float warningSize = mScaleY * 30.0f;

                switch (response.Grenade[i].type) {
                    case 1:
                        grenadeLabel = "Grenade";
                        warningLabel = "[ WARNING ] : GRENADES NEAR YOU !!";
                        grenadeColor = FRAGColor();
                        labelColor = FRAGColor();
                        showWarningLabel = true;
                        warningY = screenHeight / 5.0f;
                        warningSize = mScaleY * 30.0f;
                        break;
                    case 2:
                        grenadeLabel = "Molotov";
                       // warningLabel = "[ WARNING ] : MOLOTOV NEAR YOU !!";
                        grenadeColor = FRAGColor();
                        labelColor = FRAGColor();
                        showWarningLabel = false;
                       /* warningY = screenHeight / 7.0f;
                        warningSize = mScaleY * 26.0f;*/
                        break;
                    case 3:
                        grenadeLabel = "Stun";
                        grenadeColor = Color(255, 0, 0);
                        labelColor = Color(255, 0, 0);
                        showWarningLabel = false;
                        break;
                    case 4:
                        grenadeLabel = "Smoke";
                        grenadeColor = Color(255, 0, 0);
                        labelColor = Color(255, 0, 0);
                        showWarningLabel = false;
                        break;
                    default:
                        grenadeLabel = "Warning";
                        grenadeColor = FRAGColor();
                        labelColor = Color(255, 0, 0);
                        showWarningLabel = false;
                        break;
                }

                if (showWarningLabel) {
                    esp.DrawText1(warningColor, warningLabel, Vec2(screenWidth / 2.0f, warningY), warningSize);
                }

                snprintf(extra, sizeof(extra), "%s(%0.0f)", grenadeLabel, response.Grenade[i].Distance);
                esp.DrawCircle(grenadeColor, grenadePos, mScaleY * 18, mScaleY * 4);
                esp.DrawText1(labelColor, extra, Vec2(grenadePos.x, grenadePos.y - 30), mScaleY * 25);
            }
        }

        for (int i = 0; i < response.VehicleCount; i++) {
            if (!isPositionValid(response.Vehicles[i].Location)) {
                esp.DrawVehicles(response.Vehicles[i].VehicleName, response.Vehicles[i].Distance, response.Vehicles[i].Health, response.Vehicles[i].Fuel,
                    Vec2(response.Vehicles[i].Location.x, response.Vehicles[i].Location.y));
            }
        }
		
        for (int i = 0; i < response.ItemsCount; i++) {
            if (!isPositionValid(response.Items[i].Location)) {
                esp.DrawItems(response.Items[i].ItemName, response.Items[i].Distance,
                    Vec2(response.Items[i].Location.x, response.Items[i].Location.y));
            }
        }
    }

    // App-side aim touch (Aim Touch mode): drags the camera finger onto the
    // best target; lifts the finger when disarmed or no target is in the FOV.
    runAimTouch(esp, response, center);

    if (botCount + playerCount > 0) {
        esp.DrawEnemyCount(Color(255, 175, 20),
                           Vec2(screenWidth / 2 - screenHeight / 9, screenHeight / 14.2f),
                           Vec2(screenWidth / 2 + screenHeight / 9, screenHeight / 9.3f));
        sprintf(extra, "%d", playerCount + botCount);
        esp.DrawText(Color(0, 0, 0), extra, Vec2(screenWidth / 2, screenHeight / 10),
                     screenHeight / 35);
    } else {
        esp.DrawEnemyCount(Color(91, 255, 79),
                           Vec2(screenWidth / 2 - screenHeight / 9, screenHeight / 14.2f),
                           Vec2(screenWidth / 2 + screenHeight / 9, screenHeight / 9.3f));
        esp.DrawText(Color(0, 0, 0), OBFUSCATE("CLEAR"), Vec2(screenWidth / 2, screenHeight / 10),
                     screenHeight / 35);
    }
}
#endif // HACK_H