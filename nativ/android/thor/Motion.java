package org.projectnativ.thor;

import android.app.Activity;
import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Handler;
import android.os.HandlerThread;
import android.view.Surface;

/* The handheld's own accelerometer and gyroscope as the Vita's motion sensor: its controller has none of its own. The axes
 * are the picture's (x right, y up the screen, z out of it), whichever way round the screen is turned. */
public final class Motion implements SensorEventListener {
    private final Activity a;
    private final SensorManager m;
    private HandlerThread t;
    private volatile int rot;
    public Motion(Activity a) { this.a = a; m = (SensorManager) a.getSystemService(Context.SENSOR_SERVICE); }

    public void start() {
        if (m == null || t != null || !ThorBridge.ready()) return;
        turned();
        t = new HandlerThread("motion"); t.start(); Handler h = new Handler(t.getLooper());
        for (int type : new int[] {Sensor.TYPE_ACCELEROMETER, Sensor.TYPE_GYROSCOPE}) { Sensor s = m.getDefaultSensor(type); if (s != null) m.registerListener(this, s, 10000, h); }
    }
    public void stop() { if (t == null) return; m.unregisterListener(this); t.quitSafely(); t = null; }
    private void turned() { rot = a.getWindowManager().getDefaultDisplay().getRotation(); }

    private int n;
    @Override public void onSensorChanged(SensorEvent e) {
        if (n++ % 100 == 0) turned();
        float x = e.values[0], y = e.values[1], u = x, v = y;
        if (rot == Surface.ROTATION_90) { u = -y; v = x; } else if (rot == Surface.ROTATION_180) { u = -x; v = -y; } else if (rot == Surface.ROTATION_270) { u = y; v = -x; }
        float z = e.values[2];
        if (e.sensor.getType() == Sensor.TYPE_GYROSCOPE) { float[] g = level(e.values, e.timestamp); float gx = x - g[0], gy = y - g[1]; z -= g[2];
            u = gx; v = gy; if (rot == Surface.ROTATION_90) { u = -gy; v = gx; } else if (rot == Surface.ROTATION_180) { u = -gx; v = -gy; } else if (rot == Surface.ROTATION_270) { u = gy; v = -gx; } }
        ThorBridge.motion(e.sensor.getType() == Sensor.TYPE_GYROSCOPE, u, v, z, e.timestamp);
    }
    /* what the gyroscope reads lying still (the Thor's: some 4 degrees a second), learned whenever a second passes with no turning */
    private final float[] still = new float[3], lo = new float[3], hi = new float[3], sum = new float[3];
    private int count; private long since;
    private float[] level(float[] v, long t) {
        if (count == 0) since = t;
        boolean steady = true;
        for (int i = 0; i < 3; i++) { if (count == 0) { lo[i] = hi[i] = v[i]; sum[i] = 0; } lo[i] = Math.min(lo[i], v[i]); hi[i] = Math.max(hi[i], v[i]); sum[i] += v[i]; if (hi[i] - lo[i] > .035f || Math.abs(v[i]) > .25f) steady = false; }
        count++;
        if (!steady) count = 0;
        else if (t - since > 1000000000L) { for (int i = 0; i < 3; i++) still[i] = sum[i] / count; count = 0; }
        return still;
    }
    @Override public void onAccuracyChanged(Sensor s, int acc) {}
}
