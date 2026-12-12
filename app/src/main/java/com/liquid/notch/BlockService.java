package com.liquid.notch;

import android.os.Build;
import android.telecom.Call;
import android.telecom.CallScreeningService;

/** Call blocking (when Liquid Notch is your "caller ID & spam" app): numbers on your block list, and hidden numbers if you choose.
 *  It also tells the island who is calling. */
public class BlockService extends CallScreeningService {
    @Override public void onScreenCall(Call.Details d) {
        P.init(this);
        String num = d.getHandle() != null ? d.getHandle().getSchemeSpecificPart() : "";
        if (num == null) num = "";
        boolean incoming = Build.VERSION.SDK_INT < 29 || d.getCallDirection() == Call.Details.DIRECTION_INCOMING;
        boolean block = incoming && (blocked(num) || (P.b("callBlockHidden") && num.trim().isEmpty()));
        CallResponse.Builder b = new CallResponse.Builder();
        if (block) b.setDisallowCall(true).setRejectCall(true).setSkipCallLog(false).setSkipNotification(false);
        try { respondToCall(d, b.build()); } catch (Throwable ignored) { }
        if (block) IslandService.blocked(num.isEmpty() ? "a hidden number" : num);
        else if (incoming) IslandService.incoming(num);
    }

    static String digits(String s) { String d = s == null ? "" : s.replaceAll("[^0-9]", ""); return d.length() > 10 ? d.substring(d.length() - 10) : d; }
    static boolean blocked(String num) {
        String n = digits(num); if (n.isEmpty()) return false;
        for (String b : P.set("callBlock")) { String x = digits(b); if (!x.isEmpty() && x.equals(n)) return true; }
        return false;
    }
}
