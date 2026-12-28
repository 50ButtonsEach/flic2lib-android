package io.flic.flic2libandroid;

/**
 * A mic stream, as announced by {@link Flic2ButtonListener#onMicStreamStarted(Flic2Button, MicStream)}.
 *
 * <p>A new object is created each time the button announces the stream, so the same stream (e.g. one that was not
 * fully delivered before a disconnect) can be represented by several objects over time. Use
 * {@link #getDeviceDefinedId()} to recognize it.</p>
 *
 * <p>Positions and lengths are in 2.5 ms units (120 samples at 48 kHz). See {@link #SAMPLES_PER_UNIT}.</p>
 *
 * <p>The library automatically acknowledges received audio (about every 500 ms, and at stream end).
 * Opus decoding is left to the application.</p>
 *
 * <p>The object is updated by the library as data arrives and when the stream ends, on the same thread as the
 * {@link Flic2ButtonListener} callbacks are called on. Only read it from that thread.</p>
 */
public class MicStream {
    /** Number of 48 kHz samples per 2.5 ms position unit. */
    public static final int SAMPLES_PER_UNIT = 120;

    /**
     * A stop trigger fired (see {@link MicStreamParams#bigButtonStopTriggers}). The trigger and button are available in
     * {@link #getStopTriggerId()} and {@link #getStopButton()}.
     */
    public static final int END_REASON_STOP_TRIGGER = 0;
    /**
     * Stopped by this or any other app, with {@link Flic2Button#micStopByHostDefinedId} or
     * {@link Flic2Button#micStopByDeviceDefinedId}.
     */
    public static final int END_REASON_HOST_STOP = 1;
    /** {@link MicStreamParams#maxDuration} was reached. */
    public static final int END_REASON_MAX_DURATION = 2;
    /** Preempted by a stream started by this or any other app with {@link Flic2Button#micStart}. */
    public static final int END_REASON_PREEMPTED_BY_HOST = 3;
    /** Global buffer full and {@link MicStreamParams#overflowStop} set. */
    public static final int END_REASON_BUFFER_FULL = 4;
    /**
     * Another rule's start trigger fired with {@link MicStreamParams#triggerConflictPreempt} set. The trigger and button
     * are available in {@link #getStopTriggerId()} and {@link #getStopButton()}.
     */
    public static final int END_REASON_PREEMPTED_BY_TRIGGER = 5;
    /** The mic-off timeout expired (see {@link MicStreamParams#setMicOffTimeoutSeconds(int)}). */
    public static final int END_REASON_MIC_OFF_TIMEOUT = 6;

    // From MicStreamStarted
    int shortId;
    long hostId;
    long deviceId;
    long triggerTimestamp;
    boolean originHost;
    int button;
    int triggerId;
    boolean recordedOffline;
    boolean startedBeforeAttach;
    long recordedSoFar;
    boolean recordingCompleted;
    int preSkip;
    MicStreamParams params;
    boolean[] hasBuzzerSound;

    // Delivery progress
    long receivedSoFar;
    boolean ackDirty;

    // From MicStreamEnded
    boolean ended;
    long stopTimestamp;
    long totalLength;
    int endReason;
    int stopTriggerId;
    int stopButton;

    MicStream() {
    }

    /**
     * Short ID (13 bits), assigned by counting the announced streams on the current logical connection. Only unique
     * within the connection, e.g. useful for logging.
     */
    public int getShortId() {
        return shortId;
    }

    /**
     * The ID chosen by the app in {@link Flic2Button#micStart}. Only valid if {@link #isOriginHost()}.
     */
    public long getHostDefinedId() {
        return hostId;
    }

    /**
     * The ID chosen by the button. A stream announced again (e.g. after a reconnect) has the same value, so it can be
     * matched with one partly received earlier. Also used to stop the stream with
     * {@link Flic2Button#micStopByDeviceDefinedId}.
     */
    public long getDeviceDefinedId() {
        return deviceId;
    }

    /**
     * When the start trigger was confirmed (or the button handled the {@link Flic2Button#micStart} request), in ms since
     * the button booted (same clock as button events).
     */
    public long getTriggerTimestamp() {
        return triggerTimestamp;
    }

    /** {@code true} if started by an app with {@link Flic2Button#micStart}, {@code false} if started by a button trigger. */
    public boolean isOriginHost() {
        return originHost;
    }

    /** Button (0 = big, 1 = small) whose trigger started the stream. Only valid if not {@link #isOriginHost()}. */
    public int getButton() {
        return button;
    }

    /** Trigger ID that started the stream. Only valid if not {@link #isOriginHost()}. */
    public int getTriggerId() {
        return triggerId;
    }

    /** The stream was started while offline (see {@link Flic2Button#micConfigure}), using the offline rules. */
    public boolean isRecordedOffline() {
        return recordedOffline;
    }

    /** The recording started before the current logical connection attached the mic. */
    public boolean isStartedBeforeAttach() {
        return startedBeforeAttach;
    }

    /** Length (2.5 ms units, dropped audio included) that had been recorded when the button announced the stream. */
    public long getRecordedSoFar() {
        return recordedSoFar;
    }

    /** The recording had already ended when the button announced the stream. */
    public boolean isRecordingCompleted() {
        return recordingCompleted;
    }

    /** Opus pre-skip in samples at 48 kHz. Discard this many output samples when decoding from the start of the stream. */
    public int getPreSkip() {
        return preSkip;
    }

    /** Stream parameters in effect. Buzzer sound fields are always {@code null}, use {@link #hasBuzzOnStart()} etc. */
    public MicStreamParams getParams() {
        return params;
    }

    /** Whether {@link MicStreamParams#buzzOnOfflineStart} is set for the stream. */
    public boolean hasBuzzOnOfflineStart() {
        return hasBuzzerSound[0];
    }

    /** Whether {@link MicStreamParams#buzzOnStart} is set for the stream. */
    public boolean hasBuzzOnStart() {
        return hasBuzzerSound[1];
    }

    /** Whether {@link MicStreamParams#buzzOnDelivery} is set for the stream. */
    public boolean hasBuzzOnDelivery() {
        return hasBuzzerSound[2];
    }

    /** Whether {@link MicStreamParams#buzzOnBufferFull} is set for the stream. */
    public boolean hasBuzzOnBufferFull() {
        return hasBuzzerSound[3];
    }

    /** Position (2.5 ms units) up to which audio has been received on this connection, dropped audio included. */
    public long getReceivedSoFar() {
        return receivedSoFar;
    }

    /** Whether the stream has ended (already {@code true} when {@link Flic2ButtonListener#onMicStreamEnded(Flic2Button, MicStream)} is emitted). */
    public boolean isEnded() {
        return ended;
    }

    /** When the stream ended, in ms since the button booted. Only valid if {@link #isEnded()}. */
    public long getStopTimestamp() {
        return stopTimestamp;
    }

    /** Total length recorded (2.5 ms units), dropped audio included. Only valid if {@link #isEnded()}. */
    public long getTotalLength() {
        return totalLength;
    }

    /** One of the {@code END_REASON_*} constants. Only valid if {@link #isEnded()}. */
    public int getEndReason() {
        return endReason;
    }

    /** Stopping or preempting trigger. Only valid for {@link #END_REASON_STOP_TRIGGER} and {@link #END_REASON_PREEMPTED_BY_TRIGGER}. */
    public int getStopTriggerId() {
        return stopTriggerId;
    }

    /** Button (0 = big, 1 = small) of the stopping or preempting trigger. Only valid for {@link #END_REASON_STOP_TRIGGER} and {@link #END_REASON_PREEMPTED_BY_TRIGGER}. */
    public int getStopButton() {
        return stopButton;
    }

    /**
     * Calculates the duration of an Opus packet (RFC 6716 section 3) from its TOC byte and frame count.
     *
     * @param packet The Opus packet.
     * @return Duration in 2.5 ms units, or -1 if the packet is malformed.
     */
    public static int opusPacketDuration(byte[] packet) {
        if (packet.length < 1) {
            return -1;
        }
        int toc = packet[0] & 0xff;
        int config = toc >> 3;
        int frameUnits;
        if (config < 12) {
            // SILK-only: 10, 20, 40, 60 ms
            frameUnits = new int[]{4, 8, 16, 24}[config & 3];
        } else if (config < 16) {
            // Hybrid: 10, 20 ms
            frameUnits = (config & 1) == 0 ? 4 : 8;
        } else {
            // CELT-only: 2.5, 5, 10, 20 ms
            frameUnits = 1 << (config & 3);
        }
        int numFrames;
        switch (toc & 3) {
            case 0:
                numFrames = 1;
                break;
            case 1:
            case 2:
                numFrames = 2;
                break;
            default:
                if (packet.length < 2) {
                    return -1;
                }
                numFrames = packet[1] & 0x3f;
                break;
        }
        int duration = numFrames * frameUnits;
        if (duration > 48) {
            // More than 120 ms is not allowed
            return -1;
        }
        return duration;
    }

    @Override
    public String toString() {
        return "MicStream{shortId=" + shortId + ", deviceId=" + Long.toHexString(deviceId) +
                (originHost ? ", host, hostId=" + Long.toHexString(hostId) : ", button=" + button + ", trigger=" + triggerId) +
                ", offline=" + recordedOffline + ", beforeAttach=" + startedBeforeAttach +
                ", recordedSoFar=" + recordedSoFar + ", completed=" + recordingCompleted + ", preSkip=" + preSkip +
                (ended ? ", ended reason=" + endReason + ", totalLength=" + totalLength : "") + "}";
    }
}
