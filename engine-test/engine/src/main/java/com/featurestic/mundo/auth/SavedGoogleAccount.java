// reverse by :- ZervexTeam Baap Of Featurestic xhut
package com.featurestic.mundo.auth;

import org.json.JSONObject;

// reverse by :- ZervexTeam Baap Of Featurestic xhut
public final class SavedGoogleAccount {
    public String email;
    public String masterToken;
    public String googleUserId;
    public String displayName;
    public String givenName;
    public String familyName;
    public String photoUrl;

    public final JSONObject toJson() {
        JSONObject jSONObject = new JSONObject();
        try {
            String str = this.email;
            if (str == null) {
                str = "";
            }
            jSONObject.put("email", str);
            String str2 = this.masterToken;
            if (str2 == null) {
                str2 = "";
            }
            jSONObject.put("masterToken", str2);
            String str3 = this.googleUserId;
            if (str3 == null) {
                str3 = "";
            }
            jSONObject.put("googleUserId", str3);
            String str4 = this.displayName;
            if (str4 == null) {
                str4 = "";
            }
            jSONObject.put("displayName", str4);
            String str5 = this.givenName;
            if (str5 == null) {
                str5 = "";
            }
            jSONObject.put("givenName", str5);
            String str6 = this.familyName;
            if (str6 == null) {
                str6 = "";
            }
            jSONObject.put("familyName", str6);
            String str7 = this.photoUrl;
            jSONObject.put("photoUrl", str7 != null ? str7 : "");
        } catch (Throwable unused) {
        }
        return jSONObject;
    }

    public static SavedGoogleAccount fromJson(JSONObject jSONObject) {
        if (jSONObject == null) {
            return null;
        }
        String strTrim = jSONObject.optString("email", "").trim();
        String strTrim2 = jSONObject.optString("masterToken", "").trim();
        if (strTrim.isEmpty() || strTrim2.isEmpty()) {
            return null;
        }
        SavedGoogleAccount account = new SavedGoogleAccount();
        account.email = strTrim;
        account.masterToken = strTrim2;
        account.googleUserId = GoogleAuthHelper.a(jSONObject.optString("googleUserId", ""));
        account.displayName = GoogleAuthHelper.a(jSONObject.optString("displayName", ""));
        account.givenName = GoogleAuthHelper.a(jSONObject.optString("givenName", ""));
        account.familyName = GoogleAuthHelper.a(jSONObject.optString("familyName", ""));
        account.photoUrl = GoogleAuthHelper.a(jSONObject.optString("photoUrl", ""));
        return account;
    }
}
// reverse by :- ZervexTeam Baap Of Featurestic xhut
