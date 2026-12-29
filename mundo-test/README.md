# mundo-test/ — isolated custom Mundo AAR test build

This is a **self-contained copy** of the Anoy Hax Android project used only to
test a custom Mundo AAR. It exists so the working application in `xlox/` is
never touched by AAR experiments.

## Isolation guarantees

| | |
|---|---|
| Source | independent copy of `xlox/` at branch tip `6ccdef5` |
| Application ID | `com.xlox.mundotest` (production is `com.xlox`) — installs side by side, never updates the installed app |
| Signing key | generated fresh in CI (`mundotest.jks`, `changeit`), production `xlox.jks` is **never** used or copied |
| Publishing | none — no release, no asset upload, no panel, no Supabase, no Vercel |
| Flavors | `anoy` only — Kenny is never built |
| QA | no 40-minute emulator QA; compile + dependency verification + quick smoke only |

## Layout

- `mundo-test/xlox/` — the isolated project (identical source, different build config)
- `mundo-test/custom-aar/` — upload your custom AAR here
- `mundo-test/workflow/` — the manually triggered test build workflow

## Original project

`xlox/` at the repository root is **not modified** by anything under
`mundo-test/`. Verify with:

    git status --porcelain -- xlox

which stays empty.
