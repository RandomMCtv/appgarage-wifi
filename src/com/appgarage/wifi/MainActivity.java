package com.appgarage.wifi;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.View;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(new View(this) {
            @Override
            protected void onDraw(Canvas cv) {
                cv.drawColor(0xFF0B0E12);
                Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
                p.setTextSize(36f);
                p.setColor(0xFF37E07A);
                cv.drawText("AppGarage WiFi: Activity OK", 40, 160, p);
                p.setColor(0xFF7FB0FF);
                p.setTextSize(24f);
                cv.drawText("If you see this, the crash is in WifiManager logic", 40, 220, p);
                cv.drawText("not in the Activity or View setup.", 40, 256, p);
            }
        });
    }
}
