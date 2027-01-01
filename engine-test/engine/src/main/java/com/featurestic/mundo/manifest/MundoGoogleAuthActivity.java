// reverse by :- ZervexTeam Baap Of Featurestic xhut
package com.featurestic.mundo.manifest;

import android.R;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import com.featurestic.mundo.core.GamePackageResolver;
import com.featurestic.mundo.auth.SavedGoogleAccount;
import com.featurestic.mundo.auth.GoogleAuthTokenBundle;
import com.featurestic.mundo.auth.GoogleAuthHelper;
import com.featurestic.mundo.auth.GoogleSignInHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// reverse by :- ZervexTeam Baap Of Featurestic xhut
public class MundoGoogleAuthActivity extends Activity {
    public WebView a;
    public ProgressBar b;
    public TextView c;
    public LinearLayout d;
    public String e;
    public String f;
    public String g;
    public volatile boolean h = false;
    public final Handler i = new Handler(Looper.getMainLooper());

    public final void a() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setBackgroundColor(Color.parseColor("#121212"));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        linearLayout2.setPadding(24, 16, 24, 16);
        linearLayout2.setBackgroundColor(Color.parseColor("#1E1E1E"));
        TextView textView = new TextView(this);
        textView.setText("Google Sign-In");
        textView.setTextColor(-1);
        textView.setTextSize(16.0f);
        linearLayout2.addView(textView, new LinearLayout.LayoutParams(0, -2, 1.0f));
        Button button = new Button(this);
        button.setText("Close");
        button.setTextColor(-1);
        button.setBackgroundColor(Color.parseColor("#333333"));
        button.setOnClickListener(new View.OnClickListener() {
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MundoGoogleAuthActivity.this.a(view);
            }
        });
        linearLayout2.addView(button);
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, -2));
        ProgressBar progressBar = new ProgressBar(this, null, R.attr.progressBarStyleHorizontal);
        this.b = progressBar;
        progressBar.setIndeterminate(true);
        this.b.setVisibility(8);
        linearLayout.addView(this.b, new LinearLayout.LayoutParams(-1, 8));
        TextView textView2 = new TextView(this);
        this.c = textView2;
        textView2.setTextColor(-3355444);
        this.c.setTextSize(14.0f);
        this.c.setGravity(17);
        this.c.setPadding(32, 32, 32, 32);
        this.c.setVisibility(8);
        linearLayout.addView(this.c, new LinearLayout.LayoutParams(-1, -2));
        LinearLayout linearLayout3 = new LinearLayout(this);
        this.d = linearLayout3;
        linearLayout3.setOrientation(1);
        linearLayout.addView(this.d, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        setContentView(linearLayout);
    }

    public final /* synthetic */ void b(final SavedGoogleAccount dVar) {
        try {
            final GoogleAuthTokenBundle fVarA = GoogleAuthHelper.a(this, dVar, this.e, this.f, this.g);
            this.i.post(new Runnable() {
                @Override // java.lang.Runnable
                public final void run() {
                    MundoGoogleAuthActivity.this.c(fVarA);
                }
            });
        } catch (Throwable th) {
            Log.e("MundoGoogleAuth", "Saved account sign-in failed", th);
            this.i.post(new Runnable() {
                @Override // java.lang.Runnable
                public final void run() {
                    MundoGoogleAuthActivity.this.a(dVar);
                }
            });
        }
    }

    public final void c(final SavedGoogleAccount dVar) {
        this.b.setVisibility(0);
        this.c.setText("Signing in as " + dVar.email + "...");
        this.c.setVisibility(0);
        new Thread(new Runnable() {
            @Override // java.lang.Runnable
            public final void run() {
                MundoGoogleAuthActivity.this.b(dVar);
            }
        }, "Mundo-GoogleSignIn").start();
    }

    @Override // android.app.Activity
    public final void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        requestWindowFeature(1);
        Intent intent = getIntent();
        String stringExtra = intent != null ? intent.getStringExtra("mundo_google_target_pkg") : null;
        this.e = stringExtra;
        if (stringExtra == null || stringExtra.isEmpty()) {
            this.e = GamePackageResolver.resolve(this);
        }
        this.f = intent != null ? intent.getStringExtra("mundo_google_server_client_id") : null;
        this.g = intent != null ? intent.getStringExtra("mundo_google_scopes") : null;
        if (this.f == null || this.f.isEmpty()) {
            try {
                this.f = GoogleSignInHelper.a;
            } catch (Throwable ignored) {
            }
        }
        if (this.g == null || this.g.isEmpty()) {
            try {
                this.g = GoogleSignInHelper.a();
            } catch (Throwable ignored) {
            }
        }
        a();
        ArrayList arrayListA = GoogleAuthHelper.a(this);
        if (arrayListA.isEmpty()) {
            b();
        } else {
            a(arrayListA);
        }
    }

    @Override // android.app.Activity
    public final void onDestroy() {
        WebView webView = this.a;
        if (webView != null) {
            try {
                webView.destroy();
            } catch (Throwable unused) {
            }
        }
        super.onDestroy();
    }

    public final void b() {
        showEmbeddedSetup(null);
    }

    public final void showEmbeddedSetup(String reAuthEmail) {
        this.d.removeAllViews();
        this.b.setVisibility(0);
        this.c.setVisibility(8);
        CookieManager cookieManager = CookieManager.getInstance();
        cookieManager.setAcceptCookie(true);
        cookieManager.setCookie("https://accounts.google.com/EmbeddedSetup", "oauth_token=; Max-Age=0; Path=/");
        cookieManager.setCookie("https://accounts.google.com/", "oauth_token=; Max-Age=0; Path=/");
        cookieManager.flush();
        WebView webView = new WebView(this);
        this.a = webView;
        cookieManager.setAcceptThirdPartyCookies(webView, true);
        WebSettings settings = this.a.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        String userAgentString = settings.getUserAgentString();
        if (userAgentString != null && !userAgentString.contains("MinuteMaid")) {
            settings.setUserAgentString(userAgentString.concat(" MinuteMaid"));
        }
        this.a.setWebChromeClient(new GoogleAuthWebChromeClient(this));
        this.a.setWebViewClient(new GoogleAuthWebClient(this));
        this.d.addView(this.a, new LinearLayout.LayoutParams(-1, -1));
        Locale locale = Locale.getDefault();
        if (locale == null) {
            locale = Locale.getDefault();
        }
        if (locale == null) {
            locale = Locale.US;
        }
        String language = locale.getLanguage();
        if (language == null || language.isEmpty()) {
            language = "en";
        }
        String country = locale.getCountry();
        if (country == null || country.isEmpty()) {
            country = "IN";
        }
        Uri.Builder builderAppendQueryParameter = Uri.parse("https://accounts.google.com/EmbeddedSetup").buildUpon().appendQueryParameter("source", "android").appendQueryParameter("xoauth_display_name", "Android Device").appendQueryParameter("lang", language);
        Locale locale2 = Locale.US;
        builderAppendQueryParameter.appendQueryParameter("cc", country.toLowerCase(locale2)).appendQueryParameter("langCountry", (language + "_" + country).toLowerCase(locale2)).appendQueryParameter("hl", language + "-" + country).appendQueryParameter("tmpl", "new_account");
        if (reAuthEmail != null && reAuthEmail.contains("@")) {
            builderAppendQueryParameter.appendQueryParameter("Email", reAuthEmail.trim());
        }
        String string = builderAppendQueryParameter.build().toString();
        Log.i("MundoGoogleAuth", "Loading Google EmbeddedSetup: " + string);
        this.a.loadUrl(string);
    }

    public final /* synthetic */ void c(String str) {
        try {
            final GoogleAuthTokenBundle fVarA = GoogleAuthHelper.a(this, GoogleAuthHelper.a(this, str), this.e, this.f, this.g);
            this.i.post(new Runnable() {
                @Override // java.lang.Runnable
                public final void run() {
                    MundoGoogleAuthActivity.this.c(fVarA);
                }
            });
        } catch (Throwable th) {
            Log.e("MundoGoogleAuth", "OAuth token exchange failed", th);
            this.i.post(new Runnable() {
                @Override // java.lang.Runnable
                public final void run() {
                    MundoGoogleAuthActivity.this.a(th);
                }
            });
        }
    }

    public final /* synthetic */ void a(View view) {
        setResult(0);
        finish();
    }

    @Override
    public final void onBackPressed() {
        WebView webView = this.a;
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
            return;
        }
        setResult(0);
        finish();
    }

    public final void a(final ArrayList arrayList) {
        String str;
        String[] strArr = new String[arrayList.size() + 1];
        for (int i = 0; i < arrayList.size(); i++) {
            SavedGoogleAccount dVar = (SavedGoogleAccount) arrayList.get(i);
            String str2 = dVar.displayName;
            if (str2 != null && !str2.isEmpty()) {
                str = dVar.displayName + " (" + dVar.email + ")";
            } else {
                str = dVar.email;
            }
            strArr[i] = str;
        }
        strArr[arrayList.size()] = "Add another Google account";
        new AlertDialog.Builder(this).setTitle("Choose a Google Account").setItems(strArr, new DialogInterface.OnClickListener() {
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i2) {
                MundoGoogleAuthActivity.this.a(arrayList, dialogInterface, i2);
            }
        }).setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i2) {
                MundoGoogleAuthActivity.this.a(dialogInterface, i2);
            }
        }).setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override // android.content.DialogInterface.OnCancelListener
            public final void onCancel(DialogInterface dialogInterface) {
                MundoGoogleAuthActivity.this.a(dialogInterface);
            }
        }).show();
    }

    public final /* synthetic */ void a(List list, DialogInterface dialogInterface, int i) {
        if (i == list.size()) {
            b();
        } else {
            c((SavedGoogleAccount) list.get(i));
        }
    }

    public static String b(String str) {
        try {
            String cookie = CookieManager.getInstance().getCookie(str);
            if (cookie != null && !cookie.isEmpty()) {
                for (String str2 : cookie.split(";")) {
                    String strTrim = str2.trim();
                    int iIndexOf = strTrim.indexOf(61);
                    if (iIndexOf > 0 && strTrim.substring(0, iIndexOf).trim().equals("oauth_token")) {
                        return strTrim.substring(iIndexOf + 1).trim();
                    }
                }
            }
        } catch (Throwable unused) {
        }
        return null;
    }

    public final /* synthetic */ void a(DialogInterface dialogInterface, int i) {
        setResult(0);
        finish();
    }

    public final /* synthetic */ void a(DialogInterface dialogInterface) {
        setResult(0);
        finish();
    }

    public final /* synthetic */ void a(SavedGoogleAccount dVar) {
        this.b.setVisibility(8);
        this.c.setVisibility(8);
        Toast.makeText(this, "Session expired, please sign in again", 0).show();
        // microG-style quiet re-auth: keep the saved account and reload
        // EmbeddedSetup with the email prefilled instead of deleting the
        // account and forcing a full from-scratch login.
        showEmbeddedSetup(dVar.email);
    }

    public final boolean a(String str) {
        if (!this.h && str != null) {
            String strB = b(str);
            if (strB == null || strB.isEmpty()) {
                strB = b("https://accounts.google.com/EmbeddedSetup");
            }
            if (strB != null && !strB.isEmpty()) {
                this.h = true;
                this.b.setVisibility(0);
                this.c.setText("Completing Google Sign-In...");
                this.c.setVisibility(0);
                WebView webView = this.a;
                if (webView != null) {
                    webView.setVisibility(8);
                }
                final String oauthToken = strB;
                new Thread(new Runnable() {
                    @Override // java.lang.Runnable
                    public final void run() {
                        MundoGoogleAuthActivity.this.c(oauthToken);
                    }
                }, "Mundo-GoogleExchange").start();
                return true;
            }
        }
        return false;
    }

    public final /* synthetic */ void a(Throwable th) {
        this.h = false;
        this.b.setVisibility(8);
        this.c.setText("Google Sign-In failed: " + th.getMessage());
        WebView webView = this.a;
        if (webView != null) {
            webView.setVisibility(0);
        }
    }

    
    public final void c(GoogleAuthTokenBundle fVar) {
        String str;
        boolean z = false;
        if (fVar != null && (str = fVar.email) != null && !str.isEmpty()) {
            Intent intent = new Intent();
            intent.putExtra("com.featurestic.box.google_web_email", fVar.email);
            intent.putExtra("com.featurestic.box.google_web_name", fVar.displayName);
            intent.putExtra("com.featurestic.box.google_web_sub", fVar.accountId);
            intent.putExtra("com.featurestic.box.google_web_id_token", fVar.idToken);
            intent.putExtra("com.featurestic.box.google_web_auth_code", fVar.authCode);
            intent.putExtra("com.featurestic.box.google_web_given_name", fVar.givenName);
            intent.putExtra("com.featurestic.box.google_web_family_name", fVar.familyName);
            intent.putExtra("com.featurestic.box.google_web_photo_url", fVar.photoUrl);
            StringBuilder sbAppend = new StringBuilder("Delivered Google TokenBundle for ").append(fVar.email).append(" idToken=");
            String str2 = fVar.idToken;
            StringBuilder sbAppend2 = sbAppend.append((str2 == null || str2.isEmpty()) ? false : true).append(" authCode=");
            String str3 = fVar.authCode;
            if (str3 != null && !str3.isEmpty()) {
                z = true;
            }
            Log.i("MundoGoogleAuth", sbAppend2.append(z).toString());
            setResult(-1, intent);
            finish();
            return;
        }
        setResult(0);
        finish();
    }
}
// reverse by :- ZervexTeam Baap Of Featurestic xhut
