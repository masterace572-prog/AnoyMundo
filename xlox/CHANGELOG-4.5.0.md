# Anoy 4.5.0 (45)

Clean-source release. Install over your existing app — do not
uninstall or clear app/container data.

## Engine

- **LV10 Mundo is now the only engine.** The normal-core build
  (old `anoy` flavor) is retired permanently; there is only the
  LV10 build from now on.

## Login

- **Facebook sign-in happens inside the loader.** The login page
  opens in the app's built-in browser and the return goes straight
  back into the game — no external browser involved.
- All experimental Twitter/X login workarounds have been removed;
  the source is back to the clean baseline.

## Other

- Device-ID changer unchanged.
- KennyPvt build removed (it was already discontinued; BGMI only).

## Updating

Install the new APK over the old one. The in-app updater keeps
working with the same release asset name.
