package com.xlox.jfloat;

import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.system.Os;
import android.util.Log;

import com.xlox.utils.GameTarget;
import com.xlox.utils.LibManager;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.InputStreamReader;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;

/**
 * Owns the Java floating mode overlay lifecycle for the loader UI:
 *
 *   begin()       - start the Overlay service (ESP canvas + socket server).
 *                   Called right before the game launch so the server is
 *                   already listening when the daemon attaches.
 *   startDaemon() - execute the library package's sock64 ESP daemon with
 *                   0777 permissions once the game is running; it finds the
 *                   virtual game process and connects to the socket server.
 *   showMenu()    - start the floating icon / mod menu (and stop it cleanly).
 *   stop()        - tear everything down (game stopped or launch failed).
 *
 * The menu appears MENU_DELAY_MS after the game has launched.
 */
public final class FloatRuntime {

    private static final String TAG = "FloatRuntime";

    /** The floating menu opens ~5 s after the game has launched. */
    public static final long MENU_DELAY_MS = 5000L;

    /** The daemon starts this long after the game reports running: the game
     * must be fully up (memory maps ready) before sock64 attaches, or ESP
     * reads garbage. */
    public static final long DAEMON_DELAY_MS = 6000L;
    /** Once the supervisor runs, it waits this long for the game's PID report
     * (BoxApplication writes it once the process is alive) before each try. */
    private static final long PID_WAIT_MS = 15_000L;

    private static final Handler main = new Handler(Looper.getMainLooper());

    private static boolean active;
    private static boolean menuShown;

    private static final Runnable showMenu = new Runnable() {
        @Override
        public void run() {
            Context app = pendingApp;
            if (!active || app == null) return;
            menuShown = true;
            try {
                app.startService(new Intent(app, FloatMenu.class));
                Log.i(TAG, "Floating menu shown");
            } catch (Throwable t) {
                Log.e(TAG, "Could not start the floating menu", t);
            }
        }
    };

    private static Context pendingApp;

    /** The sock64 ESP daemon process (Java floating mode only). */
    private static Process daemon;
    private static Thread supervisor;
    private static Thread watchdog;
    /** True once the daemon attached to the game at least once this run;
     * the watchdog only force-restarts a silent daemon after that. */
    private static volatile boolean daemonEverConnected;
    private static volatile long lastConnectedAt;

    /** The daemon's last output line - drawn on the overlay's waiting status. */
    private static volatile String daemonStatus = "";

    /**
     * The daemon's own last printed line (e.g. "Game is not running"). Kept
     * separate so supervisor messages ("exited, retrying") never overwrite
     * the daemon's actual reason on the overlay.
     */
    private static volatile String lastDaemonLine = "";

    /** Written by BoxApplication inside the virtual game process (same uid). */
    private static final String PROC_STATUS_FILE = "jfloat_proc_status.txt";
    /** Older reports describe a previous game launch - ignore them. */
    private static final long PROC_STATUS_MAX_AGE_MS = 3 * 60_000L;
    /** Patched-with-the-stub-name copy of sock64 (the original stays pristine). */
    private static final String PATCHED_NAME = "sock64.patched";

    /** Bumped on every build that changes the overlay diag, so a device
     * report's tag unambiguously identifies the build it came from. */
    private static final String DIAG_BUILD = "p10";

    /** su availability for this launch (reset on every startDaemon). */
    private static volatile Boolean rootState;

    /**
     * Compact live diagnostic drawn on the overlay even while the ESP is up:
     * "p4F pid=12345 mem=OK sock=up". mem= tells whether the game process's
     * /proc/<pid>/mem is readable WITHOUT root (what sock64 needs); sock=
     * tells whether the daemon process is alive. This is the on-device answer
     * to "is sock64 running and can it read the game?".
     */
    private static volatile String liveDiag = "";

    /** Live diagnostic line for the overlay (may be empty before the daemon runs). */
    public static String liveDiag() {
        return liveDiag;
    }

    /**
     * sock64 BGMI-branch fingerprint (file offset == va, first PT_LOAD at 0):
     *   0x8c90 adrp x0, #0x3c000      } load "com.pubg.imobile" into x0
     *   0x8c94 add  x0, x0, #0x218    }
     *   0x8c98 bl   getPid            -> w0 = pid (0 when not found)
     *   0x8c9c mov  w8, #3            -> game type BGMI (must stay!)
     *   0x8ca0 str  w0, [x24,#0x10]
     *   0x8ca4 str  w8, [x19,#0x64]
     *   0x8ca8 cbz  w0, #0xd14c       -> "Game is not running" when w0 == 0
     * Once we force the PID we no longer need the string pointer, so the two
     * string-load insns become movz/movk w0,#pid and the call becomes a nop.
     */
    private static final long GETPID_IMOBILE_SITE = 0x8c90L;
    private static final byte[] GETPID_IMOBILE_ORIG = hex("a001009000600891b4f4ff97");
    /** AArch64 NOP, used to neutralize the getPid call. */
    private static final int NOP = 0xD503201F;
    private FloatRuntime() {
    }

    /** Last daemon output line, for the overlay's waiting status. */
    public static String daemonStatus() {
        return daemonStatus;
    }

    public static synchronized boolean isActive() {
        return active;
    }

    /** Start the socket server + transparent ESP canvas. Idempotent. */
    public static synchronized void begin(Context context) {
        Context app = context.getApplicationContext();
        pendingApp = app;
        if (active) return;
        active = true;
        menuShown = false;
        try {
            app.startService(new Intent(app, Overlay.class));
            Log.i(TAG, "Java floating mode: overlay server starting");
        } catch (Throwable t) {
            active = false;
            Log.e(TAG, "Could not start the overlay service", t);
        }
    }

    /** Show the floating icon/menu MENU_DELAY_MS from now (once per begin()). */
    public static synchronized void scheduleMenu(Context context) {
        if (!active) return;
        pendingApp = context.getApplicationContext();
        main.removeCallbacks(showMenu);
        main.postDelayed(showMenu, MENU_DELAY_MS);
    }

    /**
     * Execute the library package's sock64 ESP daemon. It runs as the
     * loader's uid, finds the virtual game process (same uid - the container
     * hosts it) and connects to the Overlay socket server. Idempotent.
     *
     * The daemon one-shot scans for the game (pidof + /proc cmdline) and
     * exits when it finds nothing, so a supervisor restarts it until the
     * socket reports a connection (game boot takes a while), keeps it alive
     * while connected, and restarts it if it dies mid-game. For the scan to
     * hit, BoxApplication renames the virtual game process to the game
     * package name (the container can leave it as "com.xlox:stubN") and
     * reports the outcome in a status file; when the rename did not stick,
     * the supervisor patches a copy of sock64 to scan for the stub's real
     * OS name instead.
     */
    public static synchronized void startDaemon(Context context) {
        Context app = context.getApplicationContext();
        pendingApp = app;
        if (!active) return;
        if (supervisor == null || !supervisor.isAlive()) {
            daemonStatus = "";
            lastDaemonLine = "";
            liveDiag = "";
            daemonEverConnected = false;
            lastConnectedAt = 0;
            rootState = null; // re-probe su each launch (a grant prompt may be answered late)
            supervisor = new Thread(() -> supervise(app), "jfloat-daemon");
            supervisor.setDaemon(true);
            supervisor.start();
        }
        // The watchdog lives next to the supervisor: it resurrects the ESP
        // overlay service if the system kills it mid-game and force-restarts
        // a daemon whose socket went silent while the process stayed alive.
        if (watchdog == null || !watchdog.isAlive()) {
            watchdog = new Thread(() -> watch(app), "jfloat-watchdog");
            watchdog.setDaemon(true);
            watchdog.start();
        }
    }

    /** Watchdog: keeps the overlay service and the daemon honestly alive. */
    private static void watch(Context app) {
        while (active) {
            try {
                // The overlay service owns the ESP canvas + socket server; it
                // is START_NOT_STICKY, so an OEM/system kill leaves the icon
                // running but the ESP gone. Bring it back.
                if (Overlay.nativeLoaded && !Overlay.isRunning()) {
                    Log.w(TAG, "Overlay service not running - restarting it");
                    app.startService(new Intent(app, Overlay.class));
                }
                if (Overlay.nativeLoaded && Overlay.isConnected()) {
                    lastConnectedAt = System.currentTimeMillis();
                } else if (daemonEverConnected && lastConnectedAt > 0) {
                    // Daemon process alive but the socket has been dead for
                    // 15 s after a successful attach: it is stuck - kill it
                    // and let the supervisor respawn it (fresh game PID).
                    Process d;
                    synchronized (FloatRuntime.class) {
                        d = daemon;
                    }
                    if (d != null && System.currentTimeMillis() - lastConnectedAt > 15_000L) {
                        Log.w(TAG, "sock64 alive but socket silent 15s - forcing restart");
                        d.destroy();
                        lastConnectedAt = System.currentTimeMillis();
                    }
                }
            } catch (Throwable t) {
                Log.w(TAG, "watchdog error", t);
            }
            if (!sleepQuietly(3000)) break;
        }
    }

    /** Supervise sock64: (re)start it until the ESP socket connects. */
    private static void supervise(Context app) {
        File sock = LibManager.sock64File(app);
        if (!sock.isFile()) {
            daemonStatus = "sock64 missing from library";
            Log.w(TAG, "sock64 missing from the library package - ESP daemon not started");
            return;
        }
        int attempts = 0;
        boolean everConnected = false;
        String procReport = null;
        String kernelName = null;
        boolean pidForced = false;
        // This device denies no-root /proc/<pid>/mem reads (maps=DENIED), so
        // the daemon cannot read the game as the app uid. With su available,
        // run it as root instead - exactly how the stock ChickenDinner root
        // mode works. Probed once per launch; the grant prompt may appear.
        final boolean root = detectRoot();
        while (active && attempts < 40) {
            attempts++;
            // Wait for the game to be truly up: BoxApplication writes its PID
            // once the virtual process is alive. Launching sock64 before that
            // would scan a game that is not ready yet (ESP needs the memory
            // maps). Poll until the report appears (or this wait times out and
            // we try anyway with whatever name patch is possible).
            procReport = awaitProcReport(app, PID_WAIT_MS);
            kernelName = kernelNameOf(procReport);
            int gamePid = reportPid(procReport);
            // Same thing sock64 needs: read the game process's memory without
            // root. If this is DENIED, sock64 connects but reads nothing and
            // the ESP stays "CLEAR" forever - the answer shows on the overlay.
            String memProbe = probeGameMemory(gamePid);
            // The container virtualizes /proc/self/cmdline INSIDE the game
            // process, and the daemon runs OUTSIDE the container's hooks:
            // its pidof//proc scan sees a kernel-truth name that may be
            // neither the package nor patchable into the binary. The sure
            // fix is to hand the daemon the game's PID (from the status
            // report) directly: patch the getPid("com.pubg.imobile") call
            // site into mov w0,#pid, so discovery cannot miss. The name
            // patch remains as the fallback.
            File binary = patchDaemonForProcess(sock, reportPid(procReport), kernelName);
            pidForced = reportPid(procReport) > 0;
            try {
                // The ESP daemon is executed, not dlopen()'d: it needs 0777.
                Os.chmod(binary.getAbsolutePath(), 0777);
            } catch (Throwable t) {
                //noinspection ResultOfMethodCallIgnored
                binary.setExecutable(true, false);
            }
            Process process;
            try {
                ProcessBuilder builder = root
                        ? new ProcessBuilder("su", "-c", binary.getAbsolutePath())
                        : new ProcessBuilder(binary.getAbsolutePath());
                process = builder.directory(binary.getParentFile())
                        .redirectErrorStream(true)
                        .start();
            } catch (Throwable t) {
                daemonStatus = "sock64 failed to start";
                Log.e(TAG, "Could not execute sock64", t);
                if (!sleepQuietly(3000)) break;
                continue;
            }
            synchronized (FloatRuntime.class) {
                daemon = process;
            }
            Log.i(TAG, "sock64 ESP daemon started (attempt " + attempts + ")");
            liveDiag = DIAG_BUILD + (pidForced ? "F" : "-") + " pid=" + (gamePid > 0 ? gamePid : 0)
                    + " dp=" + (procReport != null ? fieldOf(procReport, "dp=") : "?")
                    + " " + memProbe + " sock=up" + (root ? " root=OK" : " root=no")
                    + (!root && memProbe.contains("EACCES") ? " NEED-ROOT" : "");
            daemonStatus = lastDaemonLine.isEmpty()
                    ? "sock64 running, scanning for the game" : lastDaemonLine;
            // Drain the daemon's output into logcat (a full pipe would stall
            // it) and keep the last line visible on the overlay. This blocks
            // until the daemon exits.
            try (BufferedReader in = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = in.readLine()) != null) {
                    Log.d(TAG, "sock64: " + line);
                    lastDaemonLine = line;
                    daemonStatus = line;
                }
            } catch (Throwable ignored) {
                // Pipe closed because the daemon died or was stopped.
            }
            int code = -1;
            try {
                code = process.waitFor();
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
            }
            synchronized (FloatRuntime.class) {
                if (daemon == process) daemon = null;
            }
            liveDiag = DIAG_BUILD + (pidForced ? "F" : "-") + " pid=" + (gamePid > 0 ? gamePid : 0)
                    + " dp=" + (procReport != null ? fieldOf(procReport, "dp=") : "?")
                    + " " + memProbe + " sock=down(" + code + ")" + (root ? " root=OK" : " root=no")
                    + (!root && memProbe.contains("EACCES") ? " NEED-ROOT" : "");
            if (!active || Thread.currentThread().isInterrupted()) break;
            boolean wasConnected = Overlay.nativeLoaded && Overlay.isConnected();
            if (wasConnected) {
                // The daemon attached to the game once: it gets restarted for
                // as long as the overlay runs. The 40-try cap only guards the
                // initial "find the game" phase.
                everConnected = true;
                daemonEverConnected = true;
                attempts = 0;
            }
            Log.w(TAG, "sock64 exited (code " + code + ", wasConnected=" + wasConnected + ")");
            // Keep the daemon's own last words AND the game-process truth
            // visible - "exit 0, retrying" alone hides the real reason (e.g.
            // "Game is not running" because the kernel name is the stub's).
            String diag = (kernelName != null ? kernelName + " (kernel)"
                    : procReport != null ? shortReport(procReport) : "no proc report")
                    + " " + DIAG_BUILD + (pidForced ? "F" : "-");
            daemonStatus = (lastDaemonLine.isEmpty() ? "" : lastDaemonLine + " · ")
                    + "exit " + code + (wasConnected ? ", reconnecting" : ", retry " + attempts)
                    + " · " + diag;
            if (!sleepQuietly(2500)) break;
        }
        if (active && !everConnected && !Overlay.isConnected()) {
            // Out of tries without ever attaching: say so, with the daemon's
            // own last words, instead of going quiet.
            String diag = (kernelName != null ? kernelName + " (kernel)"
                    : procReport != null ? shortReport(procReport) : "no proc report")
                    + " " + DIAG_BUILD + (pidForced ? "F" : "-");
            daemonStatus = (lastDaemonLine.isEmpty() ? "" : lastDaemonLine + " · ")
                    + "gave up · " + diag + " - restart the game";
            Log.e(TAG, "sock64 never attached after " + attempts + " attempts - giving up");
        }
    }

    /** The game process's kernel-truth PID from its status report, or 0. */
    private static int reportPid(String report) {
        if (report == null) return 0;
        String pid = fieldOf(report, "pid=");
        if (pid == null || !pid.matches("[0-9]{1,7}")) return 0;
        try {
            return Integer.parseInt(pid);
        } catch (Throwable t) {
            return 0;
        }
    }

    /**
     * Is `su` usable (uid=0)? Cached per launch. A Magisk-style grant prompt
     * can block su, so poll exitValue() with a timeout (Process.waitFor(long,
     * unit) needs API 26; the app runs on older hosts too).
     */
    private static boolean detectRoot() {
        Boolean cached = rootState;
        if (cached != null) return cached;
        boolean ok = false;
        Process p = null;
        try {
            p = new ProcessBuilder("su", "-c", "id").redirectErrorStream(true).start();
            long deadline = System.currentTimeMillis() + 8000L;
            Integer code = null;
            while (System.currentTimeMillis() < deadline) {
                try {
                    code = p.exitValue();
                    break;
                } catch (IllegalThreadStateException running) {
                    try {
                        Thread.sleep(150);
                    } catch (InterruptedException interrupted) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
            if (code == null) {
                p.destroy(); // prompt unanswered - treat as no root this launch
            } else {
                String out = readAllText(p);
                ok = code == 0 && out != null && out.contains("uid=0");
            }
        } catch (Throwable t) {
            ok = false;
        }
        rootState = ok;
        Log.i(TAG, "root (su) available: " + ok);
        return ok;
    }

    private static String readAllText(Process p) {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader in = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
            String line;
            while ((line = in.readLine()) != null) sb.append(line).append(' ');
        } catch (Throwable ignored) {
        }
        return sb.toString();
    }

    /**
     * Can this process read the game's memory without root? Exactly what
     * sock64 needs: /proc/<pid>/maps for the layout, then /proc/<pid>/mem at
     * the first mapped address. Returns a short token for the overlay diag:
     * "mem=OK" | "maps=<errno>" | "mem=<errno>" | "mem=?". The errno decides
     * the fix: EPERM = target not dumpable (we set PR_SET_DUMPABLE in-game),
     * EACCES = SELinux denial, ENOENT = stale/wrong pid.
     */
    private static String probeGameMemory(int pid) {
        if (pid <= 0) return "mem=?";
        String firstMap;
        try (BufferedReader reader = new BufferedReader(new FileReader("/proc/" + pid + "/maps"))) {
            firstMap = reader.readLine();
        } catch (Throwable t) {
            return "maps=" + errnoOf(t);
        }
        if (firstMap == null || firstMap.isEmpty()) return "maps=EMPTY";
        long start;
        try {
            int dash = firstMap.indexOf('-');
            start = Long.parseLong(firstMap.substring(0, dash).trim(), 16);
        } catch (Throwable t) {
            return "maps=PARSE";
        }
        try (RandomAccessFile mem = new RandomAccessFile("/proc/" + pid + "/mem", "r")) {
            mem.seek(start);
            byte[] b = new byte[4];
            return mem.read(b) > 0 ? "mem=OK" : "mem=EOF";
        } catch (Throwable t) {
            return "mem=" + errnoOf(t);
        }
    }

    /** The errno token from an IOException message ("... open failed: EACCES (...)"). */
    private static String errnoOf(Throwable t) {
        String m = String.valueOf(t.getMessage());
        for (String e : new String[]{"EACCES", "EPERM", "ENOENT", "ELOOP", "EIO", "ESRCH"}) {
            if (m.contains(e)) return e;
        }
        return "ERR";
    }

    /** The game process's OS name exactly as the kernel reports it to an
     * outside process, or null. The in-process /proc/self/cmdline read can be
     * virtualized by the container; this read (from the loader, by PID) sees
     * the same name the daemon's own pidof//proc scan sees. */
    private static String kernelNameOf(String report) {
        if (report == null) return null;
        String pid = fieldOf(report, "pid=");
        if (pid == null || !pid.matches("[0-9]{1,7}")) return null;
        byte[] raw = readProcBytes(new File("/proc/" + pid + "/cmdline"), 128);
        if (raw == null) return null;
        int nul = 0;
        while (nul < raw.length && raw[nul] != 0) nul++;
        String name = new String(raw, 0, nul, StandardCharsets.US_ASCII).trim();
        return name.isEmpty() ? null : name;
    }

    /** Poll for the game's PID report until it appears or {@code timeoutMs}
     * passes; returns the latest report (possibly null on timeout). */
    private static String awaitProcReport(Context app, long timeoutMs) {
        long deadline = System.currentTimeMillis() + timeoutMs;
        String report = null;
        while (active) {
            report = readProcReport(app);
            if (report != null && reportPid(report) > 0) return report;
            if (System.currentTimeMillis() >= deadline) return report;
            if (!sleepQuietly(400)) return report;
        }
        return report;
    }

    /** The virtual game process's latest report, or null when none is fresh. */
    private static String readProcReport(Context app) {
        try {
            File file = new File(app.getFilesDir(), PROC_STATUS_FILE);
            if (!file.isFile() || file.length() <= 0 || file.length() > 512) return null;
            byte[] data = readBytes(file);
            if (data == null) return null;
            String body = new String(data, StandardCharsets.US_ASCII).trim();
            String[] head = body.split(" ", 3);
            if (head.length < 3 || !"v1".equals(head[0])) return null;
            long at = Long.parseLong(head[1]);
            if (Math.abs(System.currentTimeMillis() - at) > PROC_STATUS_MAX_AGE_MS) return null;
            return head[2];
        } catch (Throwable t) {
            return null;
        }
    }

    /** "com.xlox:stub3 FAIL" from "cb=.. os=com.xlox:stub3->com.xlox:stub3 rn=FAIL". */
    private static String shortReport(String report) {
        String os = fieldOf(report, "os=");
        String rn = fieldOf(report, "rn=");
        if (os == null) return report.length() <= 28 ? report : report.substring(0, 28);
        int arrow = os.indexOf("->");
        String current = (arrow >= 0 ? os.substring(arrow + 2) : os);
        return current + (rn == null ? "" : " " + rn);
    }

    private static String fieldOf(String report, String key) {
        for (String part : report.split(" ")) {
            if (part.startsWith(key)) return part.substring(key.length());
        }
        return null;
    }

    /**
     * Patch a COPY of sock64 so the daemon cannot miss the game.
     *
     * Strategy A (sure, preferred) - PID force: when the game reported its
     * PID, rewrite the getPid("com.pubg.imobile") call site (0x8c98:
     * bl getPid ; mov w8,#3 ; str w0,[x24,#0x10]) into
     * "movz w0,#lo(pid) ; movk w0,#hi(pid),lsl#16 ; mov w8,#3". The str
     * still lands on x24+0x10 and game-type stays 3 (BGMI), but discovery
     * no longer depends on any /proc name the container may virtualize.
     *
     * Strategy B (fallback) - name patch: overwrite the hardcoded
     * "com.pubg.imobile" string with the game's kernel-visible OS name,
     * NUL-padded to 16 bytes (only that slot is safe: it selects BGMI).
     *
     * The original sock64 stays untouched; the copy is rewritten only when
     * the bytes differ. Returns the original when no patch applies.
     */
    private static File patchDaemonForProcess(File sock, int gamePid, String kernelName) {
        // A: force the PID into the BGMI call site.
        if (gamePid > 0 && gamePid < 0x100000) {
            byte[] binary = readBytes(sock);
            if (binary != null && forcePid(binary, gamePid)) {
                return writePatch(sock, binary,
                        "sock64 patched: BGMI getPid -> PID " + gamePid);
            }
        }
        // B: patch the scanned name (only sane, <=16-byte names fit).
        if (kernelName != null && !kernelName.isEmpty()
                && !kernelName.equals(GameTarget.BGMI.packageName)
                && kernelName.matches("[A-Za-z0-9_.:]{1,16}")) {
            byte[] needle = GameTarget.BGMI.packageName.getBytes(StandardCharsets.US_ASCII);
            byte[] binary = readBytes(sock);
            if (binary != null) {
                byte[] replacement = new byte[needle.length]; // NUL-padded: C strings terminate
                System.arraycopy(kernelName.getBytes(StandardCharsets.US_ASCII), 0,
                        replacement, 0, kernelName.length());
                int sites = replaceAll(binary, needle, replacement);
                if (sites > 0) {
                    return writePatch(sock, binary,
                            "sock64 patched: " + GameTarget.BGMI.packageName
                                    + " -> " + kernelName + " (" + sites + " site(s))");
                }
            }
        }
        return sock;
    }

    /** Rewrite the BGMI getPid branch into mov w0,#pid, preserving mov w8,#3. */
    private static boolean forcePid(byte[] binary, int pid) {
        int at = (int) GETPID_IMOBILE_SITE;
        if (at < 0 || at + 12 > binary.length) return false;
        for (int i = 0; i < GETPID_IMOBILE_ORIG.length; i++) {
            if (binary[at + i] != GETPID_IMOBILE_ORIG[i]) {
                Log.w(TAG, "sock64 BGMI branch does not match - cannot force the PID");
                return false;
            }
        }
        // adrp->movz w0,#lo ; add->movk w0,#hi,lsl#16 ; bl->nop ; mov w8,#3 stays.
        putInsn(binary, at,     0x52800000 | ((pid & 0xFFFF) << 5));
        putInsn(binary, at + 4, 0x72A00000 | (((pid >> 16) & 0xFFFF) << 5));
        putInsn(binary, at + 8, NOP);
        return true;
    }

    private static void putInsn(byte[] binary, int at, int insn) {
        binary[at]     = (byte) insn;
        binary[at + 1] = (byte) (insn >> 8);
        binary[at + 2] = (byte) (insn >> 16);
        binary[at + 3] = (byte) (insn >> 24);
    }

    private static byte[] hex(String s) {
        byte[] out = new byte[s.length() / 2];
        for (int i = 0; i < out.length; i++) {
            out[i] = (byte) Integer.parseInt(s.substring(i * 2, i * 2 + 2), 16);
        }
        return out;
    }

    /** Write the patched copy, reusing an identical existing file. */
    private static File writePatch(File sock, byte[] binary, String what) {
        File patched = new File(sock.getParentFile(), PATCHED_NAME);
        byte[] existing = patched.isFile() && patched.length() == binary.length ? readBytes(patched) : null;
        if (existing != null && java.util.Arrays.equals(existing, binary)) return patched;
        if (!writeBytes(patched, binary)) {
            Log.w(TAG, "Could not write the patched sock64");
            return sock;
        }
        Log.i(TAG, what);
        return patched;
    }

    private static int replaceAll(byte[] haystack, byte[] needle, byte[] replacement) {
        int count = 0;
        for (int i = 0; i <= haystack.length - needle.length; i++) {
            boolean match = true;
            for (int j = 0; j < needle.length; j++) {
                if (haystack[i + j] != needle[j]) {
                    match = false;
                    break;
                }
            }
            if (match) {
                System.arraycopy(replacement, 0, haystack, i, needle.length);
                i += needle.length - 1;
                count++;
            }
        }
        return count;
    }

    private static byte[] readBytes(File file) {
        try {
            byte[] data = new byte[(int) file.length()];
            int offset = 0;
            try (FileInputStream in = new FileInputStream(file)) {
                while (offset < data.length) {
                    int read = in.read(data, offset, data.length - offset);
                    if (read <= 0) break;
                    offset += read;
                }
            }
            return offset == data.length ? data : null;
        } catch (Throwable t) {
            return null;
        }
    }

    /** /proc files report length 0: read up to max bytes regardless. */
    private static byte[] readProcBytes(File file, int max) {
        try (FileInputStream in = new FileInputStream(file)) {
            byte[] buf = new byte[max];
            int offset = 0;
            while (offset < max) {
                int read = in.read(buf, offset, max - offset);
                if (read <= 0) break;
                offset += read;
            }
            return offset == 0 ? null : java.util.Arrays.copyOf(buf, offset);
        } catch (Throwable t) {
            return null;
        }
    }

    private static boolean writeBytes(File file, byte[] data) {
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(data);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean sleepQuietly(long millis) {
        try {
            Thread.sleep(millis);
            return true;
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    private static synchronized void stopDaemon() {
        Thread thread = supervisor;
        supervisor = null;
        if (thread != null) thread.interrupt();
        Process process = daemon;
        daemon = null;
        if (process != null) {
            try {
                process.destroy();
            } catch (Throwable ignored) {
            }
        }
        daemonStatus = "";
        lastDaemonLine = "";
        liveDiag = "";
    }

    public static synchronized void stop(Context context) {
        if (!active && !menuShown && daemon == null && supervisor == null) return;
        active = false;
        menuShown = false;
        main.removeCallbacks(showMenu);
        AimTouchInjector.release();
        stopDaemon();
        Context app = context.getApplicationContext();
        try {
            FloatAim.AimbotFOV(false);
        } catch (Throwable ignored) {
            // Native lib may not be loaded in this process state; stopping wins.
        }
        try {
            app.stopService(new Intent(app, FloatAim.class));
        } catch (Throwable ignored) {
        }
        try {
            app.stopService(new Intent(app, FloatMenu.class));
        } catch (Throwable ignored) {
        }
        try {
            app.stopService(new Intent(app, Overlay.class));
        } catch (Throwable ignored) {
        }
        pendingApp = null;
        Log.i(TAG, "Java floating mode stopped");
    }
}
