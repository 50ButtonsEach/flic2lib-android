package io.flic.flic2libandroid;

import java.util.List;

/**
 * A mic rule (config entry), used in {@link Flic2Button#micConfigure}.
 *
 * <p>A rule consists of start triggers plus the stream parameters. For a particular button, a start trigger may not be
 * set in more than one rule within the same rule map (online or offline).</p>
 */
public class MicRule extends MicStreamParams {
    /** Start triggers for the big button, as a mask (see {@link #mask(int...)}). */
    public int bigButtonStartTriggers;
    /** Start triggers for the small button, as a mask (see {@link #mask(int...)}). */
    public int smallButtonStartTriggers;

    public MicRule() {
    }

    @Override
    void validate() {
        super.validate();
        checkRange("bigButtonStartTriggers", bigButtonStartTriggers, 0, 0x3fff);
        checkRange("smallButtonStartTriggers", smallButtonStartTriggers, 0, 0x3fff);
    }

    /** Writes a MicRule struct (17 bytes). */
    @Override
    void write(TxPacket.Writer w, List<MicBuzzerSound> table) {
        w.bits(bigButtonStartTriggers, 14);
        w.bits(smallButtonStartTriggers, 14);
        writeParamsBits(w, table);
        w.bitsPadding(6);
    }

    /**
     * Reads a MicRule struct (17 bytes).
     *
     * @return Buzzer sound indices, to be resolved with {@link #resolveSounds(int[], List)}.
     */
    int[] read(RxPacket.Reader r) throws RxPacket.UnexpectedEndOfPacketException {
        bigButtonStartTriggers = (int) r.bits(14);
        smallButtonStartTriggers = (int) r.bits(14);
        int[] soundIndices = readParamsBits(r);
        r.bitsPadding(6);
        return soundIndices;
    }

    @Override
    public String toString() {
        return "start=" + Integer.toHexString(bigButtonStartTriggers) + "/" + Integer.toHexString(smallButtonStartTriggers) + ", " + super.toString();
    }
}
