// reverse by :- ZervexTeam Baap Of Featurestic xhut
package com.featurestic.mundo.auth;

import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.content.pm.SigningInfo;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.util.Base64;
import android.util.Log;
import com.featurestic.mundo.core.GamePackageResolver;
import com.featurestic.mundo.manifest.MundoGoogleAuthActivity;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONObject;

// reverse by :- ZervexTeam Baap Of Featurestic xhut
public abstract class GoogleAuthHelper {
    public static ArrayList a(MundoGoogleAuthActivity mundoGoogleAuthActivity) {
        ArrayList arrayList = new ArrayList();
        try {
            JSONArray jSONArray = new JSONArray(mundoGoogleAuthActivity.getSharedPreferences("featurestic_microg_accounts", 0).getString("accounts_v1", "[]"));
            for (int i = 0; i < jSONArray.length(); i++) {
                SavedGoogleAccount dVarA = SavedGoogleAccount.fromJson(jSONArray.optJSONObject(i));
                if (dVarA != null) {
                    arrayList.add(dVarA);
                }
            }
            return arrayList;
        } catch (Throwable th) {
            Log.w("FeaturesticMicroGAuth", "getSavedAccounts error: " + th.getMessage());
            return arrayList;
        }
    }

    public static void b(MundoGoogleAuthActivity mundoGoogleAuthActivity, String str) {
        if (str == null) {
            return;
        }
        try {
            ArrayList arrayListA = a(mundoGoogleAuthActivity);
            JSONArray jSONArray = new JSONArray();
            int size = arrayListA.size();
            int i = 0;
            String str2 = null;
            while (i < size) {
                Object obj = arrayListA.get(i);
                i++;
                SavedGoogleAccount dVar = (SavedGoogleAccount) obj;
                String str3 = dVar.email;
                if (str3 != null && !str3.equalsIgnoreCase(str)) {
                    jSONArray.put(dVar.toJson());
                    if (str2 == null) {
                        str2 = dVar.email;
                    }
                }
            }
            SharedPreferences sharedPreferences = mundoGoogleAuthActivity.getSharedPreferences("featurestic_microg_accounts", 0);
            String string = sharedPreferences.getString("active_email_v1", null);
            SharedPreferences.Editor editorPutString = sharedPreferences.edit().putString("accounts_v1", jSONArray.toString());
            if (string != null && string.equalsIgnoreCase(str)) {
                if (str2 != null) {
                    editorPutString.putString("active_email_v1", str2);
                } else {
                    editorPutString.remove("active_email_v1");
                }
            }
            editorPutString.apply();
        } catch (Throwable th) {
            Log.w("FeaturesticMicroGAuth", "removeAccount error: " + th.getMessage());
        }
    }

    public static void a(MundoGoogleAuthActivity mundoGoogleAuthActivity, SavedGoogleAccount dVar) {
        if (dVar == null || dVar.email == null || dVar.masterToken == null) {
            return;
        }
        try {
            ArrayList arrayListA = a(mundoGoogleAuthActivity);
            ArrayList arrayList = new ArrayList();
            arrayList.add(dVar);
            int size = arrayListA.size();
            int i = 0;
            while (i < size) {
                Object obj = arrayListA.get(i);
                i++;
                SavedGoogleAccount dVar2 = (SavedGoogleAccount) obj;
                String str = dVar2.email;
                if (str != null && !str.equalsIgnoreCase(dVar.email)) {
                    arrayList.add(dVar2);
                }
            }
            JSONArray jSONArray = new JSONArray();
            int size2 = arrayList.size();
            int i2 = 0;
            while (i2 < size2) {
                Object obj2 = arrayList.get(i2);
                i2++;
                jSONArray.put(((SavedGoogleAccount) obj2).toJson());
            }
            mundoGoogleAuthActivity.getSharedPreferences("featurestic_microg_accounts", 0).edit().putString("accounts_v1", jSONArray.toString()).putString("active_email_v1", dVar.email.trim()).apply();
        } catch (Throwable th) {
            Log.w("FeaturesticMicroGAuth", "saveAccount error: " + th.getMessage());
        }
    }

    
    public static String b(MundoGoogleAuthActivity mundoGoogleAuthActivity) {
        Cursor cursorQuery;
        String string;
        try {
            cursorQuery = mundoGoogleAuthActivity.getContentResolver().query(Uri.parse("content://com.google.android.gsf.gservices"), null, null, new String[]{"android_id"}, null);
            if (cursorQuery != null) {
                try {
                    if (cursorQuery.moveToFirst() && cursorQuery.getColumnCount() >= 2 && (string = cursorQuery.getString(1)) != null && !string.trim().isEmpty()) {
                        long j = Long.parseLong(string.trim());
                        if (j != 0) {
                            String hexString = Long.toHexString(j);
                            try {
                                cursorQuery.close();
                            } catch (Throwable unused) {
                            }
                            return hexString;
                        }
                    }
                } catch (Throwable unused2) {
                    if (cursorQuery != null) {
                        try {
                            cursorQuery.close();
                        } catch (Throwable unused3) {
                        }
                    }
                }
            }
            if (cursorQuery != null) {
                cursorQuery.close();
            }
        } catch (Throwable unused4) {
            cursorQuery = null;
        }
        try {
            String string2 = Settings.Secure.getString(mundoGoogleAuthActivity.getContentResolver(), "android_id");
            if (string2 != null && !string2.trim().isEmpty()) {
                return string2.trim();
            }
        } catch (Throwable unused5) {
        }
        return null;
    }

    public static SavedGoogleAccount a(MundoGoogleAuthActivity mundoGoogleAuthActivity, String str) throws Throwable {
        if (str != null && !str.trim().isEmpty()) {
            String strB = b(mundoGoogleAuthActivity);
            Locale locale = Locale.getDefault();
            String lowerCase = (locale == null || locale.getCountry() == null || locale.getCountry().isEmpty()) ? "in" : locale.getCountry().toLowerCase(Locale.US);
            String string = (locale == null || locale.toString().isEmpty()) ? "en_IN" : locale.toString();
            LinkedHashMap linkedHashMap = new LinkedHashMap();
            linkedHashMap.put("app", "com.google.android.gms");
            linkedHashMap.put("client_sig", "38918a453d07199354f8b19af05ec6562ced5788");
            linkedHashMap.put("callerPkg", "com.google.android.gms");
            linkedHashMap.put("callerSig", "38918a453d07199354f8b19af05ec6562ced5788");
            if (strB != null) {
                linkedHashMap.put("androidId", strB);
            }
            linkedHashMap.put("sdk_version", String.valueOf(Build.VERSION.SDK_INT));
            linkedHashMap.put("device_country", lowerCase);
            linkedHashMap.put("operatorCountry", lowerCase);
            linkedHashMap.put("lang", string);
            linkedHashMap.put("google_play_services_version", String.valueOf(240913000));
            linkedHashMap.put("service", "ac2dm");
            linkedHashMap.put("Token", str.trim());
            linkedHashMap.put("ACCESS_TOKEN", "1");
            linkedHashMap.put("add_account", "1");
            linkedHashMap.put("get_accountid", "1");
            linkedHashMap.put("droidguard_results", "null");
            HashMap mapA = a(linkedHashMap, a("com.google.android.gms", strB));
            String str2 = (String) mapA.get("Token");
            String str3 = (String) mapA.get("Email");
            if (str2 != null && !str2.isEmpty() && str3 != null && !str3.isEmpty()) {
                SavedGoogleAccount dVar = new SavedGoogleAccount();
                dVar.email = str3.trim();
                dVar.masterToken = str2.trim();
                dVar.googleUserId = a((String) mapA.get("accountId"));
                dVar.givenName = a((String) mapA.get("firstName"));
                String strA = a((String) mapA.get("lastName"));
                dVar.familyName = strA;
                String str4 = dVar.givenName;
                if (str4 != null && strA != null) {
                    dVar.displayName = dVar.givenName + " " + dVar.familyName;
                } else if (str4 != null) {
                    dVar.displayName = str4;
                } else {
                    dVar.displayName = dVar.email.contains("@") ? dVar.email.split("@")[0] : "Player";
                }
                a(mundoGoogleAuthActivity, dVar);
                Log.i("FeaturesticMicroGAuth", "Successfully exchanged oauth_token for permanent Master Token for " + dVar.email);
                return dVar;
            }
            String string2 = (String) mapA.get("Error");
            StringBuilder sb = new StringBuilder("Master token exchange failed: ");
            if (string2 == null) {
                string2 = mapA.toString();
            }
            throw new IOException(sb.append(string2).toString());
        }
        throw new IOException("Empty oauth_token cookie");
    }

    public static boolean b(String str) {
        if (str == null) {
            return false;
        }
        String lowerCase = str.toLowerCase(Locale.US);
        return lowerCase.contains("badauthentication") || lowerCase.contains("needsbrowser") || lowerCase.contains("invalid_grant") || lowerCase.contains("accountdeleted") || lowerCase.contains("accountdisabled") || lowerCase.contains("device_management");
    }

    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    public static GoogleAuthTokenBundle a(MundoGoogleAuthActivity mundoGoogleAuthActivity, SavedGoogleAccount dVar, String str, String str2, String str3) {
        GoogleAuthTokenBundle out = new GoogleAuthTokenBundle();
        if (dVar == null || dVar.email == null || dVar.masterToken == null) {
            out.error = "Missing Google account";
            return out;
        }
        out.email = dVar.email;
        out.accountId = dVar.googleUserId;
        out.displayName = dVar.displayName;
        out.givenName = dVar.givenName;
        out.familyName = dVar.familyName;
        out.photoUrl = dVar.photoUrl;
        String pkg = (str == null || str.trim().isEmpty())
                ? GamePackageResolver.DEFAULT_GAME : str.trim();
        if (mundoGoogleAuthActivity == null) {
            out.error = "Could not read signing certificate for " + pkg;
            return out;
        }
        String sig = null;
        try {
            PackageManager pm = mundoGoogleAuthActivity.getPackageManager();
            Signature[] certs = null;
            if (Build.VERSION.SDK_INT >= 28) {
                try {
                    PackageInfo pi = pm.getPackageInfo(pkg, 134217728);
                    if (pi != null && pi.signingInfo != null) {
                        SigningInfo si = pi.signingInfo;
                        certs = si.hasMultipleSigners()
                                ? si.getApkContentsSigners() : si.getSigningCertificateHistory();
                    }
                } catch (Throwable ignored) {
                }
            }
            if (certs == null || certs.length == 0) {
                try {
                    PackageInfo pi = pm.getPackageInfo(pkg, 64);
                    if (pi != null) certs = pi.signatures;
                } catch (Throwable ignored) {
                }
            }
            if (certs != null && certs.length > 0 && certs[0] != null) {
                byte[] digest = MessageDigest.getInstance("SHA-1").digest(certs[0].toByteArray());
                StringBuilder sb = new StringBuilder(digest.length * 2);
                for (byte b : digest) {
                    sb.append(String.format(Locale.US, "%02x", Byte.valueOf(b)));
                }
                sig = sb.toString();
            }
        } catch (Throwable th) {
            Log.w("FeaturesticMicroGAuth", "getPackageSignatureSha1 failed for " + pkg + ": " + th.getMessage());
        }
        if (sig == null || sig.isEmpty()) {
            out.error = "Could not read signing certificate for " + pkg;
            return out;
        }
        String clientId = ((str2 == null || str2.trim().isEmpty())
                && GamePackageResolver.DEFAULT_GAME.equals(pkg))
                ? "646362697320-ng2m2uj8a53arsiqgk7btc3bq9ia3rep.apps.googleusercontent.com"
                : str2;
        Log.i("FeaturesticMicroGAuth", "MicroG performAppSignIn: pkg=" + pkg + ", sig=" + sig
                + ", clientId=" + clientId + ", email=" + dVar.email);
        String androidId = b(mundoGoogleAuthActivity);
        LinkedHashSet<String> scopes = new LinkedHashSet<>();
        scopes.add("email");
        scopes.add("openid");
        scopes.add("profile");
        if (str3 != null && !str3.trim().isEmpty()) {
            for (String token : str3.trim().split("\\s+")) {
                if (token != null && !token.isEmpty()) {
                    scopes.add(token.trim());
                }
            }
        }
        ArrayList<String> sorted = new ArrayList<>(scopes);
        Collections.sort(sorted);
        StringBuilder scopeBuilder = new StringBuilder();
        for (int i = 0; i < sorted.size(); i++) {
            if (i > 0) {
                scopeBuilder.append(' ');
            }
            scopeBuilder.append(sorted.get(i));
        }
        HashMap map = null;
        try {
            map = a(pkg, sig, dVar.email, dVar.masterToken, "oauth2:" + scopeBuilder, androidId, "1", null, null, null);
        } catch (AuthHttpException ex) {
            Log.w("FeaturesticMicroGAuth", "OAuth2 full scopes request failed (" + ex.code + "): " + ex.getMessage());
            if (b(ex.code)) {
                out.error = ex.code;
                return out;
            }
        } catch (Throwable th) {
            Log.w("FeaturesticMicroGAuth", "OAuth2 full scopes error: " + th.getMessage());
        }
        if (map == null || a((String) map.get("Auth")) == null) {
            try {
                HashMap basic = a(pkg, sig, dVar.email, dVar.masterToken, "oauth2:email openid profile",
                        androidId, "1", null, null, null);
                if (basic != null) {
                    map = basic;
                }
            } catch (AuthHttpException ex) {
                Log.w("FeaturesticMicroGAuth", "OAuth2 basic scopes failed (" + ex.code + "): " + ex.getMessage());
                if (b(ex.code)) {
                    out.error = ex.code;
                    return out;
                }
            } catch (Throwable th) {
                Log.w("FeaturesticMicroGAuth", "OAuth2 basic scopes error: " + th.getMessage());
            }
        }
        if (map != null) {
            String auth = a((String) map.get("Auth"));
            if (auth != null) {
                out.accessToken = auth;
            }
            a((String) map.get("grantedScopes"));
            if (out.accountId == null) {
                out.accountId = a((String) map.get("accountId"));
            }
            String expiry = (String) map.get("Expiry");
            if (expiry != null) {
                try {
                    out.expiry = Long.parseLong(expiry);
                } catch (Throwable ignored) {
                }
            }
        }
        if (clientId != null && !clientId.trim().isEmpty()) {
            try {
                HashMap idMap = a(pkg, sig, dVar.email, dVar.masterToken,
                        "audience:server:client_id:" + clientId.trim(),
                        androidId, "0", "1", "1", null);
                String idToken = a((String) idMap.get("Auth"));
                if (idToken != null && idToken.contains(".")) {
                    out.idToken = idToken;
                    a(out, idToken);
                    String expiry = (String) idMap.get("Expiry");
                    if (expiry != null) {
                        try {
                            long j = Long.parseLong(expiry);
                            if (out.expiry <= 0 || j < out.expiry) {
                                out.expiry = j;
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                    Log.i("FeaturesticMicroGAuth", "SUCCESS! Acquired REAL Google-signed ID token (len="
                            + idToken.length() + ") for " + pkg + " / " + dVar.email);
                } else {
                    Log.w("FeaturesticMicroGAuth", "ID token response had no Auth JWT: " + idMap);
                }
            } catch (AuthHttpException ex) {
                Log.w("FeaturesticMicroGAuth", "ID token request failed (" + ex.code + "): " + ex.getMessage());
                if (b(ex.code)) {
                    out.error = ex.code;
                    return out;
                }
                out.error = ex.code;
            } catch (Throwable th) {
                Log.w("FeaturesticMicroGAuth", "ID token request exception: " + th.getMessage());
                out.error = th.getMessage();
            }
            try {
                HashMap codeMap = a(pkg, sig, dVar.email, dVar.masterToken,
                        "oauth2:server:client_id:" + clientId.trim() + ":api_scope:email openid profile",
                        androidId, "1", "1", "1", "auto");
                String code = a((String) codeMap.get("Auth"));
                if (code != null && !code.isEmpty()) {
                    out.authCode = code;
                    Log.i("FeaturesticMicroGAuth", "SUCCESS! Acquired REAL Google serverAuthCode (len="
                            + code.length() + ")");
                }
            } catch (Throwable th) {
                Log.w("FeaturesticMicroGAuth", "ServerAuthCode fetch optional warning: " + th.getMessage());
            }
        }
        String accountId = out.accountId;
        if (accountId != null && !accountId.equals(dVar.googleUserId)) {
            dVar.googleUserId = out.accountId;
            if (out.displayName != null) dVar.displayName = out.displayName;
            if (out.givenName != null) dVar.givenName = out.givenName;
            if (out.familyName != null) dVar.familyName = out.familyName;
            if (out.photoUrl != null) dVar.photoUrl = out.photoUrl;
            a(mundoGoogleAuthActivity, dVar);
        }
        if (out.idToken == null && out.accessToken == null && out.error == null) {
            out.error = "Google auth returned no token";
        }
        return out;
    }

    public static HashMap a(String str, String str2, String str3, String str4, String str5, String str6, String str7, String str8, String str9, String str10) throws Throwable {
        Locale locale = Locale.getDefault();
        String lowerCase = (locale == null || locale.getCountry() == null || locale.getCountry().isEmpty()) ? "in" : locale.getCountry().toLowerCase(Locale.US);
        String string = (locale == null || locale.toString().isEmpty()) ? "en_IN" : locale.toString();
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        linkedHashMap.put("source", "android");
        linkedHashMap.put("app", str);
        linkedHashMap.put("client_sig", str2);
        linkedHashMap.put("callerPkg", "com.google.android.gms");
        linkedHashMap.put("callerSig", "38918a453d07199354f8b19af05ec6562ced5788");
        if (str6 != null) {
            linkedHashMap.put("androidId", str6);
        }
        linkedHashMap.put("sdk_version", String.valueOf(Build.VERSION.SDK_INT));
        linkedHashMap.put("device_country", lowerCase);
        linkedHashMap.put("operatorCountry", lowerCase);
        linkedHashMap.put("lang", string);
        linkedHashMap.put("google_play_services_version", String.valueOf(240913000));
        linkedHashMap.put("Email", str3);
        linkedHashMap.put("Token", str4);
        linkedHashMap.put("service", str5);
        linkedHashMap.put("has_permission", "1");
        linkedHashMap.put("is_called_from_account_manager", "1");
        linkedHashMap.put("_opt_is_called_from_account_manager", "1");
        linkedHashMap.put("include_granted_scopes", str7);
        if (str8 != null) {
            linkedHashMap.put("oauth2_include_email", str8);
        }
        if (str9 != null) {
            linkedHashMap.put("oauth2_include_profile", str9);
        }
        if (str10 != null) {
            linkedHashMap.put("oauth2_prompt", str10);
            linkedHashMap.put("it_caveat_types", "2");
        }
        return a(linkedHashMap, a(str, str6));
    }

    public static LinkedHashMap a(String str, String str2) {
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        String str3 = Build.DEVICE;
        if (str3 == null) {
            str3 = "generic";
        }
        String str4 = Build.ID;
        if (str4 == null) {
            str4 = "REL";
        }
        Locale locale = Locale.US;
        linkedHashMap.put("User-Agent", "GoogleAuth/1.4 (" + str3 + " " + str4 + "); gzip");
        linkedHashMap.put("Content-Type", "application/x-www-form-urlencoded");
        linkedHashMap.put("app", str);
        if (str2 != null) {
            linkedHashMap.put("device", str2);
        }
        return linkedHashMap;
    }

    public static HashMap a(LinkedHashMap linkedHashMap, LinkedHashMap linkedHashMap2) throws Throwable {
        HttpURLConnection httpURLConnection = null;
        try {
            httpURLConnection = (HttpURLConnection) new URL("https://android.googleapis.com/auth").openConnection();
            httpURLConnection.setRequestMethod("POST");
            httpURLConnection.setConnectTimeout(15000);
            httpURLConnection.setReadTimeout(15000);
            httpURLConnection.setDoInput(true);
            httpURLConnection.setDoOutput(true);
            for (Object o : linkedHashMap2.entrySet()) {
                Map.Entry entry = (Map.Entry) o;
                httpURLConnection.setRequestProperty((String) entry.getKey(), (String) entry.getValue());
            }
            StringBuilder sb = new StringBuilder();
            for (Object o : linkedHashMap.entrySet()) {
                Map.Entry entry = (Map.Entry) o;
                if (entry.getValue() != null) {
                    if (sb.length() > 0) {
                        sb.append('&');
                    }
                    sb.append(Uri.encode((String) entry.getKey())).append('=')
                            .append(Uri.encode((String) entry.getValue()));
                }
            }
            byte[] bytes = sb.toString().getBytes(StandardCharsets.UTF_8);
            OutputStream outputStream = httpURLConnection.getOutputStream();
            outputStream.write(bytes);
            outputStream.flush();
            outputStream.close();
            int responseCode = httpURLConnection.getResponseCode();
            InputStream inputStream = (responseCode < 200 || responseCode >= 300)
                    ? httpURLConnection.getErrorStream() : httpURLConnection.getInputStream();
            String response;
            if (inputStream == null) {
                response = "";
            } else {
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                byte[] buffer = new byte[4096];
                int read;
                while ((read = inputStream.read(buffer)) != -1) {
                    byteArrayOutputStream.write(buffer, 0, read);
                }
                inputStream.close();
                response = new String(byteArrayOutputStream.toByteArray(), StandardCharsets.UTF_8);
            }
            HashMap map = new HashMap();
            for (String line : response.split("\n")) {
                if (line != null) {
                    int index = line.indexOf(61);
                    if (index > 0) {
                        map.put(line.substring(0, index).trim(), line.substring(index + 1).trim());
                    }
                }
            }
            if (responseCode != 200) {
                String error = (String) map.get("Error");
                if (error == null) {
                    error = "HTTP_" + responseCode;
                }
                throw new AuthHttpException(error, response);
            }
            return map;
        } finally {
            if (httpURLConnection != null) {
                try {
                    httpURLConnection.disconnect();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    public static void a(GoogleAuthTokenBundle fVar, String str) {
        try {
            String[] strArrSplit = str.split("\\.");
            if (strArrSplit.length < 2) {
                return;
            }
            byte[] bArrDecode = Base64.decode(strArrSplit[1], 10);
            Charset charset = StandardCharsets.UTF_8;
            JSONObject jSONObject = new JSONObject(new String(bArrDecode, charset));
            String strA = a(jSONObject.optString("sub", ""));
            String strA2 = a(jSONObject.optString("email", ""));
            String strA3 = a(jSONObject.optString("name", ""));
            String strA4 = a(jSONObject.optString("given_name", ""));
            String strA5 = a(jSONObject.optString("family_name", ""));
            String strA6 = a(jSONObject.optString("picture", ""));
            long jOptLong = jSONObject.optLong("exp", 0L);
            if (strA != null) {
                fVar.accountId = strA;
            }
            if (strA2 != null) {
                fVar.email = strA2;
            }
            if (strA3 != null) {
                fVar.displayName = strA3;
            }
            if (strA4 != null) {
                fVar.givenName = strA4;
            }
            if (strA5 != null) {
                fVar.familyName = strA5;
            }
            if (strA6 != null) {
                fVar.photoUrl = strA6;
            }
            if (jOptLong > 0) {
                fVar.expiry = jOptLong;
            }
            JSONObject jSONObject2 = new JSONObject(new String(Base64.decode(strArrSplit[0], 10), charset));
            Log.i("FeaturesticMicroGAuth", "JWT verified structure: alg=" + jSONObject2.optString("alg") + ", kid=" + jSONObject2.optString("kid") + ", aud=" + jSONObject.optString("aud") + ", sub=" + strA);
        } catch (Throwable unused) {
        }
    }

    public static String a(String str) {
        if (str == null) {
            return null;
        }
        String strTrim = str.trim();
        if (strTrim.isEmpty()) {
            return null;
        }
        return strTrim;
    }
}
// reverse by :- ZervexTeam Baap Of Featurestic xhut
