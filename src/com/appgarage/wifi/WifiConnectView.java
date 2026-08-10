package com.appgarage.wifi;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.net.wifi.WifiManager;
import android.view.View;

public class WifiConnectView extends View {

    public WifiConnectView(Context ctx) {
        super(ctx);
    }

    @Override
    protected void onDraw(Canvas cv) {
        cv.drawColor(0xFF0B0E12);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setTextSize(28f);

        String line1, line2, line3;
        try {
            line1 = "Step 1: View rendering OK";
            p.setColor(0xFF37E07A);
            cv.drawText(line1, 40, 100, p);
        } catch (Throwable t) {
            return;
        }

        try {
            Object svc = getContext().getSystemService(Context.WIFI_SERVICE);
            if (svc == null) {
                line2 = "Step 2: getSystemService returned null";
                p.setColor(0xFFFF4040);
            } else {
                line2 = "Step 2: WifiManager obtained OK";
                p.setColor(0xFF37E07A);
            }
            cv.drawText(line2, 40, 160, p);
        } catch (Throwable t) {
            p.setColor(0xFFFF4040);
            cv.drawText("Step 2 threw: " + t.getClass().getSimpleName(), 40, 160, p);
            p.setTextSize(18f);
            cv.drawText(t.getMessage() != null ? t.getMessage() : "no message", 40, 200, p);
            return;
        }

        try {
            WifiManager wm = (WifiManager) getContext().getSystemService(Context.WIFI_SERVICE);
            boolean enabled = wm.isWifiEnabled();
            line3 = "Step 3: isWifiEnabled = " + enabled;
            p.setColor(0xFF37E07A);
            cv.drawText(line3, 40, 220, p);
        } catch (Throwable t) {
            p.setColor(0xFFFF4040);
            cv.drawText("Step 3 threw: " + t.getClass().getSimpleName(), 40, 220, p);
            p.setTextSize(18f);
            cv.drawText(t.getMessage() != null ? t.getMessage() : "no message", 40, 260, p);
            return;
        }

        p.setColor(0xFF7FB0FF);
        p.setTextSize(22f);
        cv.drawText("All steps passed. Full app ready to build.", 40, 320, p);
    }
}
