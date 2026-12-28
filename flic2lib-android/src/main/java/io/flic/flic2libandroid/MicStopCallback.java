package io.flic.flic2libandroid;

public interface MicStopCallback {
    /** The stream was stopped. */
    int SUCCESS = 0;
    /** There is no stream with the given ID, or (without discard) its recording has already finished. */
    int UNKNOWN_ID_OR_ALREADY_FINISHED = 1;
    /** The button is not connected and ready (see {@link Flic2ButtonListener#onReady(Flic2Button, long)}). Nothing was sent. */
    int NOT_READY = -1;
    /** The button doesn't have a mic. Nothing was sent. */
    int NOT_SUPPORTED = -2;

    /**
     * Result of {@link Flic2Button#micStopByHostDefinedId(long, boolean, MicStopCallback)} or
     * {@link Flic2Button#micStopByDeviceDefinedId(long, boolean, MicStopCallback)}.
     *
     * @param result One of {@link #SUCCESS}, {@link #UNKNOWN_ID_OR_ALREADY_FINISHED}, {@link #NOT_READY}, {@link #NOT_SUPPORTED}. Treat any other result code as a generic error.
     */
    void onResult(int result);
}
