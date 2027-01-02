package com.xlox.tests;

import com.xlox.utils.GameLoginRouter;
import com.xlox.utils.GameWebCallRouter;
import com.xlox.utils.GameWebNavigator;
import com.xlox.utils.GameWebPolicy;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

/** Provider-style web/redirect fixtures. No real provider, user account, game or SDK code is executed. */
public final class GameWebFlowTest {
    private static int passed;
    interface Test { void run() throws Exception; }
    private static void test(String name, Test body) throws Exception {
        body.run(); passed++; System.out.println("PASS " + name);
    }
    private static void require(boolean ok) { if (!ok) throw new AssertionError("Expectation failed"); }

    private static final class Page implements GameWebNavigator.Callbacks {
        boolean ownedByVirtualGame;
        String fallback;
        String received;
        int calls;
        public boolean forwardToGame(String url) { calls++; received = url; return ownedByVirtualGame; }
        public String httpsFallback(String url) { return fallback; }
        GameWebNavigator.Decision open(String url) { return GameWebNavigator.navigate(url, this); }
    }

    public static final class Platform {
        public Object startActivity(Object resultTo, Object intent, int requestCode, Object options) { return null; }
        public boolean ready() { return true; }
        public byte byteValue() { return 1; }
        public short shortValue() { return 1; }
        public int intValue() { return 1; }
        public long longValue() { return 1; }
        public float floatValue() { return 1; }
        public double doubleValue() { return 1; }
        public char charValue() { return 'x'; }
        public void finish() { }
    }
    private static final Method START;
    static {
        try { START = Platform.class.getMethod("startActivity", Object.class, Object.class, int.class, Object.class); }
        catch (Exception e) { throw new AssertionError(e); }
    }
    private static Object invoke(GameWebCallRouter router, Method method, Object[] args) throws Exception {
        try { return router.invoke(new Platform(), method, args); }
        catch (Exception e) { throw e; }
        catch (Throwable e) { throw new AssertionError(e); }
    }
    private static Object invoke(GameWebCallRouter router, Object[] args) throws Exception {
        return invoke(router, START, args);
    }

    public static void main(String[] args) throws Exception {
        test("a game HTTPS browser request is contained even with an explicit outside browser package", () -> {
            for (String target : new String[]{null, "com.android.chrome", "org.mozilla.firefox"}) {
                require(GameWebPolicy.contain(GameLoginRouter.VIEW,
                        "https://api.example.com/oauth/authenticate?oauth_token=fixture", target));
            }
        });
        test("facebook and generic OAuth entry pages are contained, ordinary provider pages are not", () -> {
            require(GameWebPolicy.contain(GameLoginRouter.VIEW,
                    "https://m.facebook.com/dialog/oauth/?client_id=fixture&redirect_uri=fbconnect%3A%2F%2Fsuccess", null));
            require(GameWebPolicy.contain(GameLoginRouter.VIEW,
                    "https://www.facebook.com/login.php?api_key=fixture&next=dialog%2Foauth", null));
            require(GameWebPolicy.contain(GameLoginRouter.VIEW,
                    "https://example.com/i/oauth2/authorize?client_id=fixture&redirect_uri=fixture%3A%2F%2Freturn&response_type=code&state=fixture", null));
            require(GameWebPolicy.contain(GameLoginRouter.VIEW,
                    "https://api.example.com/oauth/authenticate?oauth_token=fixture", null));
            require(GameWebPolicy.contain(GameLoginRouter.VIEW,
                    "https://m.facebook.com/v19.0/dialog/oauth?client_id=fixture", null));
            require(GameWebPolicy.contain(GameLoginRouter.VIEW,
                    "https://x.com/i/oauth2/authorize?client_id=fixture", null));
            require(GameWebPolicy.contain(GameLoginRouter.VIEW,
                    "https://api.twitter.com/oauth/authenticate", null));
            require(GameWebPolicy.contain(GameLoginRouter.VIEW,
                    "https://discord.com/oauth2/authorize?client_id=fixture", null));
            require(GameWebPolicy.contain(GameLoginRouter.VIEW,
                    "https://auth.intlgame.com/login/v2?game_id=1450&openid=fixture", null));
            require(GameWebPolicy.isBrowserPackage("com.android.chrome"));
            require(!GameWebPolicy.isBrowserPackage(GameLoginRouter.GAME));
            require(!GameWebPolicy.contain(GameLoginRouter.VIEW, "https://www.facebook.com/photo/?fbid=fixture", null));
            require(!GameWebPolicy.contain(GameLoginRouter.VIEW, "https://example.com/someuser/status/123", null));
        });
        test("existing game-owned embedded activities and unrelated actions are left alone", () -> {
            require(!GameWebPolicy.contain(GameLoginRouter.VIEW, "https://api.example.com/oauth/authenticate", GameLoginRouter.GAME));
            require(!GameWebPolicy.contain("android.intent.action.SEND", "https://example.com", null));
            require(!GameWebPolicy.contain(GameWebPolicy.ACTION, "https://example.com", null));
            require(!GameWebPolicy.contain(GameLoginRouter.VIEW, "https://www.pubgmobile.com/news", null));
            require(!GameWebPolicy.contain(GameLoginRouter.VIEW, "https://payments.example/checkout?order=fixture", null));
            require(GameWebPolicy.contain(GameLoginRouter.VIEW, "https://game.example/web_login?channel=fixture", null));
            require(GameWebPolicy.contain(GameLoginRouter.VIEW, "https://account.example/authorize?client_id=fixture&redirect_uri=fixture%3A%2F%2Freturn&response_type=code", null));
        });
        test("only well-formed HTTPS entry pages can reach the contained WebView", () -> {
            for (String url : new String[]{null, "", "http://example.com", "https://user:pass@example.com", "https:opaque",
                    "file:///data/private", "javascript:alert(1)", "intent://callback", "https://example.com/%zz"}) {
                require(!GameWebPolicy.contain(GameLoginRouter.VIEW, url, null));
            }
        });
        test("the visible origin never includes provider-token query, fragment, path or credentials", () -> {
            String display = GameWebPolicy.origin("https://api.example.com/oauth/authenticate?oauth_token=fixture#private");
            require(display.equals("https://api.example.com"));
            require(GameWebPolicy.origin("https://user:pass@example.com").isEmpty());
            require(GameWebPolicy.origin("https://login.example:8443/path?fixture=1").equals("https://login.example:8443"));
        });
        test("ordinary provider-page navigation stays within WebView", () -> {
            Page page = new Page();
            require(page.open("https://example.com/i/flow/login").action == GameWebNavigator.Action.LOAD_WEB);
            require(page.calls == 0);
        });
        test("the actual game callback scheme is resolved dynamically, not guessed from three scheme names", () -> {
            Page page = new Page(); page.ownedByVirtualGame = true;
            String original = "fixture-game-sdk://return?oauth_token=fixture&oauth_verifier=a%2Bb#payload";
            require(page.open(original).action == GameWebNavigator.Action.RETURNED_TO_GAME);
            require(original.equals(page.received) && page.calls == 1);
        });
        test("HTTPS navigation always loads in the WebView, even when a game handler exists", () -> {
            // Device evidence: broker-to-provider https redirects were
            // consumed as returns before sign-in could happen.
            Page page = new Page(); page.ownedByVirtualGame = true;
            require(page.open("https://game.example/return?state=fixture&code=fixture").action
                    == GameWebNavigator.Action.LOAD_WEB);
            require(page.calls == 0);
        });
        test("intent-style callbacks are consumed by virtual dispatch without an OS/outside-app fallback", () -> {
            Page page = new Page(); page.ownedByVirtualGame = true;
            String value = "intent://return#Intent;scheme=fixture-game-sdk;package=com.pubg.imobile;end";
            require(page.open(value).action == GameWebNavigator.Action.RETURNED_TO_GAME);
            require(page.received.equals(value) && page.calls == 1);
        });
        test("a browser fallback remains a WebView HTTPS load, never another Android activity", () -> {
            Page page = new Page(); page.fallback = "https://example.com/oauth/authorize?oauth_token=fixture";
            GameWebNavigator.Decision decision = page.open("intent://unavailable#Intent;end");
            require(decision.action == GameWebNavigator.Action.LOAD_FALLBACK && decision.fallback.equals(page.fallback));
            for (String unsafe : new String[]{"http://outside.example", "javascript:bad()", "https://u:p@outside.example", null}) {
                page.fallback = unsafe;
                require(page.open("intent://unavailable#Intent;end").action == GameWebNavigator.Action.BLOCK);
            }
        });
        test("an unmatched custom callback is blocked instead of opening real BGMI", () -> {
            Page page = new Page();
            require(page.open("fixture-game-sdk://return").action == GameWebNavigator.Action.BLOCK);
            require(page.calls == 1);
        });
        test("local-file/content/JavaScript top-level navigation never reaches the game dispatcher", () -> {
            for (String url : new String[]{"file:///data/private", "content://private", "javascript:bad()", "data:text/html,private", "invalid input", null}) {
                Page page = new Page();
                require(page.open(url).action == GameWebNavigator.Action.BLOCK && page.calls == 0);
            }
        });
        test("service chaining replaces only the Intent slot and preserves result binder/request code/options/return object", () -> {
            Object webIntent = new Object(), containedIntent = new Object(), binder = new Object(), options = new Object(), result = new Object();
            Object[] original = {binder, webIntent, 71, options};
            int[] calls = {0};
            GameWebCallRouter router = new GameWebCallRouter(value -> value == webIntent ? containedIntent : null);
            require(router.install(handler -> (base, method, forwarded) -> {
                calls[0]++;
                require(method == START && forwarded != original);
                require(forwarded[0] == binder && forwarded[1] == containedIntent);
                require(forwarded[2].equals(71) && forwarded[3] == options);
                return result;
            }));
            require(invoke(router, original) == result && calls[0] == 1);
            require(original[1] == webIntent);
        });
        test("unrelated service calls and null argument arrays delegate unchanged", () -> {
            Object[] original = {new Object(), new Object(), -1, null};
            GameWebCallRouter router = new GameWebCallRouter(value -> null);
            require(router.install(handler -> (base, method, forwarded) -> { require(forwarded == original); return 12; }));
            require(invoke(router, original).equals(12));
            GameWebCallRouter empty = new GameWebCallRouter(value -> null);
            require(empty.install(handler -> (base, method, forwarded) -> { require(forwarded == null); return null; }));
            require(invoke(empty, null) == null);
        });
        test("a redirector failure delegates the original arguments instead of breaking the game", () -> {
            Object[] original = {new Object(), new Object(), 71, null};
            Object result = new Object();
            GameWebCallRouter router = new GameWebCallRouter(value -> { throw new IllegalStateException("fixture"); });
            require(router.install(handler -> (base, method, forwarded) -> {
                require(forwarded == original);
                return result;
            }));
            require(invoke(router, original) == result);
        });
        test("an unchained hook returns reflection-safe defaults without throwing", () -> {
            GameWebCallRouter router = new GameWebCallRouter(value -> null);
            require(invoke(router, START, null) == null);
            require(Boolean.FALSE.equals(invoke(router, Platform.class.getMethod("ready"), null)));
            require(Byte.valueOf((byte) 0).equals(invoke(router, Platform.class.getMethod("byteValue"), null)));
            require(Short.valueOf((short) 0).equals(invoke(router, Platform.class.getMethod("shortValue"), null)));
            require(Integer.valueOf(0).equals(invoke(router, Platform.class.getMethod("intValue"), null)));
            require(Long.valueOf(0L).equals(invoke(router, Platform.class.getMethod("longValue"), null)));
            require(Float.valueOf(0F).equals(invoke(router, Platform.class.getMethod("floatValue"), null)));
            require(Double.valueOf(0D).equals(invoke(router, Platform.class.getMethod("doubleValue"), null)));
            require(Character.valueOf('\0').equals(invoke(router, Platform.class.getMethod("charValue"), null)));
            require(invoke(router, Platform.class.getMethod("finish"), null) == null);
        });
        test("the original SDK exception is preserved, not swallowed as a fake successful launch", () -> {
            IllegalArgumentException failure = new IllegalArgumentException("fixture");
            GameWebCallRouter router = new GameWebCallRouter(value -> null);
            require(router.install(handler -> (base, method, forwarded) -> { throw new InvocationTargetException(failure); }));
            try { invoke(router, new Object[0]); throw new AssertionError("Missing exception"); }
            catch (IllegalArgumentException e) { require(e == failure); }
        });
        test("a concurrent launch waits until the SDK's previous handler has been assigned", () -> {
            GameWebCallRouter router = new GameWebCallRouter(value -> null);
            @SuppressWarnings("unchecked") FutureTask<Object>[] pending = new FutureTask[1];
            require(router.install(handler -> {
                pending[0] = new FutureTask<>(() -> invoke(router, null));
                Thread thread = new Thread(pending[0], "hook-registration-fixture");
                thread.setDaemon(true); thread.start();
                return (base, method, forwarded) -> 99;
            }));
            require(pending[0].get(1, TimeUnit.SECONDS).equals(99));
            GameWebCallRouter absent = new GameWebCallRouter(value -> null);
            require(!absent.install(handler -> null));
        });
        test("verified BGMI HTTPS OAuth returns are detected by key name only and summaries hide secrets", () -> {
            require(GameWebPolicy.isGameHttpsCallback("https://h5.battlegroundsmobileindia.com/auth/cb?code=secret&state=xyz"));
            require(GameWebPolicy.isGameHttpsCallback("https://h5.battlegroundsmobileindia.com/fb#access_token=secret"));
            require(!GameWebPolicy.isGameHttpsCallback("https://h5.battlegroundsmobileindia.com/news/patch"));
            require(!GameWebPolicy.isGameHttpsCallback("https://example.com/auth/cb?code=secret&state=xyz"));
            require(GameWebPolicy.callbackSummary("fbconnect://cct.com.pubg.imobile?code=secret#frag").equals("fbconnect://cct.com.pubg.imobile"));
            require(GameWebPolicy.callbackSummary("itoptwitter1450://twitter-auth?oauth_token=secret").equals("itoptwitter1450://twitter-auth"));
            require(GameWebPolicy.callbackSummary("intent://return#Intent;scheme=itopfacebook1450;package=com.pubg.imobile;end").equals("itopfacebook1450://intent"));
            require(!GameWebPolicy.callbackSummary("https://h5.battlegroundsmobileindia.com/secret?code=HIDDEN").contains("HIDDEN"));
            require(GameWebPolicy.contain(GameLoginRouter.VIEW,
                    "https://in-comm1.globh.com/v2/auth/start?seq=fixture", "com.android.chrome"));
            require(GameWebPolicy.contain(GameLoginRouter.VIEW,
                    "https://login.igamecj.com/page?channelid=2", "com.android.chrome"));
            require(GameWebPolicy.hostOnly("https://IN-COMM1.globh.com/secret?token=HIDDEN").equals("in-comm1.globh.com"));
            require(GameWebPolicy.callbackKeyNames("fbconnect://cct.com.pubg.imobile#access_token=SECRET&state=XYZ&extra=NO").equals("access_token,state"));
            require(!GameWebPolicy.callbackKeyNames("fbconnect://cct.com.pubg.imobile#access_token=SECRET").contains("SECRET"));
            require(!GameWebPolicy.preferExternalBrowser("https://in-comm1.globh.com/v2/auth/start?seq=fixture"));
            require(!GameWebPolicy.preferExternalBrowser("https://api.twitter.com/oauth/authenticate"));
            require(!GameWebPolicy.preferExternalBrowser("https://x.com/i/oauth2/authorize"));
            require(!GameWebPolicy.preferExternalBrowser("https://accounts.google.com/o/oauth2/v2/auth"));
            require(!GameWebPolicy.preferExternalBrowser("https://m.facebook.com/dialog/oauth?client_id=fixture"));
            require(!GameWebPolicy.preferExternalBrowser("http://x.com/i/oauth2/authorize"));
            require(!GameWebPolicy.preferExternalBrowser("https://user:pass@x.com/i/oauth2/authorize"));
            require(GameWebPolicy.isExternalReturnScheme("itoptwitter1450"));
            require(GameWebPolicy.isExternalReturnScheme("twitterkit"));
            require(GameWebPolicy.isExternalReturnScheme("twittersdk"));
            require(GameWebPolicy.isExternalReturnScheme("itop1450"));
            require(GameWebPolicy.isExternalReturnScheme("com.pubg.imobile"));
            require(!GameWebPolicy.isExternalReturnScheme("fbconnect"));
            require(!GameWebPolicy.isExternalReturnScheme("imobile1450"));
            require(!GameWebPolicy.isExternalReturnScheme("https"));
            require(!GameWebPolicy.isExternalReturnScheme("javascript"));
        });
        System.out.println(passed + " contained-web-login regression groups passed");
    }
}
