# Mundo LV10 login review

The Anoy 4.5.2 (72) login screen can close before its manual exit appears. This branch fixes that UI race. Whether the game accepts a Facebook or X login remains unverified.

## What the branch changes

In `GameWebLoginActivity`, the previous in-process delivery path scheduled a finish at 350 ms and a manual exit at 2,500 ms. Even with the browser still in front, the finish prevented the exit button from appearing. A successful dispatch alone does not tell the activity which screen is in front or whether the game signed in.

The screen now uses the existing `onStop()` cleanup for all dispatched returns. If the screen remains visible, it hides the old page and disables navigation and reload to prevent a second authorization tap. System Back exits the completed browser flow. The existing **Back to game** button becomes visible after 2.5 seconds. The explicit close control stays available throughout.

The change leaves the binary, provider routing, callback data, login validation and game launch logic untouched. It applies only to the built-in **Game web login** screen. An external tab follows a separate lifecycle.

## Binary review

Baseline commit `feafc9b90d5a6e60eabc777b48846febbd935e95` contains the same 7,351,592-byte archive at the repository root and in `xlox/app/libs`. Gradle uses the second copy. Both archives have Git blob ID `8103de7f5c2a31b3a04da21dd715e3e208126efc`. The SHA-256 digest matches the project's pinned value.

```text
444ddceef8473690057a824ee36d967737861bb92d64a7619d44a9ece263f6e4
```

| Component | Static findings |
| --- | --- |
| AAR and nested JAR | Both passed ZIP integrity checks. |
| Android manifest | 51 activities, one activity alias, 25 services, 25 providers and one receiver before manifest merging. |
| classes.jar | 678,254 bytes. All 522 classes disassembled using JDK 21 javap. 395 classes are in the obfuscated internal package, 101 in the manifest package, 9 in the external API package and 17 elsewhere. |
| MundoIntermediary | The manifest specifies singleTask and noHistory. Bytecode shows onCreate and onNewIntent both handle an incoming intent. onPause calls finish. No evidence here identifies which path ran during a failed sign-in. |
| libixord1fyrx8dy.so | 1,154,352 bytes. Stripped ARM64 ELF shared library. |
| libmundoproxy.so | 16,514,296 bytes. Stripped ARM64 ELF shared library. |

The review covered class disassembly, selected lifecycle methods, ELF headers, dependencies and dynamic symbols. The native implementations were not reconstructed. Matching hashes establish which binary was reviewed. They cannot establish its behavior in a live session.

## Verification

- A local JVM simulation ran the original and updated return and stop methods with a fake clock and stand-in views. The old in-process case finished at 350 ms and never showed the fallback. The updated case stayed open and showed it at 2,500 ms. Stopping after dispatch still finished the screen. Stopping during an unfinished login did not.
- The Android wiring suite passed 17 checks including the new regression check. RuntimeFixesTest passed 18 groups and GameWebFlowTest passed 19. These tests use local fixtures.
- The branch has not been built into an APK or tested against live providers.

## Device checks still needed

Use a test account and run Facebook and X separately. Record only the app version, provider, visible screen title and outcome. Keep account information, URLs, cookies and authorization data out of logs and issue reports.

1. Confirm whether the browser says **Game web login**. Record external tabs separately.
2. Check whether the game returns directly, shows an authorization error, or leaves the browser in front. If the built-in browser stays visible after dispatch, check that **Back to game** appears and that Back cannot reopen the approval page.
3. Confirm sign-in inside the game. The loader's **Running** label tracks process state only. A return to the dashboard or an authorization error is still a failed end-to-end test.
4. Compare with sign-in in the official standalone game on the same device. A failure there too warrants checking the provider or game account before attributing the issue to the container.
