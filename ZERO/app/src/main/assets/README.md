This directory holds `sock64` — the bundled in-game daemon that the ZERO
overlay launches (filesDir/sock64) to read game memory in the BlackBox
container.

In CI it is compiled from `Sock/src/jni` (arm64-v8a) and placed here before
`assembleRelease` runs. For a local build, put an arm64-v8a `sock64` binary
here yourself.

It is NOT committed (see root .gitignore).
