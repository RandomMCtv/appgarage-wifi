package com.appgarage.wifi;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.AsyncTask;
import android.view.MotionEvent;
import android.view.View;
import java.net.HttpURLConnection;
import java.net.URL;

public class WifiConnectView extends View {

    private static final String TARGET_SSID = "Rodriguez1G";
    private static final String TARGET_PASS = "Rodriguez2025";
    private static final String TEST_URL    = "http://connectivitycheck.android.com/generate_204";

    private static final int BG=0xFF0B0E12, PANEL=0xFF151B22, LABEL=0xFF7FB0FF,
            VAL=0xFFFFFFFF, DIM=0xFF6A7684,
            OK=0xFF37E07A, WARN=0xFFFFB020, DANGER=0xFFFF4040, AF=0xFF39C0FF;

    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private WifiManager wm = null;

    private String hwStatus       = "Initializing...";
    private String netStatus      = "--";
    private String ipStatus       = "--";
    private String internetStatus = "Not tested";
    private int    hwColor        = DIM;
    private int    netColor       = DIM;
    private int    ipColor        = DIM;
    private int    netTestColor   = DIM;
    private boolean busy          = false;

    public WifiConnectView(Context ctx) {
        super(ctx);
        setBackgroundColor(BG);
        p.setTypeface(Typeface.MONOSPACE);
        try {
            wm = (WifiManager) ctx.getSystemService(Context.WIFI_SERVICE);
        } catch (Exception e) {
            wm = null;
        }
        if (wm == null) {
            hwStatus = "WifiManager unavailable"; hwColor = DANGER;
        } else {
            refresh();
        }
    }

    public void refresh() {
        try {
            if (wm == null) {
                hwStatus = "WifiManager unavailable"; hwColor = DANGER;
                invalidate(); return;
            }
            boolean enabled = wm.isWifiEnabled();
            if (!enabled) {
                hwStatus = "Disabled";  hwColor  = DANGER;
                netStatus = "--";       netColor = DIM;
                ipStatus  = "--";       ipColor  = DIM;
                invalidate(); return;
            }
            hwStatus = "Enabled"; hwColor = OK;
            WifiInfo info = wm.getConnectionInfo();
            int ip = (info != null) ? info.getIpAddress() : 0;
            if (info != null && info.getNetworkId() != -1 && ip != 0) {
                String ssid = info.getSSID();
                if (ssid != null) ssid = ssid.replace("\"", ""); else ssid = "Connected";
                netStatus = ssid;  netColor = OK;
                ipStatus  = (ip&0xFF)+"."+((ip>>8)&0xFF)+"."+((ip>>16)&0xFF)+"."+((ip>>24)&0xFF);
                ipColor   = VAL;
            } else {
                netStatus = "Not connected"; netColor = WARN;
                ipStatus  = "--";            ipColor  = DIM;
            }
        } catch (Exception e) {
            hwStatus  = "Error: " + e.getMessage(); hwColor = DANGER;
        }
        invalidate();
    }

    public void connectToTarget() {
        if (busy || wm == null) return;
        try {
            if (!wm.isWifiEnabled()) wm.setWifiEnabled(true);
            WifiConfiguration conf = new WifiConfiguration();
            conf.SSID         = "\"" + TARGET_SSID + "\"";
            conf.preSharedKey = "\"" + TARGET_PASS + "\"";
            conf.allowedKeyManagement.set(WifiConfiguration.KeyMgmt.WPA_PSK);
            conf.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.CCMP);
            conf.allowedGroupCiphers.set(WifiConfiguration.GroupCipher.TKIP);
            conf.allowedPairwiseCiphers.set(WifiConfiguration.PairwiseCipher.CCMP);
            conf.allowedPairwiseCiphers.set(WifiConfiguration.PairwiseCipher.TKIP);
            conf.allowedProtocols.set(WifiConfiguration.Protocol.RSN);
            conf.allowedProtocols.set(WifiConfiguration.Protocol.WPA);
            int netId = wm.addNetwork(conf);
            if (netId != -1) {
                wm.disconnect();
                wm.enableNetwork(netId, true);
                wm.reconnect();
                netStatus = "Connecting..."; netColor = WARN;
                ipStatus  = "--";            ipColor  = DIM;
                internetStatus = "Not tested"; netTestColor = DIM;
                invalidate();
                busy = true;
                postDelayed(new Runnable() {
                    public void run() { busy = false; refresh(); }
                }, 7000);
            } else {
                netStatus = "addNetwork failed"; netColor = DANGER;
                invalidate();
            }
        } catch (Exception e) {
            netStatus = "Err: " + e.getMessage(); netColor = DANGER;
            invalidate();
        }
    }

    public void testInternet() {
        if (busy) return;
        internetStatus = "Testing..."; netTestColor = WARN;
        invalidate();
        new AsyncTask<Void, Void, String>() {
            protected String doInBackground(Void... v) {
                try {
                    HttpURLConnection c = (HttpURLConnection)
                        new URL(TEST_URL).openConnection();
                    c.setConnectTimeout(7000);
                    c.setReadTimeout(7000);
                    c.setInstanceFollowRedirects(false);
                    int code = c.getResponseCode();
                    return code == 204 ? "Reachable" : "Got HTTP " + code;
                } catch (Exception e) {
                    return "Unreachable: " + e.getClass().getSimpleName();
                }
            }
            protected void onPostExecute(String result) {
                internetStatus = result;
                netTestColor   = result.startsWith("Reachable") ? OK : DANGER;
                invalidate();
            }
        }.execute();
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (e.getAction() == MotionEvent.ACTION_UP) {
            float x = e.getX(), y = e.getY();
            int W = getWidth();
            if (y >= 340 && y <= 414) {
                if (x >= W/2-240 && x <= W/2-20)  connectToTarget();
                else if (x >= W/2+20 && x <= W/2+240) testInternet();
            } else if (y >= 428 && y <= 466) {
                if (x >= W/2-120 && x <= W/2+120) refresh();
            }
        }
        return true;
    }

    @Override
    protected void onDraw(Canvas cv) {
        try {
            int W = getWidth(), H = getHeight();
            p.setColor(BG); cv.drawRect(0, 0, W, H, p);

            p.setColor(LABEL); p.setTextSize(20f);
            center(cv, "APPGARAGE  WIFI", W/2, 38);

            p.setColor(DIM); p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(0.5f);
            cv.drawLine(16, 50, W-16, 50, p);
            p.setStyle(Paint.Style.FILL);

            row(cv, "WIFI HARDWARE", hwStatus,       hwColor,     110, W);
            row(cv, "NETWORK",       netStatus,      netColor,    170, W);
            row(cv, "IP ADDRESS",    ipStatus,       ipColor,     230, W);
            row(cv, "INTERNET",      internetStatus, netTestColor, 290, W);

            p.setColor(DIM); p.setStyle(Paint.Style.STROKE);
            cv.drawLine(16, 318, W-16, 318, p);
            p.setStyle(Paint.Style.FILL);

            btn(cv, "CONNECT", W/2-240, 340, 220, 72);
            btn(cv, "TEST INTERNET", W/2+20, 340, 220, 72);
            btn(cv, "REFRESH", W/2-120, 428, 240, 38);

            p.setColor(DIM); p.setTextSize(11f);
            center(cv, "SSID: " + TARGET_SSID + "   Target: Rodriguez1G", W/2, H-8);
        } catch (Exception e) {
            p.setColor(DANGER); p.setTextSize(18f);
            p.getCanvas();
            cv.drawText("Draw error: " + e.getMessage(), 20, 200, p);
        }
    }

    private void row(Canvas cv, String label, String value, int color, int y, int W) {
        p.setColor(PANEL); cv.drawRect(16, y-28, W-16, y+10, p);
        p.setColor(DIM);   p.setTextSize(13f); cv.drawText(label, 32, y, p);
        p.setColor(color); p.setTextSize(20f); cv.drawText(value, 280, y, p);
    }

    private void btn(Canvas cv, String label, int x, int y, int w, int h) {
        p.setColor(PANEL); cv.drawRect(x, y, x+w, y+h, p);
        p.setColor(AF); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(1f);
        cv.drawRect(x, y, x+w, y+h, p);
        p.setStyle(Paint.Style.FILL);
        p.setColor(VAL); p.setTextSize(15f);
        center(cv, label, x+w/2, y+h/2+6);
    }

    private void center(Canvas cv, String s, int cx, int y) {
        cv.drawText(s, cx - p.measureText(s)/2, y, p);
    }
}
