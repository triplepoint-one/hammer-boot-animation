package com.nxextras.bootanim;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

/** With Random on, chooses the next start's animation as soon as this start is done. */
public final class BootReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) {
        // An empty setting means it was switched off from the Mac: leave it off.
        if (!Intent.ACTION_BOOT_COMPLETED.equals(i.getAction()) || !BootAnim.random(c) || BootAnim.current().isEmpty()) return;
        Log.i("NXBoot", "random: " + (BootAnim.pickRandom() ? BootAnim.current() : "not changed"));
    }
}
