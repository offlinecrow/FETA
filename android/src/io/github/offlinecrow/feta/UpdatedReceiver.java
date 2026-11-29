package io.github.offlinecrow.feta;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * Runs once right after Android has replaced FETA with a newer version.
 * It removes an update file left by older versions and tries to open FETA again. Newer Android versions may not allow an app
 * to open itself from the background; in that case the installer's own "Open" button does it, or the
 * "FETA is updated" note in the notification bar.
 */
public class UpdatedReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (!Intent.ACTION_MY_PACKAGE_REPLACED.equals(intent.getAction())) return;
        // Versions before 1.6 downloaded the update into the app's own storage. The file is not needed any more.
        try { new java.io.File(new java.io.File(context.getCacheDir(), "update"), "FETA.apk").delete(); } catch (Exception ignored) { }
        // Android drops an app's alarms when it is replaced, so the reminders are set again.
        try { NotifyReceiver.arm(context); } catch (Exception ignored) { }
        try { NotifyReceiver.showUpdated(context); } catch (Exception ignored) { }
        try {
            Intent open = new Intent(context, MainActivity.class);
            open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            context.startActivity(open);
        } catch (Exception ignored) { }
    }
}
