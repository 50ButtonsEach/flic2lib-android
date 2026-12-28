package io.flic.flic2libandroid;

public interface MicDiscardCallback {
    /** The buffer was discarded. */
    int SUCCESS = 0;
    /** The button is not connected and ready (see {@link Flic2ButtonListener#onReady(Flic2Button, long)}). Nothing was sent. */
    int NOT_READY = -1;
    /** The button doesn't have a mic. Nothing was sent. */
    int NOT_SUPPORTED = -2;

    /**
     * Result of {@link Flic2Button#micDiscard(boolean, boolean, MicDiscardCallback)}.
     *
     * <p>On success, all future mic events belong to new streams started after the button received the request
     * (except an ongoing recording, if it was requested to be kept).</p>
     *
     * @param result One of {@link #SUCCESS}, {@link #NOT_READY}, {@link #NOT_SUPPORTED}. Treat any other result code as a generic error.
     */
    void onResult(int result);
}
