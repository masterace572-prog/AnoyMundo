// reverse by :- ZervexTeam Baap Of Featurestic xhut
package com.featurestic.mundo.auth;

import java.io.IOException;

// reverse by :- ZervexTeam Baap Of Featurestic xhut
public final class AuthHttpException extends IOException {
    public final String code;

    public AuthHttpException(String code, String response) {
        super(code + ": " + response);
        this.code = code;
    }
}
// reverse by :- ZervexTeam Baap Of Featurestic xhut
