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
import java.util.List;

/**
 * WiFi diagnostic and connector screen for the InTouch 800x480 display.
 *
 * Connects to the configured hotspot, shows IP address, and tests
 * internet reachability. Used to confirm WiFi hardware on the DCU
 * and as a stepping stone toward restoring connected nav features.
 *
 * Credentials are compiled in — rebuild the EPK if the password changes.
 */
public class WifiConnectView extends View {

    private static final String TARGET_SSID = "Rodriguez1G";
    private static final String TARGET_PASS = "Rodriguez2025";
    private static final String TEST_URL    = "http://connectivitycheck.android.com/generate_204";

    private static final int BG=0xFF0B0E12, PANEL=0xFF151B22, LABEL=0xFF7FB0FF,
            VAL=0xFFFFFFFF, DIM=0xFF6A7684,
            OK=0xFF37E07A, WARN=0xFFFFB020, DANGER=0xFFFF4040, AF=0xFF39C0FF;

    private final Paint      p           = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final WifiManager wm;

    private String hwStatus       = "Checking...";
    private String netStatus      = "Checking...";
    private String ipStatus       = "--";
    private String internetStatus = "Not tested";
    private int    hwColor        = DIM;
    private int    netColor       = DIM;
    private int    ipColor        = DIM;
    private int    netTestColor   = DIM;

    private boolean busy = false;

    public WifiConnectView(Context ctx) {
        super(ctx);
        setBackgroundColor(BG);
        p.setTypeface(Typeface.MONOSPACE);
        wm = (WifiManager) ctx.getSystemService(Context.WIFI_SERVICE);
        refresh();
    }

    public void refresh() {
        if (!wm.isWifiEnabled()) {
            hwStatus  = "Disabled";  hwColor  = DANGER;
            netStatus = "--";        netColor = DIM;
            ipStatus  = "--";        ipColor  = DIM;
            internetStatus = "Not tested"; netTestColor = DIM;
        } else {
            hwStatus = "Enabled"; hwColor = OK;
            WifiInfo info = wm.getConnectionInfo();
            if (info != null && info.getNetworkId() != -1 && info.getIpAddress() != 0) {
                String ssid = info.getSSID().replace("\"", "");
                netStatus = ssid.isEmpty() ? "Connected" : ssid;
                netColor  = OK;
                int ip = info.getIpAddress();
                ipStatus = (ip & 0xFF) + "." + ((ip>>8)&0xFF) + "." + ((ip>>16)&0xFF) + "." + ((ip>>24)&0xFF);
                ipColor  = VAL;
            } else {
                netStatus = "Not connected"; netColor = WARN;
                ipStatus  = "--";            ipColor  = DIM;
            }
        }
        invalidate();
    }

    public void connectToTarget() {
        if (busy) return;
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

        int netId = -1;
        List<WifiConfiguration> existing = wm.getConfiguredNetworks();
        if (existing != null) {
            for (WifiConfiguration c : existing) {
                if (("\"" + TARGET_SSID + "\"").equals(c.SSID)) {
                    netId = c.networkId;
                    wm.updateNetwork(conf);
                    break;
                }
            }
        }
        if (netId == -1) netId = wm.addNetwork(conf);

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
            }, 6000);
        } else {
            netStatus = "Config failed"; netColor = DANGER;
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
                    HttpURLConnection c = (HttpURLConnection) new URL(TEST_URL).openConnection();
                    c.setConnectTimeout(6000);
                    c.setReadTimeout(6000);
                    c.setInstanceFollowRedirects(false);
                    int code = c.getResponseCode();
                    return code == 204 ? "Reachable (" + code + ")" : "Got " + code;
                } catch (Exception e) {
                    return "Unreachable: " + e.getMessage();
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
            int bx1 = W/2 - 240, bx2 = W/2 - 20,
                bx3 = W/2 + 20,  bx4 = W/2 + 240;
            if (y >= 340 && y <= 410) {
                if (x >= bx1 && x <= bx2) connectToTarget();
                else if (x >= bx3 && x <= bx4) testInternet();
            } else if (y >= 424 && y <= 462) {
                int rx1 = W/2 - 120, rx2 = W/2 + 120;
                if (x >= rx1 && x <= rx2) refresh();
            }
        }
        return true;
    }

    @Override
    protected void onDraw(Canvas cv) {
        int W = getWidth(), H = getHeight();
        p.setColor(BG); cv.drawRect(0, 0, W, H, p);

        // header
        p.setColor(LABEL); p.setTextSize(20f); center(cv, "APPGARAGE  WIFI", W/2, 38);
        hdivider(cv, 16, 50, W-32);

        // status rows
        statusRow(cv, "WIFI HARDWARE", hwStatus,       hwColor,     110);
        statusRow(cv, "NETWORK",       netStatus,      netColor,    170);
        statusRow(cv, "IP ADDRESS",    ipStatus,       ipColor,     230);
        statusRow(cv, "INTERNET",      internetStatus, netTestColor, 290);

        hdivider(cv, 16, 318, W-32);

        // buttons
        drawBtn(cv, "CONNECT TO\n" + TARGET_SSID, W/2-240, 340, 220, 68);
        drawBtn(cv, "TEST\nINTERNET",              W/2+20,  340, 220, 68);
        drawBtn(cv, "REFRESH",                     W/2-120, 424,  240, 38);

        // footer
        p.setColor(DIM); p.setTextSize(11f);
        center(cv, "WiFi hardware unconfirmed on Q60 — results tell us if the radio is accessible", W/2, H-8);
    }

    private void statusRow(Canvas cv, String label, String value, int color, int y) {
        int W = getWidth();
        p.setColor(PANEL); cv.drawRect(16, y-28, W-16, y+10, p);
        p.setColor(DIM);   p.setTextSize(13f); cv.drawText(label, 32, y, p);
        p.setColor(color); p.setTextSize(20f); cv.drawText(value, 280, y, p);
    }

    private void drawBtn(Canvas cv, String label, int x, int y, int w, int h) {
        p.setColor(PANEL);
        cv.drawRect(x, y, x+w, y+h, p);
        p.setColor(AF); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(1f);
        cv.drawRect(x, y, x+w, y+h, p);
        p.setStyle(Paint.Style.FILL);
        String[] lines = label.split("\n");
        if (lines.length == 1) {
            p.setColor(VAL); p.setTextSize(16f);
            center(cv, label, x+w/2, y+h/2+6);
        } else {
            p.setColor(VAL); p.setTextSize(14f);
            center(cv, lines[0], x+w/2, y+h/2-4);
            p.setColor(AF);  p.setTextSize(13f);
            center(cv, lines[1], x+w/2, y+h/2+14);
        }
    }

    private void hdivider(Canvas cv, int x, int y, int w) {
        p.setColor(DIM); p.setAlpha(80);
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(0.5f);
        cv.drawLine(x, y, x+w, y, p);
        p.setStyle(Paint.Style.FILL); p.setAlpha(255);
    }

    private void center(Canvas cv, String s, int cx, int y) {
        cv.drawText(s, cx - p.measureText(s)/2, y, p);
    }
}
