package io.flic.flic2libandroid;

import java.util.List;

public interface GetMicOfflineConfigCallback {
    /** The offline rules were read. */
    int SUCCESS = 0;
    /** The button is not connected and ready (see {@link Flic2ButtonListener#onReady(Flic2Button, long)}). Nothing was sent. */
    int NOT_READY = -1;
    /** The button doesn't have a mic. Nothing was sent. */
    int NOT_SUPPORTED = -2;

    /**
     * Result of {@link Flic2Button#getMicOfflineConfig(GetMicOfflineConfigCallback)}.
     *
     * @param result One of {@link #SUCCESS}, {@link #NOT_READY}, {@link #NOT_SUPPORTED}. Treat any other result code as a generic error.
     * @param offlineRules The currently stored offline rules, with buzzer sounds resolved. {@code null} unless {@link #SUCCESS}.
     */
    void onResult(int result, List<MicRule> offlineRules);
}
