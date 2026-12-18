package com.malab.app;

import android.content.Context;
import android.content.pm.ActivityInfo;
import android.media.AudioManager;
import android.provider.Settings;
import android.view.Window;
import android.view.WindowManager;

import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

@CapacitorPlugin(name = "SystemControls")
public class SystemControlsPlugin extends Plugin {

    private AudioManager audio() {
        return (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);
    }

    @PluginMethod
    public void getVolume(PluginCall call) {
        AudioManager a = audio();
        int max = a.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
        int cur = a.getStreamVolume(AudioManager.STREAM_MUSIC);
        JSObject r = new JSObject();
        r.put("value", max == 0 ? 0 : (double) cur / max);
        call.resolve(r);
    }

    @PluginMethod
    public void setVolume(PluginCall call) {
        double v = Math.max(0, Math.min(1, call.getDouble("value", 0.5)));
        AudioManager a = audio();
        int max = a.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
        a.setStreamVolume(AudioManager.STREAM_MUSIC, (int) Math.round(v * max), 0);
        call.resolve();
    }

    @PluginMethod
    public void getBrightness(PluginCall call) {
        float b = getActivity().getWindow().getAttributes().screenBrightness;
        if (b < 0) {
            try {
                int s = Settings.System.getInt(getContext().getContentResolver(), Settings.System.SCREEN_BRIGHTNESS);
                b = s / 255f;
            } catch (Exception e) {
                b = 0.5f;
            }
        }
        JSObject r = new JSObject();
        r.put("value", b);
        call.resolve(r);
    }

    @PluginMethod
    public void setBrightness(PluginCall call) {
        final float v = (float) Math.max(0.01, Math.min(1, call.getDouble("value", 0.5)));
        getActivity().runOnUiThread(() -> {
            Window w = getActivity().getWindow();
            WindowManager.LayoutParams lp = w.getAttributes();
            lp.screenBrightness = v;
            w.setAttributes(lp);
            call.resolve();
        });
    }

    @PluginMethod
    public void setImmersive(PluginCall call) {
        final boolean on = call.getBoolean("on", true);
        final boolean landscape = call.getBoolean("landscape", true);
        getActivity().runOnUiThread(() -> {
            Window w = getActivity().getWindow();
            WindowCompat.setDecorFitsSystemWindows(w, !on);
            WindowInsetsControllerCompat c = WindowCompat.getInsetsController(w, w.getDecorView());
            if (on) {
                c.hide(WindowInsetsCompat.Type.systemBars());
                c.setSystemBarsBehavior(WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                getActivity().setRequestedOrientation(landscape
                        ? ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                        : ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
            } else {
                c.show(WindowInsetsCompat.Type.systemBars());
                getActivity().setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
            }
            call.resolve();
        });
    }

    @PluginMethod
    public void setOrientation(PluginCall call) {
        final boolean landscape = call.getBoolean("landscape", true);
        getActivity().runOnUiThread(() -> {
            getActivity().setRequestedOrientation(landscape
                    ? ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                    : ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT);
            call.resolve();
        });
    }

    @PluginMethod
    public void keepAwake(PluginCall call) {
        final boolean on = call.getBoolean("on", true);
        getActivity().runOnUiThread(() -> {
            Window w = getActivity().getWindow();
            if (on) w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            else w.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            call.resolve();
        });
    }
}
