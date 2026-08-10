package com.appgarage.wifi;

import android.app.Activity;
import android.os.Bundle;

public class MainActivity extends Activity {

    private WifiConnectView view;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        view = new WifiConnectView(this);
        setContentView(view);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (view != null) view.refresh();
    }
}
