package org.applocator;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;

public final class AppLocatorApplication extends Application {
    static void applyLanguage(Context context){
        SharedPreferences p=context.getSharedPreferences("language_settings",Context.MODE_PRIVATE);
        String[] fav=UiText.preferences(p.getString("first","it"),p.getString("second","en"));
        String mode=UiText.validMode(p.getString("mode","auto"),fav);
        String system=Resources.getSystem().getConfiguration().getLocales().get(0).getLanguage();
        UiText.configure(mode,system);
    }
    @Override public void onCreate(){super.onCreate();applyLanguage(this);}
    @Override public void onConfigurationChanged(Configuration config){
        super.onConfigurationChanged(config);applyLanguage(this);
    }
}
