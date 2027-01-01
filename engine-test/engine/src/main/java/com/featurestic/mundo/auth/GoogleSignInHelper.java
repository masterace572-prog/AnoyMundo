// reverse by :- ZervexTeam Baap Of Featurestic xhut
package com.featurestic.mundo.auth;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Parcel;
import android.os.Parcelable;
import android.util.Base64;
import android.util.Log;
import com.featurestic.mundo.core.GamePackageResolver;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import org.json.JSONObject;

// reverse by :- ZervexTeam Baap Of Featurestic xhut
public abstract class GoogleSignInHelper {
    public static volatile String a;
    public static volatile String b;
    public static final ArrayList c = new ArrayList();
    public static volatile String d;
    public static volatile String e;
    public static volatile String f;
    public static volatile String g;
    public static volatile String h;
    public static volatile String i;
    public static volatile String j;
    public static volatile String k;
    public static volatile long l;

    public static boolean a(Intent intent, boolean z) throws IllegalAccessException {
        String stringExtra;
        Object obj;
        Object objNewInstance;
        try {
            ClassLoader classLoader = (GuestRuntimeState.guestApplication == null || GuestRuntimeState.guestApplication.getClassLoader() == null) ? null : GuestRuntimeState.guestApplication.getClassLoader();
            if (classLoader == null) {
                if (intent.getExtras() != null && intent.getExtras().getClassLoader() != null) {
                    classLoader = intent.getExtras().getClassLoader();
                } else if (GuestRuntimeState.guestContext != null) {
                    classLoader = GuestRuntimeState.guestContext.getClassLoader();
                }
            }
            if (classLoader != null) {
                intent.setExtrasClassLoader(classLoader);
            }
            if (intent.hasExtra("com.featurestic.box.google_web_email")) {
                d = intent.getStringExtra("com.featurestic.box.google_web_email");
                e = intent.getStringExtra("com.featurestic.box.google_web_name");
                f = intent.getStringExtra("com.featurestic.box.google_web_sub");
                g = intent.getStringExtra("com.featurestic.box.google_web_id_token");
                h = intent.getStringExtra("com.featurestic.box.google_web_auth_code");
                i = intent.getStringExtra("com.featurestic.box.google_web_given_name");
                j = intent.getStringExtra("com.featurestic.box.google_web_family_name");
                k = intent.getStringExtra("com.featurestic.box.google_web_photo_url");
                if (g != null && !g.isEmpty()) {
                    l = System.currentTimeMillis();
                }
            }
            if (intent.hasExtra("authAccount")) {
                String stringExtra2 = intent.getStringExtra("authAccount");
                if (stringExtra2 != null && !stringExtra2.isEmpty()) {
                    d = stringExtra2;
                }
            } else if (intent.hasExtra("accountName")) {
                String stringExtra3 = intent.getStringExtra("accountName");
                if (stringExtra3 != null && !stringExtra3.isEmpty()) {
                    d = stringExtra3;
                }
            } else if (intent.hasExtra("authAccount") && (stringExtra = intent.getStringExtra("authAccount")) != null && !stringExtra.isEmpty()) {
                d = stringExtra;
            }
            if (!intent.hasExtra("signInAccount") && !intent.hasExtra("googleSignInAccount") && !intent.hasExtra("com.featurestic.box.google_web_email") && !intent.hasExtra("errorCode") && !intent.hasExtra("googleSignInStatus") && !z) {
                return false;
            }
            Object parcelableExtra = intent.getParcelableExtra("signInAccount");
            Object parcelableExtra2 = intent.getParcelableExtra("googleSignInAccount");
            boolean z2 = true;
            if (parcelableExtra != null && parcelableExtra2 == null) {
                Class<?> superclass = parcelableExtra.getClass();
                loop0: while (true) {
                    if (superclass == null || superclass == Object.class) {
                        parcelableExtra2 = null;
                        break;
                    }
                    Field[] declaredFields = superclass.getDeclaredFields();
                    int length = declaredFields.length;
                    int i2 = 0;
                    while (i2 < length) {
                        Field field = declaredFields[i2];
                        if (!Modifier.isStatic(field.getModifiers())) {
                            try {
                                field.setAccessible(z2);
                                Object obj2 = field.get(parcelableExtra);
                                if (obj2 != null && obj2.getClass().getName().endsWith("GoogleSignInAccount")) {
                                    parcelableExtra2 = obj2;
                                    break loop0;
                                }
                            } catch (Throwable unused) {
                                continue;
                            }
                        }
                        i2++;
                        z2 = true;
                    }
                    superclass = superclass.getSuperclass();
                    z2 = true;
                }
            }
            if (parcelableExtra2 == null && classLoader != null && ((intent.hasExtra("com.featurestic.box.google_web_email") || intent.hasExtra("errorCode") || intent.hasExtra("googleSignInStatus") || z) && (parcelableExtra2 = a(classLoader)) != null && parcelableExtra == null)) {
                parcelableExtra = a(classLoader, parcelableExtra2);
            }
            if (parcelableExtra2 != null) {
                c(parcelableExtra2);
                if (parcelableExtra == null && classLoader != null) {
                    parcelableExtra = a(classLoader, parcelableExtra2);
                }
                if (parcelableExtra instanceof Parcelable) {
                    intent.putExtra("signInAccount", (Parcelable) parcelableExtra);
                }
                if (parcelableExtra2 instanceof Parcelable) {
                    intent.putExtra("googleSignInAccount", (Parcelable) parcelableExtra2);
                }
                intent.removeExtra("errorCode");
                intent.removeExtra("googleSignInStatus");
                if (classLoader == null) {
                    return true;
                }
                try {
                    Class<?> cls = Class.forName("com.google.android.gms.common.api.Status", false, classLoader);
                    try {
                        obj = cls.getField("RESULT_SUCCESS").get(null);
                    } catch (Throwable unused2) {
                        obj = null;
                    }
                    if (obj == null) {
                        try {
                            Constructor<?> constructor = cls.getConstructor(Integer.TYPE);
                            constructor.setAccessible(true);
                            objNewInstance = constructor.newInstance(0);
                        } catch (Throwable unused3) {
                            Constructor<?> constructor2 = cls.getConstructor(Integer.TYPE, String.class);
                            constructor2.setAccessible(true);
                            objNewInstance = constructor2.newInstance(0, null);
                        }
                        obj = objNewInstance;
                    }
                    if (!(obj instanceof Parcelable)) {
                        return true;
                    }
                    intent.putExtra("googleSignInStatus", (Parcelable) obj);
                    return true;
                } catch (Throwable unused4) {
                    return true;
                }
            }
        } catch (Throwable th) {
            Log.w("FeaturesticGoogleAuth", "enrichSignInResultIntent error: ".concat(th.getClass().getSimpleName()));
        }
        return false;
    }

    
    
    
    public static void b(Object obj) {
        final String prefix = "Enriched Google Sign-In result to RESULT_OK for req=";
        try {
            if (obj == null) {
                return;
            }
            Class<?> cls = obj.getClass();
            Field dataField = cls.getDeclaredField("mData");
            dataField.setAccessible(true);
            Intent data = (Intent) dataField.get(obj);
            int requestCode = -1;
            try {
                Field f = cls.getDeclaredField("mRequestCode");
                f.setAccessible(true);
                requestCode = f.getInt(obj);
            } catch (Throwable ignored) {
            }
            Field resultCodeField = null;
            int resultCode = 0;
            try {
                resultCodeField = cls.getDeclaredField("mResultCode");
                resultCodeField.setAccessible(true);
                resultCode = resultCodeField.getInt(obj);
            } catch (Throwable ignored) {
            }
            boolean recent = false;
            if (g != null && !g.isEmpty()) {
                recent = (System.currentTimeMillis() - l) < 30000L;
            }
            if (resultCode == 0) {
                int errorCode = 0;
                if (data != null) {
                    try {
                        errorCode = data.getIntExtra("errorCode", 0);
                    } catch (Throwable ignored) {
                    }
                }
                if (errorCode == 16 || errorCode == 12501) {
                    Log.d("FeaturesticGoogleAuth", "User explicitly cancelled Google sign in");
                    return;
                }
                if ((data == null || (!data.hasExtra("com.featurestic.box.google_web_email")
                        && !data.hasExtra("signInAccount"))) && !recent) {
                    Log.d("FeaturesticGoogleAuth", "User explicitly cancelled Google sign in");
                    return;
                }
            }
            final int googleSignInRequestCode = 0xa002;
            if (data == null && (requestCode == googleSignInRequestCode || recent)) {
                data = new Intent();
                dataField.set(obj, data);
            }
            if (data == null) {
                return;
            }
            boolean enrichRich = (requestCode == googleSignInRequestCode) || recent;
            boolean enriched = a(data, enrichRich);
            if (enriched && resultCodeField != null) {
                resultCodeField.setInt(obj, -1);
                Log.d("FeaturesticGoogleAuth", prefix + requestCode);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void c(Object obj) {
        Uri uri = null;
        try {
            ArrayList arrayList = c;
            synchronized (arrayList) {
                if (!arrayList.isEmpty()) {
                    for (Class<?> superclass = obj.getClass(); superclass != null && superclass != Object.class; superclass = superclass.getSuperclass()) {
                        for (Field field : superclass.getDeclaredFields()) {
                            if (!Modifier.isStatic(field.getModifiers())) {
                                try {
                                    field.setAccessible(true);
                                    Object obj2 = field.get(obj);
                                    if (obj2 instanceof Collection) {
                                        Collection collection = (Collection) obj2;
                                        ArrayList arrayList2 = c;
                                        int size = arrayList2.size();
                                        int i2 = 0;
                                        while (i2 < size) {
                                            Object obj3 = arrayList2.get(i2);
                                            i2++;
                                            if (obj3 != null && !collection.contains(obj3)) {
                                                collection.add(obj3);
                                            }
                                        }
                                    }
                                } catch (Throwable unused) {
                                }
                            }
                        }
                    }
                }
            }
            String strB = b(obj, "getIdToken");
            String strB2 = b(obj, "getServerAuthCode");
            boolean z = strB != null && (strB.contains("fbox1") || strB.contains("ImZib3gx") || !strB.contains("."));
            Log.d("FeaturesticGoogleAuth", new StringBuilder().append("Account tokens: idToken=").append(strB != null ? z ? "FAKE(fbox1)" : "YES(len=" + strB.length() + ")" : "null").append(", serverAuthCode=").append(strB2 != null ? "YES(len=" + strB2.length() + ")" : "null").toString());
            if (strB != null && !strB.isEmpty() && !z) {
                if (!(strB2 == null || strB2.isEmpty()) || h == null || h.isEmpty()) {
                    Log.d("FeaturesticGoogleAuth", "Authentic Google ID token already present, preserving directly!");
                    return;
                } else {
                    a(obj, h);
                    Log.d("FeaturesticGoogleAuth", "Injected real MicroG serverAuthCode (len=" + h.length() + ") alongside authentic ID token!");
                    return;
                }
            }
            String strB3 = b(obj, "getId");
            String strB4 = b(obj, "getEmail");
            String strB5 = b(obj, "getDisplayName");
            String strB6 = b(obj, "getGivenName");
            String strB7 = b(obj, "getFamilyName");
            try {
                Object objInvoke = obj.getClass().getMethod("getPhotoUrl", null).invoke(obj, null);
                uri = objInvoke instanceof Uri ? (Uri) objInvoke : null;
            } catch (Throwable unused2) {
            }
            if (z || strB == null || strB.isEmpty()) {
                strB = null;
            }
            if ((strB == null || strB.isEmpty()) && ((strB = d(strB4)) == null || !strB.contains("."))) {
                strB = a(strB3, strB4, strB5, strB6, strB7, uri != null ? uri.toString() : null, a);
            }
            if (strB2 == null || strB2.isEmpty()) {
                strB2 = c(strB4);
            }
            for (Class<?> superclass2 = obj.getClass(); superclass2 != null && superclass2 != Object.class; superclass2 = superclass2.getSuperclass()) {
                for (Field field2 : superclass2.getDeclaredFields()) {
                    if (!Modifier.isStatic(field2.getModifiers()) && field2.getType() == String.class) {
                        try {
                            field2.setAccessible(true);
                            Object obj4 = field2.get(obj);
                            if (obj4 == null || ((obj4 instanceof String) && ((String) obj4).contains("fbox1"))) {
                                field2.set(obj, "__fbox_probe__");
                                if ("__fbox_probe__".equals(b(obj, "getIdToken"))) {
                                    field2.set(obj, strB);
                                } else if (!"__fbox_probe__".equals(b(obj, "getServerAuthCode"))) {
                                    field2.set(obj, obj4);
                                } else if (strB2 == null || strB2.isEmpty()) {
                                    field2.set(obj, obj4);
                                } else {
                                    field2.set(obj, strB2);
                                }
                            }
                        } catch (Throwable unused3) {
                        }
                    }
                }
            }
        } catch (Throwable unused4) {
        }
    }

    public static String d(final String str) {
        if (str != null && !str.trim().isEmpty()) {
            try {
                FutureTask futureTask = new FutureTask(new Callable() {
                    @Override // java.util.concurrent.Callable
                    public final Object call() {
                        return GoogleSignInHelper.b(str);
                    }
                });
                new Thread(futureTask, "Featurestic-GoogleTokenFetcher").start();
                return (String) futureTask.get(1200L, TimeUnit.MILLISECONDS);
            } catch (Throwable th) {
                Log.w("FeaturesticGoogleAuth", "tryFetchRealGoogleToken error: " + th.getMessage());
            }
        }
        return null;
    }

    public static String b() {
        Object objInvoke;
        String str;
        Account[] accountsByType;
        String str2;
        if (d != null && !d.trim().isEmpty()) {
            return d.trim();
        }
        try {
            Context context = GuestRuntimeState.guestApplication;
            if (context == null) {
                context = GuestRuntimeState.guestContext;
            }
            if (context != null && (accountsByType = AccountManager.get(context).getAccountsByType("com.google")) != null && accountsByType.length > 0 && (str2 = accountsByType[0].name) != null) {
                return str2;
            }
        } catch (Throwable unused) {
        }
        try {
            IBinder iBinder = (IBinder) Class.forName("android.os.ServiceManager").getMethod("getService", String.class).invoke(null, "account");
            if (iBinder != null && (objInvoke = Class.forName("android.accounts.IAccountManager$Stub").getMethod("asInterface", IBinder.class).invoke(null, iBinder)) != null) {
                for (Method method : objInvoke.getClass().getMethods()) {
                    if ("getAccountsAsUser".equals(method.getName())) {
                        Class<?>[] parameterTypes = method.getParameterTypes();
                        if (parameterTypes.length == 3 && parameterTypes[0] == String.class && parameterTypes[1] == Integer.TYPE && parameterTypes[2] == String.class) {
                            Object objInvoke2 = method.invoke(objInvoke, "com.google", 0, (GuestRuntimeState.guestContext != null ? GuestRuntimeState.guestContext.getPackageName() : ""));
                            if (objInvoke2 instanceof Account[]) {
                                Account[] accountArr = (Account[]) objInvoke2;
                                if (accountArr.length > 0 && (str = accountArr[0].name) != null) {
                                    return str;
                                }
                            } else {
                                continue;
                            }
                        }
                    }
                }
                return "featurestic.player@gmail.com";
            }
            return "featurestic.player@gmail.com";
        } catch (Throwable unused2) {
            return "featurestic.player@gmail.com";
        }
    }

    
    public static String b(String str) {
        Context context = GuestRuntimeState.guestApplication != null ? GuestRuntimeState.guestApplication : GuestRuntimeState.guestContext;
        if (context == null) {
            return null;
        }
        ClassLoader classLoader = (GuestRuntimeState.guestApplication != null && GuestRuntimeState.guestApplication.getClassLoader() != null)
                ? GuestRuntimeState.guestApplication.getClassLoader() : context.getClassLoader();
        Account account = new Account(str, "com.google");
        String defaultOauth2Scope = "oauth2:email profile openid";
        try {
            Method getToken = Class.forName("com.google.android.gms.auth.GoogleAuthUtil", false, classLoader)
                    .getMethod("getToken", Context.class, Account.class, String.class);
            if (a != null && !a.isEmpty()) {
                try {
                    Object token = getToken.invoke(null, context, account, "audience:server:client_id:" + a);
                    if ((token instanceof String) && !((String) token).isEmpty() && ((String) token).contains(".")) {
                        Log.d("FeaturesticGoogleAuth", "Successfully acquired authentic Google ID token via GoogleAuthUtil for " + str);
                        return (String) token;
                    }
                } catch (Throwable t) {
                    Log.w("FeaturesticGoogleAuth", "getToken audience:server:client_id: " + t.getMessage());
                }
                try {
                    Object token = getToken.invoke(null, context, account,
                            "oauth2:server:client_id:" + a + ":api_scope:email profile openid");
                    if ((token instanceof String) && !((String) token).isEmpty() && ((String) token).contains(".")) {
                        Log.d("FeaturesticGoogleAuth", "Successfully acquired authentic Google ID token via GoogleAuthUtil codeScope for " + str);
                        return (String) token;
                    }
                } catch (Throwable t) {
                    Log.w("FeaturesticGoogleAuth", "getToken codeScope: " + t.getMessage());
                }
            }
            try {
                Object token = getToken.invoke(null, context, account, defaultOauth2Scope);
                if ((token instanceof String) && !((String) token).isEmpty()) {
                    Log.d("FeaturesticGoogleAuth", "Acquired oauth2 fallback token for " + str);
                    return (String) token;
                }
            } catch (Throwable t) {
                Log.w("FeaturesticGoogleAuth", "getToken oauth2: " + t.getMessage());
            }
        } catch (Throwable t) {
            Log.w("FeaturesticGoogleAuth", "GoogleAuthUtil reflection failed: " + t.getMessage());
        }
        try {
            AccountManager accountManager = AccountManager.get(context);
            if (a != null && !a.isEmpty()) {
                String[] scopes = new String[]{
                        "audience:server:client_id:" + a,
                        "oauth2:server:client_id:" + a + ":api_scope:email profile openid",
                        "oauth2:server:client_id:" + a
                };
                for (String scope : scopes) {
                    try {
                        String token = accountManager.blockingGetAuthToken(account, scope, true);
                        if (token != null && !token.isEmpty() && token.contains(".")) {
                            Log.d("FeaturesticGoogleAuth", "Successfully acquired authentic Google ID token via AccountManager for " + str);
                            return token;
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
            try {
                String token = accountManager.blockingGetAuthToken(account, defaultOauth2Scope, true);
                if (token != null && !token.isEmpty()) {
                    Log.d("FeaturesticGoogleAuth", "Acquired oauth2 fallback token for " + str);
                    return token;
                }
            } catch (Throwable ignored) {
            }
        } catch (Throwable t) {
            Log.w("FeaturesticGoogleAuth", "AccountManager token fetch failed: " + t.getMessage());
        }
        return null;
    }

    public static String c(final String str) {
        if (str != null && !str.trim().isEmpty() && a != null && !a.isEmpty()) {
            try {
                FutureTask futureTask = new FutureTask(new Callable() {
                    @Override // java.util.concurrent.Callable
                    public final Object call() {
                        return GoogleSignInHelper.a(str);
                    }
                });
                new Thread(futureTask, "Featurestic-GoogleAuthCodeFetcher").start();
                return (String) futureTask.get(1200L, TimeUnit.MILLISECONDS);
            } catch (Throwable th) {
                Log.w("FeaturesticGoogleAuth", "tryFetchRealGoogleAuthCode error: " + th.getMessage());
            }
        }
        return null;
    }

    public static String a() {
        StringBuilder sb = new StringBuilder();
        ArrayList arrayList = c;
        synchronized (arrayList) {
            int size = arrayList.size();
            int i2 = 0;
            while (i2 < size) {
                Object obj = arrayList.get(i2);
                i2++;
                if (obj != null) {
                    String strB = b(obj, "getScopeUri");
                    if (strB == null || strB.trim().isEmpty()) {
                        strB = obj.toString();
                    }
                    if (strB != null && !strB.trim().isEmpty()) {
                        if (sb.length() > 0) {
                            sb.append(' ');
                        }
                        sb.append(strB.trim());
                    }
                }
            }
        }
        return sb.toString();
    }

    public static void captureClientIdFromIntent(Intent intent) {
        if (intent == null || (a != null && !a.isEmpty())) {
            return;
        }
        try {
            scanForClientId(intent.getExtras(), 0);
        } catch (Throwable ignored) {
        }
    }

    private static void scanForClientId(Object value, int depth) {
        if (value == null || depth > 4 || (a != null && !a.isEmpty())) {
            return;
        }
        if (value instanceof String) {
            String str = (String) value;
            if (str.contains(".apps.googleusercontent.com")) {
                a = str.trim();
                Log.d("FeaturesticGoogleAuth", "Captured serverClientId from intent extras");
            }
            return;
        }
        if (value instanceof Bundle) {
            Bundle bundle = (Bundle) value;
            try {
                for (String key : bundle.keySet()) {
                    try {
                        scanForClientId(bundle.get(key), depth + 1);
                    } catch (Throwable ignored) {
                    }
                }
            } catch (Throwable ignored) {
            }
            return;
        }
        if (value instanceof Object[]) {
            for (Object item : (Object[]) value) {
                scanForClientId(item, depth + 1);
            }
            return;
        }
        if (value instanceof List) {
            for (Object item : (List) value) {
                scanForClientId(item, depth + 1);
            }
        }
    }

    public static void a(Intent intent, String str, String str2) {
        Parcelable parcelable;
        Bundle bundle;
        b = str;
        try {
            Parcelable parcelable2 = null;
            ClassLoader classLoader = (GuestRuntimeState.guestApplication == null || GuestRuntimeState.guestApplication.getClassLoader() == null) ? null : GuestRuntimeState.guestApplication.getClassLoader();
            if (classLoader == null && intent.getComponent() != null) {
                try {
                    classLoader = intent.getClass().getClassLoader();
                } catch (Throwable unused) {
                }
            }
            if (classLoader != null) {
                intent.setExtrasClassLoader(classLoader);
                Bundle extras = intent.getExtras();
                if (extras != null) {
                    extras.setClassLoader(classLoader);
                }
            }
            if (intent.hasExtra("config")) {
                try {
                    parcelable = intent.getParcelableExtra("config");
                } catch (Throwable unused2) {
                    parcelable = null;
                }
                if (parcelable instanceof Bundle) {
                    Bundle bundle2 = (Bundle) parcelable;
                    if (classLoader != null) {
                        bundle2.setClassLoader(classLoader);
                    }
                    try {
                        bundle = bundle2;
                        parcelable = bundle2.getParcelable("config");
                    } catch (Throwable unused3) {
                        bundle = bundle2;
                        parcelable = null;
                    }
                } else if (parcelable != null) {
                    bundle = null;
                } else {
                    parcelable = null;
                    bundle = null;
                }
                if (parcelable == null) {
                    if (bundle == null || classLoader == null) {
                        return;
                    }
                    bundle.setClassLoader(classLoader);
                    intent.putExtra("config", bundle);
                    return;
                }
                Parcel parcelObtain = Parcel.obtain();
                try {
                    Parcelable.Creator creator = (Parcelable.Creator) parcelable.getClass().getField("CREATOR").get(null);
                    if (creator != null) {
                        parcelable.writeToParcel(parcelObtain, 0);
                        parcelObtain.setDataPosition(0);
                        Parcelable parcelable3 = (Parcelable) creator.createFromParcel(parcelObtain);
                        parcelObtain.recycle();
                        parcelable2 = parcelable3;
                    } else {
                        parcelObtain.recycle();
                    }
                } catch (Throwable unused4) {
                }
                if (parcelable2 != null) {
                    parcelable = parcelable2;
                }
                for (Class<?> superclass = parcelable.getClass(); superclass != null && superclass != Object.class; superclass = superclass.getSuperclass()) {
                    for (Field field : superclass.getDeclaredFields()) {
                        if (!Modifier.isStatic(field.getModifiers())) {
                            field.setAccessible(true);
                            Object obj = field.get(parcelable);
                            if ((obj instanceof String) && str != null && str.equals(obj)) {
                                field.set(parcelable, str2);
                            } else if ((obj instanceof Parcelable) && obj.getClass().getName().contains("GoogleSignInOptions")) {
                                a((Parcelable) obj);
                            }
                        }
                    }
                }
                if (bundle != null) {
                    bundle.putParcelable("config", parcelable);
                    if (classLoader != null) {
                        bundle.setClassLoader(classLoader);
                    }
                    intent.putExtra("config", bundle);
                } else {
                    intent.putExtra("config", parcelable);
                }
                if (classLoader != null) {
                    intent.setExtrasClassLoader(classLoader);
                }
            }
        } catch (Throwable th) {
            Log.w("FeaturesticGoogleAuth", "prepareOutboundSignInIntent failed: ".concat(th.getClass().getSimpleName()));
        }
    }

    public static String b(Object obj, String str) {
        try {
            Object objInvoke = obj.getClass().getMethod(str, null).invoke(obj, null);
            if (objInvoke instanceof String) {
                return (String) objInvoke;
            }
        } catch (Throwable unused) {
        }
        return null;
    }

    public static void a(Parcelable parcelable) {
        Object obj;
        if (parcelable == null) {
            return;
        }
        for (Class<?> superclass = parcelable.getClass(); superclass != null && superclass != Object.class; superclass = superclass.getSuperclass()) {
            for (Field field : superclass.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers())) {
                    try {
                        field.setAccessible(true);
                        Class<?> type = field.getType();
                        if (type == Account.class) {
                            field.set(parcelable, null);
                        } else if (type == String.class) {
                            String str = (String) field.get(parcelable);
                            if (str != null && (str.endsWith(".googleusercontent.com") || str.contains(".apps."))) {
                                a = str;
                                field.set(parcelable, null);
                                Log.d("FeaturesticGoogleAuth", "Captured serverClientId for MicroG backend and stripped for GMS picker: " + str);
                            }
                        } else if (type != Boolean.TYPE && type != Boolean.class) {
                            if (List.class.isAssignableFrom(type) || ArrayList.class.isAssignableFrom(type)) {
                                Object obj2 = field.get(parcelable);
                                if (obj2 instanceof List) {
                                    List list = (List) obj2;
                                    if (!list.isEmpty() && (obj = list.get(0)) != null && obj.getClass().getName().endsWith(".Scope")) {
                                        ArrayList arrayList = c;
                                        synchronized (arrayList) {
                                            try {
                                                arrayList.clear();
                                                arrayList.addAll(list);
                                            } catch (Throwable th) {
                                                throw th;
                                            }
                                        }
                                        Constructor<?> constructor = obj.getClass().getConstructor(String.class);
                                        constructor.setAccessible(true);
                                        ArrayList arrayList2 = new ArrayList();
                                        arrayList2.add(constructor.newInstance("email"));
                                        arrayList2.add(constructor.newInstance("profile"));
                                        arrayList2.add(constructor.newInstance("openid"));
                                        field.set(parcelable, arrayList2);
                                        Log.d("FeaturesticGoogleAuth", "Replaced games scopes with safe email/profile/openid scopes on outbound options");
                                    }
                                } else {
                                    continue;
                                }
                            }
                        } else {
                            field.set(parcelable, Boolean.FALSE);
                        }
                    } catch (Throwable unused) {
                    }
                }
            }
        }
    }

    public static List a(Object obj) {
        try {
            Object objInvoke = obj.getClass().getMethod("getTransactionItems", null).invoke(obj, null);
            if ((objInvoke instanceof List) && !((List) objInvoke).isEmpty()) {
                return (List) objInvoke;
            }
        } catch (Throwable unused) {
        }
        try {
            Field declaredField = obj.getClass().getDeclaredField("mTransactionItems");
            declaredField.setAccessible(true);
            Object obj2 = declaredField.get(obj);
            if ((obj2 instanceof List) && !((List) obj2).isEmpty()) {
                return (List) obj2;
            }
        } catch (Throwable unused2) {
        }
        try {
            Object objInvoke2 = obj.getClass().getMethod("getCallbacks", null).invoke(obj, null);
            if (objInvoke2 instanceof List) {
                return (List) objInvoke2;
            }
        } catch (Throwable unused3) {
        }
        return null;
    }

    public static Object a(ClassLoader classLoader) {
        String strTrim;
        Uri uri;
        String strValueOf;
        String str;
        try {
            String strB = (d == null || d.trim().isEmpty()) ? b() : d.trim();
            int i3 = 0;
            if (e == null || e.trim().isEmpty()) {
                strTrim = strB.contains("@") ? strB.split("@")[0] : "Player";
            } else {
                strTrim = e.trim();
            }
            String str2 = strTrim;
            String strTrim2 = (i == null || i.trim().isEmpty()) ? str2 : i.trim();
            String strTrim3 = (j == null || j.trim().isEmpty()) ? "" : j.trim();
            if (k == null || k.trim().isEmpty()) {
                uri = null;
            } else {
                try {
                    uri = Uri.parse(k.trim());
                } catch (Throwable unused) {
                    uri = null;
                }
            }
            if (f != null && !f.trim().isEmpty()) {
                strValueOf = f.trim();
            } else {
                strValueOf = String.valueOf(Math.abs(strB.hashCode()) + 100000000000000000L);
            }
            String strA = a(strValueOf, b);
            Class<?> cls = Class.forName("com.google.android.gms.auth.api.signin.GoogleSignInAccount", false, classLoader);
            HashSet hashSet = new HashSet();
            ArrayList arrayList = c;
            synchronized (arrayList) {
                hashSet.addAll(arrayList);
            }
            boolean z = true;
            if (hashSet.isEmpty()) {
                try {
                    Constructor<?> constructor = Class.forName("com.google.android.gms.common.api.Scope", false, classLoader).getConstructor(String.class);
                    hashSet.add(constructor.newInstance("email"));
                    hashSet.add(constructor.newInstance("profile"));
                    hashSet.add(constructor.newInstance("openid"));
                } catch (Throwable unused2) {
                }
            }
            String strD = (g == null || !g.contains(".")) ? d(strB) : g;
            if (strD == null || !strD.contains(".")) {
                strD = a(strValueOf, strB, str2, strTrim2, strTrim3, uri != null ? uri.toString() : null, a);
            }
            Method[] declaredMethods = cls.getDeclaredMethods();
            int length = declaredMethods.length;
            int i4 = 0;
            while (true) {
                int i5 = i3;
                int i6 = 2;
                if (i4 < length) {
                    Method method = declaredMethods[i4];
                    if (Modifier.isStatic(method.getModifiers())) {
                        boolean z2 = z;
                        if (method.getReturnType() != cls) {
                            str = strD;
                        } else {
                            Class<?>[] parameterTypes = method.getParameterTypes();
                            str = strD;
                            if (parameterTypes.length >= 6 && parameterTypes[i5] == String.class && parameterTypes[z2 ? 1 : 0] == String.class && parameterTypes[2] == String.class) {
                                method.setAccessible(z2);
                                Object[] objArr = new Object[parameterTypes.length];
                                objArr[i5] = strValueOf;
                                objArr[z2 ? 1 : 0] = str;
                                objArr[2] = strB;
                                if (parameterTypes.length > 3 && parameterTypes[3] == String.class) {
                                    objArr[3] = str2;
                                }
                                int i7 = i5;
                                for (int i8 = 4; i8 < parameterTypes.length; i8++) {
                                    Class<?> cls2 = parameterTypes[i8];
                                    if (cls2 != Long.class && cls2 != Long.TYPE) {
                                        if (cls2 == Uri.class) {
                                            objArr[i8] = uri;
                                        } else if (cls2 == String.class) {
                                            boolean hasLong = false;
                                            for (int j = 4; j < i8; j++) {
                                                Class<?> cls3 = parameterTypes[j];
                                                if (cls3 == Long.class || cls3 == Long.TYPE) {
                                                    hasLong = true;
                                                    break;
                                                }
                                            }
                                            if (hasLong) {
                                                objArr[i8] = strA;
                                            } else {
                                                objArr[i8] = i7 == 0 ? strTrim2 : strTrim3;
                                                i7++;
                                            }
                                        } else if (Set.class.isAssignableFrom(cls2)) {
                                            objArr[i8] = hashSet;
                                        } else {
                                            objArr[i8] = null;
                                        }
                                    } else {
                                        objArr[i8] = Long.valueOf((System.currentTimeMillis() / 1000) + 3600);
                                    }
                                }
                                return method.invoke(null, objArr);
                            }
                        }
                    } else {
                        str = strD;
                    }
                    i4++;
                    i3 = i5;
                    strD = str;
                    z = true;
                } else {
                    String str3 = strD;
                    Constructor<?>[] declaredConstructors = cls.getDeclaredConstructors();
                    int length2 = declaredConstructors.length;
                    int i9 = i5;
                    while (true) {
                        if (i9 >= length2) {
                            return null;
                        }
                        Constructor<?> constructor2 = declaredConstructors[i9];
                        constructor2.setAccessible(true);
                        Class<?>[] parameterTypes2 = constructor2.getParameterTypes();
                        if (parameterTypes2.length >= 8) {
                            Object[] objArr2 = new Object[parameterTypes2.length];
                            int i10 = i5;
                            while (i10 < parameterTypes2.length) {
                                Class<?> cls4 = parameterTypes2[i10];
                                if (cls4 != Integer.TYPE && cls4 != Integer.class) {
                                    if (cls4 != Long.TYPE && cls4 != Long.class) {
                                        if (cls4 == Uri.class) {
                                            objArr2[i10] = uri;
                                        } else if (List.class.isAssignableFrom(cls4)) {
                                            objArr2[i10] = new ArrayList(hashSet);
                                        } else if (Set.class.isAssignableFrom(parameterTypes2[i10])) {
                                            objArr2[i10] = hashSet;
                                        } else if (parameterTypes2[i10] != String.class) {
                                            objArr2[i10] = null;
                                        } else if (i10 == 1) {
                                            objArr2[i10] = strValueOf;
                                        } else if (i10 == i6) {
                                            objArr2[i10] = str3;
                                        } else if (i10 == 3) {
                                            objArr2[i10] = strB;
                                        } else if (i10 == 4) {
                                            objArr2[i10] = str2;
                                        } else if (i10 == 6) {
                                            objArr2[i10] = h;
                                        } else if (i10 == 8) {
                                            objArr2[i10] = strA;
                                        } else if (i10 == 10) {
                                            objArr2[i10] = strTrim2;
                                        } else if (i10 == 11) {
                                            objArr2[i10] = strTrim3;
                                        } else {
                                            objArr2[i10] = strB;
                                        }
                                    } else {
                                        objArr2[i10] = Long.valueOf((System.currentTimeMillis() / 1000) + 3600);
                                    }
                                } else {
                                    objArr2[i10] = 3;
                                }
                                i10++;
                                i6 = 2;
                            }
                            return constructor2.newInstance(objArr2);
                        }
                        i9++;
                    }
                }
            }
        } catch (Throwable unused3) {
            return null;
        }
    }

    public static String a(String str, String str2) {
        try {
            StringBuilder sbAppend = new StringBuilder().append(str != null ? str : "0").append(":");
            if (str2 == null) {
                str2 = GamePackageResolver.DEFAULT_GAME;
            }
            byte[] bArrDigest = MessageDigest.getInstance("MD5").digest(sbAppend.append(str2).toString().getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(bArrDigest.length * 2);
            for (byte b2 : bArrDigest) {
                sb.append(String.format(Locale.US, "%02X", Byte.valueOf(b2)));
            }
            return sb.toString();
        } catch (Throwable unused) {
            return str != null ? str : "100000000000000000";
        }
    }

    public static Object a(ClassLoader classLoader, Object obj) {
        try {
            Class<?> cls = Class.forName("com.google.android.gms.auth.api.signin.internal.SignInAccount", false, classLoader);
            String strB = b(obj, "getEmail");
            if (strB == null || strB.isEmpty()) {
                strB = "player@gmail.com";
            }
            String strB2 = b(obj, "getId");
            if (strB2 == null || strB2.isEmpty()) {
                strB2 = "100000000000000000000";
            }
            for (Constructor<?> constructor : cls.getDeclaredConstructors()) {
                constructor.setAccessible(true);
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                if (parameterTypes.length == 3 && parameterTypes[0] == String.class && parameterTypes[2] == String.class) {
                    return constructor.newInstance(strB, obj, strB2);
                }
            }
            return null;
        } catch (Throwable unused) {
            return null;
        }
    }

    public static void a(Object obj, String str) {
        if (str == null) {
            return;
        }
        for (Class<?> superclass = obj.getClass(); superclass != null && superclass != Object.class; superclass = superclass.getSuperclass()) {
            for (Field field : superclass.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers()) && field.getType() == String.class) {
                    try {
                        field.setAccessible(true);
                        Object obj2 = field.get(obj);
                        field.set(obj, "__fbox_probe__");
                        if ("__fbox_probe__".equals(b(obj, "getServerAuthCode"))) {
                            field.set(obj, str);
                            return;
                        }
                        field.set(obj, obj2);
                    } catch (Throwable unused) {
                        continue;
                    }
                }
            }
        }
    }

    public static String a(String str) {
        ClassLoader classLoader;
        Context context = GuestRuntimeState.guestApplication;
        if (context == null) {
            context = GuestRuntimeState.guestContext;
        }
        if (context == null) {
            return null;
        }
        if (GuestRuntimeState.guestApplication != null && GuestRuntimeState.guestApplication.getClassLoader() != null) {
            classLoader = GuestRuntimeState.guestApplication.getClassLoader();
        } else {
            classLoader = context.getClassLoader();
        }
        Account account = new Account(str, "com.google");
        String str2 = "oauth2:server:client_id:" + a + ":api_scope:email profile openid";
        try {
            Object objInvoke = Class.forName("com.google.android.gms.auth.GoogleAuthUtil", false, classLoader).getMethod("getToken", Context.class, Account.class, String.class).invoke(null, context, account, str2);
            if ((objInvoke instanceof String) && !((String) objInvoke).isEmpty()) {
                Log.d("FeaturesticGoogleAuth", "Successfully acquired authentic Google serverAuthCode for " + str);
                return (String) objInvoke;
            }
        } catch (Throwable th) {
            Log.w("FeaturesticGoogleAuth", "GoogleAuthUtil getToken serverAuthCode: " + th.getMessage());
        }
        try {
            String strBlockingGetAuthToken = AccountManager.get(context).blockingGetAuthToken(account, str2, true);
            if (strBlockingGetAuthToken != null && !strBlockingGetAuthToken.isEmpty()) {
                Log.d("FeaturesticGoogleAuth", "Successfully acquired authentic Google serverAuthCode via AccountManager for " + str);
                return strBlockingGetAuthToken;
            }
        } catch (Throwable th2) {
            Log.w("FeaturesticGoogleAuth", "AccountManager blockingGetAuthToken serverAuthCode: " + th2.getMessage());
        }
        return null;
    }

    public static String a(String str, String str2, String str3, String str4, String str5, String str6, String str7) {
        long jCurrentTimeMillis = System.currentTimeMillis() / 1000;
        long j2 = 3600 + jCurrentTimeMillis;
        if (str7 == null || str7.isEmpty()) {
            str7 = "google-signin-client.apps.googleusercontent.com";
        }
        if (str == null || str.isEmpty()) {
            str = "100000000000000000000";
        }
        if (str2 == null || str2.isEmpty()) {
            str2 = "user@gmail.com";
        }
        if (str3 == null || str3.isEmpty()) {
            str3 = str2.split("@")[0];
        }
        JSONObject jSONObject = new JSONObject();
        JSONObject jSONObject2 = new JSONObject();
        try {
            jSONObject.put("alg", "RS256");
            jSONObject.put("kid", "fbox1");
            jSONObject.put("typ", "JWT");
            jSONObject2.put("iss", "https://accounts.google.com");
            jSONObject2.put("azp", str7);
            jSONObject2.put("aud", str7);
            jSONObject2.put("sub", str);
            jSONObject2.put("email", str2);
            jSONObject2.put("email_verified", true);
            jSONObject2.put("name", str3);
            if (str4 != null) {
                jSONObject2.put("given_name", str4);
            }
            if (str5 != null) {
                jSONObject2.put("family_name", str5);
            }
            if (str6 != null) {
                jSONObject2.put("picture", str6);
            }
            jSONObject2.put("iat", jCurrentTimeMillis);
            jSONObject2.put("exp", j2);
            jSONObject2.put("fbox_local", true);
        } catch (Throwable unused) {
        }
        Log.w("FeaturesticGoogleAuth", "Generated compatibility ID token with UNSIGNED signature - backend must verify via Google JWKS or reject fbox_local claim");
        String string = jSONObject.toString();
        Charset charset = StandardCharsets.UTF_8;
        String strEncodeToString = Base64.encodeToString(string.getBytes(charset), 11);
        String strEncodeToString2 = Base64.encodeToString(jSONObject2.toString().getBytes(charset), 11);
        return strEncodeToString + "." + strEncodeToString2 + "." + Base64.encodeToString((strEncodeToString + "." + strEncodeToString2).getBytes(charset), 11);
    }
}
// reverse by :- ZervexTeam Baap Of Featurestic xhut
