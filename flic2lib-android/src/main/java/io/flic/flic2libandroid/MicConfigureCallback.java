package io.flic.flic2libandroid;

public interface MicConfigureCallback {
    /** The configuration was applied. */
    int SUCCESS = 0;
    /** The button rejected the configuration. Nothing changed. */
    int INVALID_CONFIG = 1;
    /** The button is busy. Nothing changed. */
    int BUSY = 2;
    /** The button is not connected and ready (see {@link Flic2ButtonListener#onReady(Flic2Button, long)}). Nothing was sent. */
    int NOT_READY = -1;
    /** The button doesn't have a mic. Nothing was sent. */
    int NOT_SUPPORTED = -2;

    /**
     * Result of {@link Flic2Button#micConfigure}.
     *
     * <p>On a non-success result, nothing changed on the button: configuration and attach state stay as they were.</p>
     *
     * @param result One of {@link #SUCCESS}, {@link #INVALID_CONFIG}, {@link #BUSY}, {@link #NOT_READY}, {@link #NOT_SUPPORTED}. Treat any other result code as a generic error.
     * @param hasOngoingHostStream Whether there is an ongoing recording started by an app with {@link Flic2Button#micStart}.
     * @param hostDefinedId The ID chosen by the app for the ongoing recording, if {@code hasOngoingHostStream}.
     * @param hasBufferedData Whether there is data in the mic buffer.
     */
    void onResult(int result, boolean hasOngoingHostStream, long hostDefinedId, boolean hasBufferedData);
}
