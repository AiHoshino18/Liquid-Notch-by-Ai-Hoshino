package com.liquid.notch;

import android.app.Application;

public class App extends Application {
    @Override public void onCreate() {
        super.onCreate();
        P.init(this); Ui.density = getResources().getDisplayMetrics().density;
        try { Receivers.channels(this); } catch (Throwable ignored) { }
    }
}
