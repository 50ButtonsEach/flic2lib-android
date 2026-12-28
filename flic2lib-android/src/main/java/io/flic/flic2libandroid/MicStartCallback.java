package io.flic.flic2libandroid;

public interface MicStartCallback {
    /** The stream was started. */
    int SUCCESS = 0;
    /** The button rejected the stream parameters. Nothing is preempted. */
    int INVALID_PARAMETERS = 1;
    /** Not enough room in the button's buffer to start the stream. Nothing is preempted. */
    int BUFFER_FULL = 2;
    /** The button is not connected and ready (see {@link Flic2ButtonListener#onReady(Flic2Button, long)}). Nothing was sent. */
    int NOT_READY = -1;
    /** The button doesn't have a mic. Nothing was sent. */
    int NOT_SUPPORTED = -2;

    /**
     * Result of {@link Flic2Button#micStart(long, MicStreamParams, MicStartCallback)}.
     *
     * <p>When the stream actually starts, {@link Flic2ButtonListener#onMicStreamStarted(Flic2Button, MicStream)} is emitted.</p>
     *
     * @param result One of {@link #SUCCESS}, {@link #INVALID_PARAMETERS}, {@link #BUFFER_FULL}, {@link #NOT_READY}, {@link #NOT_SUPPORTED}. Treat any other result code as a generic error.
     */
    void onResult(int result);
}
