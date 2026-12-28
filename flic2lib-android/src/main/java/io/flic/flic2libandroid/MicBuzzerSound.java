package io.flic.flic2libandroid;

import java.util.Arrays;

/**
 * A buzzer sound used by the mic feature (e.g. "buzz on start").
 *
 * <p>A sound consists of up to 30 notes. Each note has a tone, where 0 is C0 and every increment is one halftone
 * ({@link #TONE_SILENCE} = silence), and a duration expressed in the sound's duration unit.</p>
 *
 * <p>Instances are immutable. Equal sounds are merged when sent to the button, so the same sound can be referenced
 * from several rules without wasting packet space.</p>
 */
public final class MicBuzzerSound {
    public static final int DURATION_UNIT_1_MS = 0;
    public static final int DURATION_UNIT_2_MS = 1;
    public static final int DURATION_UNIT_5_MS = 2;
    public static final int DURATION_UNIT_10_MS = 3;
    public static final int DURATION_UNIT_20_MS = 4;
    public static final int DURATION_UNIT_40_MS = 5;
    public static final int DURATION_UNIT_80_MS = 6;
    public static final int DURATION_UNIT_160_MS = 7;

    /** Maximum number of notes in a sound. */
    public static final int MAX_NOTES = 30;

    /** Tone value meaning silence for the note's duration. */
    public static final int TONE_SILENCE = 255;

    private static final int[] DURATION_UNIT_MS = {1, 2, 5, 10, 20, 40, 80, 160};

    /**
     * A note in a {@link MicBuzzerSound}.
     */
    public static final class Note {
        private final int tone;
        private final int duration;

        /**
         * Creates a note.
         *
         * @param tone 0-255, where 0 = C0 and +1 per halftone, {@link #TONE_SILENCE} = silence. See {@link #tone(int, int)}.
         * @param duration 0-255, in units of the sound's duration unit.
         * @throws IllegalArgumentException If a parameter is out of range.
         */
        public Note(int tone, int duration) {
            if (tone < 0 || tone > 255 || duration < 0 || duration > 255) {
                throw new IllegalArgumentException("Tone and duration must be in the range 0-255");
            }
            this.tone = tone;
            this.duration = duration;
        }

        /**
         * Creates a silent note.
         *
         * @param duration 0-255, in units of the sound's duration unit.
         * @return The note.
         */
        public static Note silence(int duration) {
            return new Note(TONE_SILENCE, duration);
        }

        /**
         * Gets the tone.
         *
         * @return 0-255, where 0 = C0 and +1 per halftone, {@link #TONE_SILENCE} = silence.
         */
        public int getTone() {
            return tone;
        }

        /**
         * Gets the duration.
         *
         * @return 0-255, in units of the sound's duration unit.
         */
        public int getDuration() {
            return duration;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Note)) return false;
            Note that = (Note) o;
            return tone == that.tone && duration == that.duration;
        }

        @Override
        public int hashCode() {
            return 31 * tone + duration;
        }

        @Override
        public String toString() {
            return (tone == TONE_SILENCE ? "silence" : "tone " + tone) + " x " + duration;
        }
    }

    private final int durationUnit;
    private final Note[] notes;

    /**
     * Creates a buzzer sound.
     *
     * @param durationUnit One of the {@code DURATION_UNIT_*} constants.
     * @param notes The notes, at most {@link #MAX_NOTES}.
     * @throws IllegalArgumentException If the duration unit is invalid, a note is null, or there are too many notes.
     */
    public MicBuzzerSound(int durationUnit, Note... notes) {
        if (durationUnit < 0 || durationUnit > 7) {
            throw new IllegalArgumentException("Invalid duration unit: " + durationUnit);
        }
        if (notes == null) {
            throw new IllegalArgumentException("notes is null");
        }
        if (notes.length > MAX_NOTES) {
            throw new IllegalArgumentException("Too many notes (" + notes.length + "), max: " + MAX_NOTES);
        }
        for (Note note : notes) {
            if (note == null) {
                throw new IllegalArgumentException("A note is null");
            }
        }
        this.durationUnit = durationUnit;
        this.notes = notes.clone();
    }

    /**
     * Calculates a tone value.
     *
     * @param octave Octave, where 0 is the octave starting with C0 (0-21).
     * @param halftonesAboveC 0 = C, 1 = C#, ..., 9 = A, 11 = B.
     * @return The tone value to use in {@link Note#Note(int, int)}.
     * @throws IllegalArgumentException If {@code halftonesAboveC} is not 0-11, or the result is not a valid tone
     *                                  (0-254, since 255 is {@link #TONE_SILENCE}).
     */
    public static int tone(int octave, int halftonesAboveC) {
        if (halftonesAboveC < 0 || halftonesAboveC > 11) {
            throw new IllegalArgumentException("halftonesAboveC must be 0-11: " + halftonesAboveC);
        }
        int tone = octave * 12 + halftonesAboveC;
        if (octave < 0 || tone >= TONE_SILENCE) {
            throw new IllegalArgumentException("Tone out of range: octave " + octave + ", halftonesAboveC " + halftonesAboveC);
        }
        return tone;
    }

    /**
     * Gets the duration unit.
     *
     * @return One of the {@code DURATION_UNIT_*} constants.
     */
    public int getDurationUnit() {
        return durationUnit;
    }

    /**
     * Gets the duration unit in milliseconds.
     *
     * @return The duration unit in milliseconds.
     */
    public int getDurationUnitMs() {
        return DURATION_UNIT_MS[durationUnit];
    }

    /**
     * Gets the number of notes.
     *
     * @return The number of notes.
     */
    public int getNumNotes() {
        return notes.length;
    }

    /**
     * Gets the notes.
     *
     * @return A copy of the notes.
     */
    public Note[] getNotes() {
        return notes.clone();
    }

    /** Length in bytes of the encoded sound, as written by {@link #write(TxPacket.Writer)}. */
    int encodedLength() {
        return 1 + 2 * notes.length;
    }

    void write(TxPacket.Writer w) {
        w.bits(notes.length, 5);
        w.bits(durationUnit, 3);
        for (Note note : notes) {
            w.b(note.tone);
            w.b(note.duration);
        }
    }

    static MicBuzzerSound read(RxPacket.Reader r) throws RxPacket.UnexpectedEndOfPacketException {
        int numNotes = (int) r.bits(5);
        int durationUnit = (int) r.bits(3);
        if (numNotes > MAX_NOTES) {
            // Malformed packet, drop it like a truncated one
            throw new RxPacket.UnexpectedEndOfPacketException();
        }
        Note[] notes = new Note[numNotes];
        for (int i = 0; i < numNotes; i++) {
            int tone = r.b();
            int duration = r.b();
            notes[i] = new Note(tone, duration);
        }
        return new MicBuzzerSound(durationUnit, notes);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MicBuzzerSound)) return false;
        MicBuzzerSound that = (MicBuzzerSound) o;
        return durationUnit == that.durationUnit && Arrays.equals(notes, that.notes);
    }

    @Override
    public int hashCode() {
        return 31 * durationUnit + Arrays.hashCode(notes);
    }
}
