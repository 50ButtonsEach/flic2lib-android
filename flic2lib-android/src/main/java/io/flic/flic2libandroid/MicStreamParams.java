package io.flic.flic2libandroid;

import java.util.List;

/**
 * Stream parameters for a mic stream.
 *
 * <p>Used directly in {@link Flic2Button#micStart(long, MicStreamParams, MicStartCallback)} and as the base of a
 * {@link MicRule} (which adds start triggers).</p>
 *
 * <p>Triggers are given as masks where bit n corresponds to trigger ID n (see the {@code TRIGGER_*} constants), with
 * separate masks for the big button and the small button. Use {@link #mask(int...)} to build one. The big and small
 * buttons are the two buttons of a Flic Duo. In {@link MicStream}, the big button is reported as button 0 and the
 * small button as button 1.</p>
 *
 * <p>Each trigger belongs to a detection mode (e.g. click or hold, single or double click). A mode decides how a press
 * is classified, and so when its triggers fire: modes that must tell more actions apart have to wait longer before
 * they can decide. Pick the mode with the fewest actions you need, to start or stop with the least delay. Triggers
 * from different modes can be combined, for example a start trigger from one mode and a stop trigger from
 * another.</p>
 *
 * <p>Examples: push-to-talk starts on {@link #TRIGGER_DOWN} and stops on {@link #TRIGGER_UP}. A toggled memo starts
 * and stops on {@link #TRIGGER_CLICK_FOR_CLICK_OR_HOLD}. Hold-to-talk starts on {@link #TRIGGER_HOLD_FOR_CLICK_OR_HOLD}
 * and stops on {@link #TRIGGER_UP}.</p>
 */
public class MicStreamParams {
    // Trigger IDs

    /** Fires as soon as the button is pressed. */
    public static final int TRIGGER_DOWN = 0;

    /** Fires as soon as the button is released. */
    public static final int TRIGGER_UP = 1;

    /** Fires on release, if the button was released within 1 second. Does not wait to rule out a double click. */
    public static final int TRIGGER_CLICK_FOR_CLICK_OR_HOLD = 2;

    /** Fires while the button is still pressed, once it has been held for 1 second. */
    public static final int TRIGGER_HOLD_FOR_CLICK_OR_HOLD = 3;

    /**
     * Fires when a press is not followed by a second press within 0.5 seconds of the first: 0.5 seconds after the
     * press, or at release if that is later. A long press also counts as a single click.
     */
    public static final int TRIGGER_SINGLE_CLICK_FOR_SINGLE_OR_DOUBLE_CLICK = 4;

    /** Fires at the second release, when the two presses started less than 0.5 seconds apart. */
    public static final int TRIGGER_DOUBLE_CLICK_FOR_SINGLE_OR_DOUBLE_CLICK = 5;

    /**
     * Like {@link #TRIGGER_SINGLE_CLICK_FOR_SINGLE_OR_DOUBLE_CLICK}, except that a press held for 1 second is a hold,
     * not a single click.
     */
    public static final int TRIGGER_SINGLE_CLICK_FOR_SINGLE_OR_DOUBLE_CLICK_OR_HOLD = 6;

    /**
     * Fires at the second release, when the two presses started less than 0.5 seconds apart, even if the second
     * press was held for 1 second.
     */
    public static final int TRIGGER_DOUBLE_CLICK_FOR_SINGLE_OR_DOUBLE_CLICK_OR_HOLD = 7;

    /**
     * Fires while the button is still pressed, once it has been held for 1 second, unless the press is the second
     * press of a double click.
     */
    public static final int TRIGGER_HOLD_FOR_SINGLE_OR_DOUBLE_CLICK_OR_HOLD = 8;

    /** Fires when the button's gesture recognition detects a swipe to the left. */
    public static final int TRIGGER_SWIPE_LEFT = 9;

    /** Fires when the button's gesture recognition detects a swipe to the right. */
    public static final int TRIGGER_SWIPE_RIGHT = 10;

    /** Fires when the button's gesture recognition detects a swipe up. */
    public static final int TRIGGER_SWIPE_UP = 11;

    /** Fires when the button's gesture recognition detects a swipe down. */
    public static final int TRIGGER_SWIPE_DOWN = 12;

    /** Timeout value (in seconds) meaning infinite, for the mic-off timeout and buffer retention timeout. */
    public static final int TIMEOUT_INFINITE = -1;

    /** The largest finite timeout (44 weeks), in seconds, for the mic-off timeout and buffer retention timeout. */
    public static final int MAX_FINITE_TIMEOUT_SECONDS = 44 * 7 * 24 * 3600;

    // Encoded (8-bit) timeout value meaning infinite
    private static final int ENCODED_TIMEOUT_INFINITE = 255;

    /** Minimum bitrate, in kbit/s. */
    public static final int MIN_BITRATE_KBPS = 6;
    /** Maximum bitrate, in kbit/s. */
    public static final int MAX_BITRATE_KBPS = 32;

    static final int NO_BUZZER_SOUND = 15;

    /**
     * Stop triggers for the big button, as a mask (see {@link #mask(int...)}). If neither button has stop triggers, no
     * trigger stops the stream, but it can still be stopped by the app, by {@link #maxDuration}, by preemption, etc.
     * Using the same trigger as the start trigger gives a toggle.
     */
    public int bigButtonStopTriggers;
    /** Stop triggers for the small button, as a mask (see {@link #mask(int...)}). See {@link #bigButtonStopTriggers}. */
    public int smallButtonStopTriggers;
    /** Bitrate in kbit/s (6-32) used while online (see {@link Flic2Button#micConfigure}). */
    public int bitrateOnlineKbps = 16;
    /** Bitrate in kbit/s (6-32) used while offline (see {@link Flic2Button#micConfigure}). */
    public int bitrateOfflineKbps = 16;
    /** Max queue length in 100 ms units (0-2047), 0 = whole buffer. */
    public int maxQueueLength;
    /** Max duration in 100 ms units (0-65535), 0 = no limit. */
    public int maxDuration;
    /**
     * Behaviour when the global buffer is full. {@code false} = drop the oldest frames, {@code true} = stop the
     * stream (end reason buffer full), or fail to start if the buffer can't hold a minimal stream.
     * Reaching {@link #maxQueueLength} always drops this stream's own oldest frames.
     */
    public boolean overflowStop;
    /** Encode at 6 kbit/s when the buffered audio exceeds about 25% of the global buffer. */
    public boolean adaptiveBitrate;
    /** Send frames as soon as one is ready, rather than accumulating a few frames first. */
    public boolean lowLatency;
    /**
     * A start attempted while offline (see {@link Flic2Button#micConfigure}) always fails. {@link #buzzOnOfflineStart} still plays if set.
     * Unused for host-started streams, but reported back in {@link MicStream#getParams()}.
     */
    public boolean failOfflineStart;
    /**
     * Played when a start is attempted while offline (see {@link Flic2Button#micConfigure}), whether or not the stream starts (except when it
     * fails due to a trigger conflict, see {@link #triggerConflictPreempt}). When set, {@link #buzzOnStart} is not used for offline starts.
     * Unused for host-started streams, but reported back in {@link MicStream#hasBuzzOnOfflineStart()}. {@code null} = disabled.
     */
    public MicBuzzerSound buzzOnOfflineStart;
    /** Played when the start trigger is confirmed and the stream starts. {@code null} = disabled. */
    public MicBuzzerSound buzzOnStart;
    /** Played when the whole stream has been delivered and acked. {@code null} = disabled. */
    public MicBuzzerSound buzzOnDelivery;
    /** Played when the global buffer becomes full (overflow drop oldest), or when the stream stops or fails to start because of it (overflow stop). {@code null} = disabled. */
    public MicBuzzerSound buzzOnBufferFull;
    // Encoded (8-bit) timeouts, see setMicOffTimeoutSeconds and setBufferRetentionTimeoutSeconds
    private int micOffTimeout = ENCODED_TIMEOUT_INFINITE;
    private int bufferRetentionTimeout = ENCODED_TIMEOUT_INFINITE;
    /** {@code true} = preempt an ongoing stream when this rule's start trigger fires, {@code false} = fail. */
    public boolean triggerConflictPreempt;

    public MicStreamParams() {
    }

    /**
     * Builds a 14-bit trigger mask.
     *
     * @param triggers Trigger IDs ({@code TRIGGER_*} constants).
     * @return The mask.
     * @throws IllegalArgumentException If a trigger ID is not one of the {@code TRIGGER_*} constants.
     */
    public static int mask(int... triggers) {
        int m = 0;
        for (int t : triggers) {
            if (t < TRIGGER_DOWN || t > TRIGGER_SWIPE_DOWN) {
                throw new IllegalArgumentException("Invalid trigger id " + t);
            }
            m |= 1 << t;
        }
        return m;
    }

    /**
     * Sets the mic-off timeout: the time after a disconnect before the mic automatically stops (end reason
     * {@link MicStream#END_REASON_MIC_OFF_TIMEOUT}).
     *
     * <p>The timer starts at every disconnect of a logical connection that had the mic attached. If the recording
     * was started offline, the timer also starts immediately at record start, unless the timeout is 0
     * (immediately).</p>
     *
     * <p>The button can only represent certain values, so the timeout is rounded up to the nearest representable
     * value (see {@link #setBufferRetentionTimeoutSeconds(int)} for the representable values). Use
     * {@link #getMicOffTimeoutSeconds()} to get the value that will actually be used.</p>
     *
     * <p>Default: {@link #TIMEOUT_INFINITE}.</p>
     *
     * @param seconds Timeout in seconds, or {@link #TIMEOUT_INFINITE}.
     * @throws IllegalArgumentException If {@code seconds} is negative and not {@link #TIMEOUT_INFINITE}, or larger
     *                                  than {@link #MAX_FINITE_TIMEOUT_SECONDS}.
     */
    public void setMicOffTimeoutSeconds(int seconds) {
        micOffTimeout = encodeTimeout(seconds);
    }

    /**
     * Gets the mic-off timeout.
     *
     * @return Timeout in seconds, after rounding up to a representable value, or {@link #TIMEOUT_INFINITE}.
     */
    public int getMicOffTimeoutSeconds() {
        return decodeTimeoutSeconds(micOffTimeout);
    }

    /**
     * Sets the buffer retention timeout: the time an undelivered recording is kept before it is discarded. The timer
     * starts at the same time as for the mic-off timeout (see {@link #setMicOffTimeoutSeconds(int)}). It only runs while
     * the mic is detached: when an app attaches the mic again, the timer is stopped and cleared.
     *
     * <p>The button can only represent certain values, so the timeout is rounded up to the nearest representable
     * value. Use {@link #getBufferRetentionTimeoutSeconds()} to get the value that will actually be used. The representable
     * values are:</p>
     * <ul>
     *     <li>0-120 seconds, in 1 second steps (0 = immediately)</li>
     *     <li>3-60 minutes, in 1 minute steps</li>
     *     <li>62-120 minutes, in 2 minute steps</li>
     *     <li>3-24 hours, in 1 hour steps</li>
     *     <li>2-14 days, in 1 day steps</li>
     *     <li>4-44 weeks, in 4 week steps (44 weeks = {@link #MAX_FINITE_TIMEOUT_SECONDS})</li>
     *     <li>infinite ({@link #TIMEOUT_INFINITE})</li>
     * </ul>
     *
     * <p>Default: {@link #TIMEOUT_INFINITE}.</p>
     *
     * @param seconds Timeout in seconds, or {@link #TIMEOUT_INFINITE}.
     * @throws IllegalArgumentException If {@code seconds} is negative and not {@link #TIMEOUT_INFINITE}, or larger
     *                                  than {@link #MAX_FINITE_TIMEOUT_SECONDS}.
     */
    public void setBufferRetentionTimeoutSeconds(int seconds) {
        bufferRetentionTimeout = encodeTimeout(seconds);
    }

    /**
     * Gets the buffer retention timeout.
     *
     * @return Timeout in seconds, after rounding up to a representable value, or {@link #TIMEOUT_INFINITE}.
     */
    public int getBufferRetentionTimeoutSeconds() {
        return decodeTimeoutSeconds(bufferRetentionTimeout);
    }

    /**
     * Encodes a timeout in seconds into the 8-bit representation, rounding up to the nearest representable value.
     */
    static int encodeTimeout(int seconds) {
        if (seconds == TIMEOUT_INFINITE) {
            return ENCODED_TIMEOUT_INFINITE;
        }
        if (seconds < 0 || seconds > MAX_FINITE_TIMEOUT_SECONDS) {
            throw new IllegalArgumentException("Invalid timeout: " + seconds + " s, must be 0-" + MAX_FINITE_TIMEOUT_SECONDS + " or TIMEOUT_INFINITE");
        }
        // Decoded values are increasing, so the first one that is long enough is the smallest such value.
        // Always found, since the largest finite value is MAX_FINITE_TIMEOUT_SECONDS.
        int v = 0;
        while (decodeTimeoutSeconds(v) < seconds) {
            v++;
        }
        return v;
    }

    /** Decodes an 8-bit timeout value into seconds, or {@link #TIMEOUT_INFINITE}. */
    static int decodeTimeoutSeconds(int v) {
        if (v <= 120) return v;                                        // 0 = immediately, 1-120 seconds
        if (v <= 178) return (v - 118) * 60;                           // 3-60 minutes
        if (v <= 208) return (62 + (v - 179) * 2) * 60;                // 62-120 minutes, 2 minute steps
        if (v <= 230) return (v - 206) * 3600;                         // 3-24 hours
        if (v <= 243) return (v - 229) * 86400;                        // 2-14 days
        if (v <= 254) return (4 + (v - 244) * 4) * 7 * 86400;          // 4-44 weeks, 4 week steps (max 26611200 s)
        return TIMEOUT_INFINITE;                                       // infinite
    }

    void validate() {
        checkRange("bigButtonStopTriggers", bigButtonStopTriggers, 0, 0x3fff);
        checkRange("smallButtonStopTriggers", smallButtonStopTriggers, 0, 0x3fff);
        checkRange("bitrateOnlineKbps", bitrateOnlineKbps, MIN_BITRATE_KBPS, MAX_BITRATE_KBPS);
        checkRange("bitrateOfflineKbps", bitrateOfflineKbps, MIN_BITRATE_KBPS, MAX_BITRATE_KBPS);
        checkRange("maxQueueLength", maxQueueLength, 0, 2047);
        checkRange("maxDuration", maxDuration, 0, 65535);
    }

    static void checkRange(String name, int value, int min, int max) {
        if (value < min || value > max) {
            throw new IllegalArgumentException(name + " out of range (" + value + "), must be " + min + "-" + max);
        }
    }

    /** Adds the buzzer sounds referenced by these params to the table, if not already present. */
    void collectSounds(List<MicBuzzerSound> table) {
        for (MicBuzzerSound s : new MicBuzzerSound[]{buzzOnOfflineStart, buzzOnStart, buzzOnDelivery, buzzOnBufferFull}) {
            if (s != null && !table.contains(s)) {
                table.add(s);
            }
        }
    }

    private static int soundIndex(MicBuzzerSound s, List<MicBuzzerSound> table) {
        return s == null ? NO_BUZZER_SOUND : table.indexOf(s);
    }

    private static MicBuzzerSound soundAt(int index, List<MicBuzzerSound> table) {
        return index < table.size() ? table.get(index) : null;
    }

    /** Writes all fields after the start masks, without padding. 102 bits. */
    void writeParamsBits(TxPacket.Writer w, List<MicBuzzerSound> table) {
        w.bits(bigButtonStopTriggers, 14);
        w.bits(smallButtonStopTriggers, 14);
        w.bits(bitrateOnlineKbps - 1, 5);
        w.bits(bitrateOfflineKbps - 1, 5);
        w.bits(maxQueueLength, 11);
        w.bits(maxDuration, 16);
        w.bitBool(overflowStop);
        w.bitBool(adaptiveBitrate);
        w.bitBool(lowLatency);
        w.bitBool(failOfflineStart);
        w.bits(soundIndex(buzzOnOfflineStart, table), 4);
        w.bits(soundIndex(buzzOnStart, table), 4);
        w.bits(soundIndex(buzzOnDelivery, table), 4);
        w.bits(soundIndex(buzzOnBufferFull, table), 4);
        w.bits(micOffTimeout, 8);
        w.bits(bufferRetentionTimeout, 8);
        w.bitBool(triggerConflictPreempt);
    }

    /** Writes a MicStreamParams struct (13 bytes). */
    void write(TxPacket.Writer w, List<MicBuzzerSound> table) {
        writeParamsBits(w, table);
        w.bitsPadding(2);
    }

    /**
     * Reads all fields after the start masks, without padding.
     *
     * @return Buzzer sound indices, to be resolved once the sound table has been read.
     */
    int[] readParamsBits(RxPacket.Reader r) throws RxPacket.UnexpectedEndOfPacketException {
        bigButtonStopTriggers = (int) r.bits(14);
        smallButtonStopTriggers = (int) r.bits(14);
        bitrateOnlineKbps = (int) r.bits(5) + 1;
        bitrateOfflineKbps = (int) r.bits(5) + 1;
        maxQueueLength = (int) r.bits(11);
        maxDuration = (int) r.bits(16);
        overflowStop = r.bitBool();
        adaptiveBitrate = r.bitBool();
        lowLatency = r.bitBool();
        failOfflineStart = r.bitBool();
        int[] soundIndices = new int[]{(int) r.bits(4), (int) r.bits(4), (int) r.bits(4), (int) r.bits(4)};
        micOffTimeout = (int) r.bits(8);
        bufferRetentionTimeout = (int) r.bits(8);
        triggerConflictPreempt = r.bitBool();
        return soundIndices;
    }

    void resolveSounds(int[] soundIndices, List<MicBuzzerSound> table) {
        buzzOnOfflineStart = soundAt(soundIndices[0], table);
        buzzOnStart = soundAt(soundIndices[1], table);
        buzzOnDelivery = soundAt(soundIndices[2], table);
        buzzOnBufferFull = soundAt(soundIndices[3], table);
    }

    /**
     * Reads a MicStreamParamsSummary (12 bytes), where each buzz field is reduced to one bit.
     *
     * @return Whether a buzzer sound is set for: offline start, start, delivery, buffer full.
     */
    boolean[] readSummary(RxPacket.Reader r) throws RxPacket.UnexpectedEndOfPacketException {
        bigButtonStopTriggers = (int) r.bits(14);
        smallButtonStopTriggers = (int) r.bits(14);
        bitrateOnlineKbps = (int) r.bits(5) + 1;
        bitrateOfflineKbps = (int) r.bits(5) + 1;
        maxQueueLength = (int) r.bits(11);
        maxDuration = (int) r.bits(16);
        overflowStop = r.bitBool();
        adaptiveBitrate = r.bitBool();
        lowLatency = r.bitBool();
        failOfflineStart = r.bitBool();
        boolean[] hasSounds = new boolean[]{r.bitBool(), r.bitBool(), r.bitBool(), r.bitBool()};
        micOffTimeout = (int) r.bits(8);
        bufferRetentionTimeout = (int) r.bits(8);
        triggerConflictPreempt = r.bitBool();
        r.bitsPadding(6);
        return hasSounds;
    }

    @Override
    public String toString() {
        return "stop=" + Integer.toHexString(bigButtonStopTriggers) + "/" + Integer.toHexString(smallButtonStopTriggers) +
                ", bitrate=" + bitrateOnlineKbps + "/" + bitrateOfflineKbps +
                ", maxQueue=" + maxQueueLength + ", maxDuration=" + maxDuration +
                ", overflowStop=" + overflowStop + ", failOffline=" + failOfflineStart + ", adaptive=" + adaptiveBitrate + ", lowLatency=" + lowLatency +
                ", micOff=" + getMicOffTimeoutSeconds() + "s, retention=" + getBufferRetentionTimeoutSeconds() + "s, preempt=" + triggerConflictPreempt;
    }
}
