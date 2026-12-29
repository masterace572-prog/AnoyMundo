# Custom Mundo AAR upload location

**Put your custom AAR in this exact folder:**

    mundo-test/custom-aar/

Rules:
- Any file name is fine, but `mundo-release.aar` is the slot that gets swapped
  into the test project automatically. If you upload a differently named file,
  tell me the name and I will use it.
- Only upload the AAR itself. No keystores, no passwords, no production
  signing material — the test build generates its own throwaway key.
- The AAR must be arm64-v8a only. The app is built with
  `abiFilters 'arm64-v8a'`, so other ABIs are ignored.
- This folder is inside the test branch only and never reaches production,
  releases, Supabase or Vercel.

Once you confirm the upload, Phase 2 begins: manifest, classes, native
libraries, ABIs, dependencies and permissions are inspected, then swapped in
only inside `mundo-test/`.
