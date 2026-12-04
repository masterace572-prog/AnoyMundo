# Anoy Hax 3.0 · Anox Mono

The reference is the Android design system on Anox branch `arena/d617dc84-anox`, commit `44461a15c5533df0b85988935522b84c455e187d`. The Android implementation here uses Java, XML layouts and Material Views. [Anox design system](https://github.com/masterace572-prog/Anox/blob/44461a15c5533df0b85988935522b84c455e187d/DESIGN_SYSTEM.md)

## Colour and type

The hexadecimal values live in `app/src/main/res/values/colors.xml`. Each palette in `palettes.xml` maps them to semantic attributes consumed by layouts, state lists, Java status text and sheets. Dark is the initial appearance. System follows the Android night setting. Explicit Light, Dark and AMOLED choices and the Reduce motion switch use the flavor's private preferences. Platform window and navigation bars use theme-appropriate icon contrast.

| Role | Dark | Light | AMOLED |
| --- | --- | --- | --- |
| Background | #101010 | #F8F8F6 | #000000 |
| Surface | #191919 | #FFFFFF | #0A0A0A |
| Elevated | #222222 | #EFEFEC | #141414 |
| Highest | #2A2A2A | #E4E4E0 | #1F1F1F |
| Sunken | #141414 | #F1F1EE | #050505 |
| Primary text | #F5F5F5 | #151515 | #FFFFFF |
| Secondary | #B0B0B0 | #5C5C5C | #B0B0B0 |
| Muted | #8A8A8A | #707070 | #8A8A8A |
| Border | #303030 | #DDDDD9 | #2A2A2A |
| Strong border | #4A4A4A | #C4C4C0 | #3A3A3A |
| Primary action | #F2F2F2 | #151515 | #F2F2F2 |
| On action | #101010 | #FFFFFF | #000000 |

Inter Regular and Medium provide the 28sp sign-in heading, 22sp screen titles, 18sp header titles, 14–16sp body and 12–13sp metadata. JetBrains Mono distinguishes keys and technical information. Local Lucide outline vectors use the shipped ISC licence. Telegram uses a blue brand glyph. KennyPvt supplies its own launcher and sign-in artwork.

## Components and screens

- Primary actions have a 48–52dp minimum height, a solid fill and centered contents. Secondary actions use a neutral outline. Floating buttons put a 40dp disc inside a 48dp target.
- Sign-in scrolls as one form. A monochrome mark and wordmark sit above a full-width surface. The field dedicates space to visibility, with paste in a separate target. The branding and footer yield their space when the keyboard opens.
- The custom splash animates measured text using opacity and translation. The system startup window owns the launcher artwork. A completed update check can route immediately. Reduced motion displays the final word.
- Home places the account summary below a compact header. The real announcement, game metadata and action share a scroll view. Settings and Back are labelled header buttons. The pager retains page positions and swipe navigation.
- Settings uses flat groups for Appearance, Licence, Updates, Device, Support and Account. Theme choices use the shared sheet. Read-only values have no chevron.
- Update presentation consumes the existing status, progress, byte and version values. The full-screen retry layout accepts a title, reason, glyph and callback. Sheet dismissibility continues to come from the caller.
- Maintenance arrives as a free-form licensing reason. The app shows that text in the existing retryable notice. Reliably routing to a dedicated maintenance page would require a stable reason code shared by native and server implementations.

## Visual review

The optional `:review` module shares production resources and a small allowlist of Java presentation classes. Its separate app IDs can coexist with installed applications. It contains fixture data, has no game runtime, and does not contact the panel. Choose a screen from the gallery, or choose a palette in Settings. The two debug gallery APKs and emulator captures are produced by **Android UI QA** with **presentation_only** selected.
