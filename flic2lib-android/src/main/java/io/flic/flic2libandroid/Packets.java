package io.flic.flic2libandroid;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

abstract class TxPacket {
    /** Max length of a packet the button accepts, including opcode and signature. */
    static final int MAX_PACKET_LENGTH = 128;
    /** Length of the Chaskey signature appended to signed packets. */
    static final int SIGNATURE_LENGTH = 5;

    public static final int FULL_VERIFY_REQUEST_1 = 0;
    public static final int FULL_VERIFY_REQUEST_2_WITH_APP_TOKEN = 1;
    public static final int FULL_VERIFY_REQUEST_2_WITHOUT_APP_TOKEN = 2;
    public static final int FULL_VERIFY_ABORT_IND = 3;
    public static final int TEST_IF_REALLY_UNPAIRED_REQUEST = 4;
    public static final int QUICK_VERIFY_REQUEST = 5;
    public static final int FORCE_BT_DISCONNECT_IND = 6;
    public static final int BLE_SECURITY_REQUEST_IND = 7;
    public static final int GET_FIRMWARE_VERSION_REQUEST = 8;

    public static final int DISCONNECT_VERIFIED_LINK_IND = 9;
    public static final int SET_NAME_REQUEST = 10;
    public static final int GET_NAME_REQUEST = 11;
    public static final int SET_CONNECTION_PARAMETERS_IND = 12;
    public static final int START_API_TIMER_IND = 13;
    public static final int PING_RESPONSE = 14;
    public static final int INIT_BUTTON_EVENTS_REQUEST = 15;
    public static final int ACK_BUTTON_EVENTS_IND = 16;
    public static final int START_FIRMWARE_UPDATE_REQUEST = 17;
    public static final int FIRMWARE_UPDATE_DATA_IND = 18;
    public static final int SET_AUTO_DISCONNECT_TIME_IND = 19;
    public static final int GET_BATTERY_LEVEL_REQUEST = 20;

    public static final int INIT_BUTTON_EVENTS_LIGHT_REQUEST = 23;
    public static final int SET_ADV_PARAMETERS_REQUEST = 27;
    public static final int SET_HID_MIDI_CONFIG_DATA_IND = 28;
    public static final int SET_HID_MIDI_CONFIG_APPLY_REQUEST = 29;
    public static final int GET_HID_MIDI_CONFIG_REQUEST = 30;
    public static final int EXECUTE_LED_PATTERN_IND = 32;
    public static final int ABORT_LED_PATTERN_IND = 33;

    public static final int INIT_BUTTON_EVENTS_DUO_REQUEST = 34;
    public static final int INIT_BUTTON_EVENTS_DUO_LIGHT_REQUEST = 35;
    public static final int ACK_BUTTON_EVENTS_DUO_IND = 36;
    public static final int ENABLE_PUSH_TWIST_IND = 37;
    public static final int START_FIRMWARE_UPDATE_DUO_REQUEST = 38;
    public static final int FIRMWARE_UPDATE_DATA_DUO_IND = 39;

    public static final int CONFIGURE_ACCELEROMETER_STREAMING_REQUEST = 41;
    public static final int DISABLE_ACCELEROMETER_STREAMING_REQUEST = 42;
    public static final int PLAY_BUZZER_SOUND_REQUEST = 43;
    public static final int CONFIGURE_FALL_DETECTION_REQUEST = 44;
    public static final int CANCEL_FALL_DETECTION_REQUEST = 45;
    public static final int MIC_CONFIGURE_REQUEST = 46;
    public static final int MIC_START_REQUEST = 47;
    public static final int MIC_STOP_REQUEST = 48;
    public static final int MIC_ACK_IND = 49;
    public static final int MIC_DISCARD_REQUEST = 50;
    public static final int GET_MIC_OFFLINE_CONFIG_REQUEST = 51;


    protected abstract void write(Writer w);

    protected static class Writer {
        private byte[] buf;
        private int pos;
        private int bitpos;

        public Writer() {
            buf = new byte[256];
            pos = 1;
        }
        public void opcode(int opcode) {
            buf[0] = (byte)opcode;
        }
        public void bool(boolean b) {
            buf[pos++] = b ? (byte)1 : (byte)0;
        }
        public void b(int b) {
            buf[pos++] = (byte)b;
        }
        public void bits(long value, int width) {
            value &= (1L << width) - 1;
            while (width > 8) {
                bits(value, 8);
                value >>>= 8;
                width -= 8;
            }
            if (width == 0) {
                return;
            }
            if (bitpos == 0) {
                buf[pos++] = (byte)value;
                bitpos += width;
            } else {
                buf[pos - 1] |= value << bitpos;
                if (bitpos + width > 8) {
                    buf[pos++] = (byte)(value >>> (8 - bitpos));
                    bitpos = bitpos + width - 8;
                } else {
                    bitpos += width;
                }
            }
            if (bitpos == 8) {
                bitpos = 0;
            }
        }
        public void bitsPadding(int width) {
            bits(0, width);
        }
        public void bitBool(boolean b) {
            bits(b ? 1 : 0, 1);
        }
        public void s(int s) {
            buf[pos++] = (byte)s;
            buf[pos++] = (byte)(s >> 8);
        }
        public void i(int i) {
            buf[pos++] = (byte)i;
            buf[pos++] = (byte)(i >> 8);
            buf[pos++] = (byte)(i >> 16);
            buf[pos++] = (byte)(i >> 24);
        }
        public void l(long l) {
            i((int)l);
            i((int)(l >> 32));
        }
        public void ba(byte[] ba) {
            System.arraycopy(ba, 0, buf, pos, ba.length);
            pos += ba.length;
        }
        public void str(String str) {
            ba(str.getBytes(StandardCharsets.UTF_8));
        }
        public byte[] toBytes() {
            return Arrays.copyOf(buf, pos);
        }
    }

    static int encodedLength(List<MicBuzzerSound> sounds) {
        int length = 0;
        for (MicBuzzerSound sound : sounds) {
            length += sound.encodedLength();
        }
        return length;
    }

    /**
     * Checks that a signed packet with the given length (excluding signature) fits in a packet.
     *
     * @param length Length including opcode, excluding signature.
     * @param fixedLength Length of the fixed part (including opcode), for the error message.
     * @param contents Description of the variable part, for the error message.
     */
    static void checkSignedPacketLength(int length, int fixedLength, String contents) {
        if (length + SIGNATURE_LENGTH > MAX_PACKET_LENGTH) {
            throw new IllegalArgumentException("Request too large (" + (length + SIGNATURE_LENGTH) + " bytes, max: " + MAX_PACKET_LENGTH +
                    "). " + contents + " may take at most " + (MAX_PACKET_LENGTH - SIGNATURE_LENGTH - fixedLength) + " bytes in total.");
        }
    }

    public byte[] getBytes() {
        Writer w = new Writer();
        write(w);
        return w.toBytes();
    }

    static class FullVerifyRequest1 extends TxPacket {
        int tmpId;

        FullVerifyRequest1(int tmpId) {
            this.tmpId = tmpId;
        }

        @Override
        protected void write(Writer w) {
            w.opcode(FULL_VERIFY_REQUEST_1);
            w.i(tmpId);
        }
    }

    static class FullVerifyRequest2Base extends TxPacket {
        byte[] ecdhPublicKey;
        byte[] randomBytes;
        int signatureVariant;
        int encryptionVariant;
        boolean mustValidateAppToken;
        boolean supportsDuo;
        byte[] verifier;

        @Override
        protected void write(Writer w) {
            w.ba(ecdhPublicKey);
            w.ba(randomBytes);
            w.bits(signatureVariant, 3);
            w.bits(encryptionVariant, 3);
            w.bitBool(mustValidateAppToken);
            w.bitBool(supportsDuo);
        }
    }

    static class FullVerifyRequest2WithoutAppToken extends FullVerifyRequest2Base {
        @Override
        protected void write(Writer w) {
            w.opcode(FULL_VERIFY_REQUEST_2_WITHOUT_APP_TOKEN);
            super.write(w);
            w.ba(verifier);
        }
    }

    static class FullVerifyRequest2WithAppToken extends FullVerifyRequest2Base {
        byte[] encryptedAppToken;

        @Override
        protected void write(Writer w) {
            w.opcode(FULL_VERIFY_REQUEST_2_WITH_APP_TOKEN);
            super.write(w);
            w.ba(encryptedAppToken);
            w.ba(verifier);
        }
    }

    static class QuickVerifyRequest extends TxPacket {
        byte[] random; // 7 bytes
        int signatureVariant;
        int encryptionVariant;
        boolean supportsDuo;
        int tmpId;
        int pairingId;
        byte[] x25519PublicKey; // null = don't request x25519 session key derivation

        /** The bitfields byte following the random bytes, as included in the session key derivation. */
        int bitfields() {
            return (signatureVariant & 7) | ((encryptionVariant & 7) << 3) | (supportsDuo ? 1 << 6 : 0) | (x25519PublicKey != null ? 1 << 7 : 0);
        }

        @Override
        protected void write(Writer w) {
            w.opcode(QUICK_VERIFY_REQUEST);
            w.ba(random);
            w.b(bitfields());
            w.i(tmpId);
            w.i(pairingId);
            if (x25519PublicKey != null) {
                w.ba(x25519PublicKey);
            }
        }
    }

    static class TestIfReallyUnpairedRequest extends TxPacket {
        byte[] ecdhPublicKey;
        byte[] randomBytes;
        int pairingId;
        byte[] pairingToken;

        @Override
        protected void write(Writer w) {
            w.opcode(TEST_IF_REALLY_UNPAIRED_REQUEST);
            w.ba(ecdhPublicKey);
            w.ba(randomBytes);
            w.i(pairingId);
            w.ba(pairingToken);
        }
    }

    static class InitButtonEventsLightRequest extends TxPacket {
        int eventCount;
        int bootId;
        int autoDisconnectTime;
        int maxQueuedPackets;
        int maxQueuedPacketsAge;

        @Override
        protected void write(Writer w) {
            w.opcode(INIT_BUTTON_EVENTS_LIGHT_REQUEST);
            w.i(eventCount);
            w.i(bootId);
            w.bits(autoDisconnectTime, 9);
            w.bits(maxQueuedPackets, 5);
            w.bits(maxQueuedPacketsAge, 20);
            w.bitsPadding(6);
        }
    }

    static class AckButtonEventsInd extends TxPacket {
        int eventCount;

        public AckButtonEventsInd(int eventCount) {
            this.eventCount = eventCount;
        }

        @Override
        protected void write(Writer w) {
            w.opcode(ACK_BUTTON_EVENTS_IND);
            w.i(eventCount);
        }
    }

    static class InitButtonEventsDuoLightRequest extends TxPacket {
        int[] eventCount;
        int bootId;
        int autoDisconnectTime;
        int maxQueuedPackets;
        int maxQueuedPacketsAge;

        @Override
        protected void write(Writer w) {
            w.opcode(INIT_BUTTON_EVENTS_DUO_LIGHT_REQUEST);
            w.i(eventCount[0]);
            w.i(eventCount[1]);
            w.i(bootId);
            w.bits(autoDisconnectTime, 9);
            w.bits(maxQueuedPackets, 5);
            w.bits(maxQueuedPacketsAge, 20);
            w.bitsPadding(6);
        }
    }

    static class AckButtonEventsDuoInd extends TxPacket {
        int[] eventCount;

        public AckButtonEventsDuoInd(int[] eventCount) {
            this.eventCount = eventCount;
        }

        @Override
        protected void write(Writer w) {
            w.opcode(ACK_BUTTON_EVENTS_DUO_IND);
            w.i(eventCount[0]);
            w.i(eventCount[1]);
        }
    }

    static class SetConnectionParametersInd extends TxPacket {
        short intvMin;
        short intvMax;
        short latency;
        short timeout;

        @Override
        protected void write(Writer w) {
            w.opcode(SET_CONNECTION_PARAMETERS_IND);
            w.s(intvMin);
            w.s(intvMax);
            w.s(latency);
            w.s(timeout);
        }
    }

    static class GetFirmwareVersionRequest extends TxPacket {
        @Override
        protected void write(Writer w) {
            w.opcode(GET_FIRMWARE_VERSION_REQUEST);
        }
    }

    static class DisconnectVerifiedLinkInd extends TxPacket {
        @Override
        protected void write(Writer w) {
            w.opcode(DISCONNECT_VERIFIED_LINK_IND);
        }
    }

    static class GetNameRequest extends TxPacket {
        @Override
        protected void write(Writer w) {
            w.opcode(GET_NAME_REQUEST);
        }
    }

    static class SetNameRequest extends TxPacket {
        long timestampUtcMs;
        boolean forceUpdate;
        String name;

        SetNameRequest(long timestampUtcMs, boolean forceUpdate, String name) {
            this.timestampUtcMs = timestampUtcMs;
            this.forceUpdate = forceUpdate;
            this.name = name;
        }

        @Override
        protected void write(Writer w) {
            w.opcode(SET_NAME_REQUEST);
            w.bits(timestampUtcMs, 47);
            w.bits(forceUpdate ? 1 : 0, 1);
            w.str(name);
        }
    }

    static class PingResponse extends TxPacket {
        @Override
        protected void write(Writer w) {
            w.opcode(PING_RESPONSE);
        }
    }

    static class StartFirmwareUpdateRequest extends TxPacket {
        int len;
        byte[] iv;
        int statusInterval;

        public StartFirmwareUpdateRequest(int len, byte[] iv, int statusInterval) {
            this.len = len;
            this.iv = iv;
            this.statusInterval = statusInterval;
        }

        @Override
        protected void write(Writer w) {
            w.opcode(START_FIRMWARE_UPDATE_REQUEST);
            w.s(len);
            w.ba(iv);
            w.s(statusInterval);
        }
    }

    static class StartFirmwareUpdateDuoRequest extends TxPacket {
        int length;
        byte[] header;
        int statusInterval;

        public StartFirmwareUpdateDuoRequest(int length, byte[] header, int statusInterval) {
            this.length = length;
            this.header = header;
            this.statusInterval = statusInterval;
        }

        @Override
        protected void write(Writer w) {
            w.opcode(START_FIRMWARE_UPDATE_DUO_REQUEST);
            w.i(length);
            w.ba(header); // 76 first bytes of firmware image
            w.s(statusInterval);
        }
    }

    static class FirmwareUpdateDataInd extends TxPacket {
        byte[] chunk;

        public FirmwareUpdateDataInd(byte[] chunk) {
            this.chunk = chunk;
        }

        @Override
        protected void write(Writer w) {
            w.opcode(FIRMWARE_UPDATE_DATA_IND);
            w.ba(chunk);
        }
    }

    static class FirmwareUpdateDataDuoInd extends TxPacket {
        byte[] chunk;

        public FirmwareUpdateDataDuoInd(byte[] chunk) {
            this.chunk = chunk;
        }

        @Override
        protected void write(Writer w) {
            w.opcode(FIRMWARE_UPDATE_DATA_DUO_IND);
            w.ba(chunk);
        }
    }

    static class SetAutoDisconnectTimeInd extends TxPacket {
        int autoDisconnectTime;

        public SetAutoDisconnectTimeInd(int autoDisconnectTime) {
            this.autoDisconnectTime = autoDisconnectTime;
        }

        @Override
        protected void write(Writer w) {
            w.opcode(SET_AUTO_DISCONNECT_TIME_IND);
            w.bits(autoDisconnectTime, 9);
            w.bitsPadding(7);
        }
    }

    static class GetBatteryLevelRequest extends TxPacket {
        @Override
        protected void write(Writer w) {
            w.opcode(GET_BATTERY_LEVEL_REQUEST);
        }
    }

    static class ForceBtDisconnectInd extends TxPacket {
        boolean restartAdv;

        public ForceBtDisconnectInd(boolean restartAdv) {
            this.restartAdv = restartAdv;
        }

        @Override
        protected void write(Writer w) {
            w.opcode(FORCE_BT_DISCONNECT_IND);
            w.bool(restartAdv);
        }
    }

    static class SetAdvParametersRequest extends TxPacket {
        boolean isActive;
        boolean removeOtherPairingsAdvSettings;
        boolean withShortRange;
        boolean withLongRange;
        short advInterval0;
        short advInterval1;
        int timeoutSeconds;
        boolean alwaysReconnect;

        @Override
        protected void write(Writer w) {
            w.opcode(SET_ADV_PARAMETERS_REQUEST);
            w.bool(isActive);
            w.bool(removeOtherPairingsAdvSettings);
            w.bool(withShortRange);
            w.bool(withLongRange);
            w.s(advInterval0);
            w.s(advInterval1);
            w.i(timeoutSeconds);
            w.bool(alwaysReconnect);
        }
    }

    static class SetHidMidiConfigDataInd extends TxPacket {
        byte[] data;

        public SetHidMidiConfigDataInd(byte[] data) {
            this.data = data;
        }

        @Override
        protected void write(Writer w) {
            w.opcode(SET_HID_MIDI_CONFIG_DATA_IND);
            w.ba(data);
        }
    }

    static class SetHidMidiConfigApplyRequest extends TxPacket {
        @Override
        protected void write(Writer w) {
            w.opcode(SET_HID_MIDI_CONFIG_APPLY_REQUEST);
        }
    }

    static class GetHidMidiConfigRequest extends TxPacket {
        @Override
        protected void write(Writer w) {
            w.opcode(GET_HID_MIDI_CONFIG_REQUEST);
        }
    }

    static class ExecuteLedPatternInd extends TxPacket {
        int colour;
        boolean overrideDefaultLedBehaviour;
        boolean continueAfterDisconnect;
        short brightness;
        int pulseOnLen;
        int pulseOffLen;
        int numPeriods;

        @Override
        protected void write(Writer w) {
            w.opcode(EXECUTE_LED_PATTERN_IND);
            w.bits(colour, 2);
            w.bitBool(overrideDefaultLedBehaviour);
            w.bitBool(continueAfterDisconnect);
            w.bitsPadding(1);
            w.bits(brightness, 11);
            w.i(pulseOnLen);
            w.i(pulseOffLen);
            w.i(numPeriods);
        }
    }

    static class AbortLedPatternInd extends TxPacket {
        @Override
        protected void write(Writer w) {
            w.opcode(ABORT_LED_PATTERN_IND);
        }
    }

    static class EnablePushTwistInd extends TxPacket {
        boolean[] buttons;

        public EnablePushTwistInd(boolean[] buttons) {
            this.buttons = buttons;
        }

        @Override
        protected void write(Writer w) {
            w.opcode(ENABLE_PUSH_TWIST_IND);
            w.bitBool(buttons[0]);
            w.bitBool(buttons[1]);
        }
    }

    static class PlayBuzzerSoundRequestItem {
        int halfPeriodLen;
        int duration;

        public PlayBuzzerSoundRequestItem(int halfPeriodLen, int duration) {
            this.halfPeriodLen = halfPeriodLen;
            this.duration = duration;
        }
    }

    static class PlayBuzzerSoundRequest extends TxPacket {
        PlayBuzzerSoundRequestItem[] items;

        public PlayBuzzerSoundRequest(PlayBuzzerSoundRequestItem[] items) {
            this.items = items;
        }

        @Override
        protected void write(Writer w) {
            w.opcode(PLAY_BUZZER_SOUND_REQUEST);
            for (PlayBuzzerSoundRequestItem item : items) {
                w.s(item.halfPeriodLen);
                w.s(item.duration);
            }
        }
    }

    static class ConfigureAccelerometerStreamingRequest extends TxPacket {
        byte lowPowerMode;
        byte mode;
        byte outputDataRate;
        byte bandwidthFilter;
        byte fullScaleSelection;
        byte filterDatatypeSelection;
        boolean lowNoise;
        boolean highPassRefMode;
        byte samplesPerBurst;
        boolean onlyWhilePressed;

        public ConfigureAccelerometerStreamingRequest() {
        }

        @Override
        protected void write(Writer w) {
            w.opcode(CONFIGURE_ACCELEROMETER_STREAMING_REQUEST);
            w.bits(lowPowerMode, 2);
            w.bits(mode, 2);
            w.bits(outputDataRate, 4);
            w.bits(bandwidthFilter, 2);
            w.bits(fullScaleSelection, 2);
            w.bits(filterDatatypeSelection, 1);
            w.bitBool(lowNoise);
            w.bitBool(highPassRefMode);
            w.bits(samplesPerBurst, 6);
            w.bitBool(onlyWhilePressed);
            w.bitsPadding(2);
        }
    }

    static class DisableAccelerometerStreamingRequest extends TxPacket {
        @Override
        protected void write(Writer w) {
            w.opcode(DISABLE_ACCELEROMETER_STREAMING_REQUEST);
        }
    }

    static class ConfigureFallDetectionRequest extends TxPacket {
        short lowGThresholdMg;
        short lowGDurationMs;
        short highGTimeoutMs;
        short highGThresholdMg;
        short highGTimeWindowMs;
        short postEventRecordDurationMs;
        byte fullScaleSelection;

        public ConfigureFallDetectionRequest(short lowGThresholdMg, short lowGDurationMs, short highGTimeoutMs, short highGThresholdMg, short highGTimeWindowMs, short postEventRecordDurationMs, byte fullScaleSelection) {
            this.lowGThresholdMg = lowGThresholdMg;
            this.lowGDurationMs = lowGDurationMs;
            this.highGTimeoutMs = highGTimeoutMs;
            this.highGThresholdMg = highGThresholdMg;
            this.highGTimeWindowMs = highGTimeWindowMs;
            this.postEventRecordDurationMs = postEventRecordDurationMs;
            this.fullScaleSelection = fullScaleSelection;
        }

        @Override
        protected void write(Writer w) {
            w.opcode(CONFIGURE_FALL_DETECTION_REQUEST);
            w.s(lowGThresholdMg);
            w.s(lowGDurationMs);
            w.s(highGTimeoutMs);
            w.s(highGThresholdMg);
            w.s(highGTimeWindowMs);
            w.s(postEventRecordDurationMs);
            w.bits(fullScaleSelection, 2);
            w.bitsPadding(6);
        }
    }

    static class CancelFallDetectionRequest extends TxPacket {
        @Override
        protected void write(Writer w) {
            w.opcode(CANCEL_FALL_DETECTION_REQUEST);
        }
    }

    static class MicConfigureRequest extends TxPacket {
        static final int DONT_CHANGE = 15;
        static final int ONLINE_SAME_AS_OFFLINE = 14;
        static final int FIXED_LENGTH = 3; // Opcode and header
        static final int RULE_LENGTH = 17;

        final List<MicRule> offlineRules; // null = don't change
        final List<MicRule> onlineRules; // null = don't change or same as offline
        final boolean onlineSameAsOffline;
        final boolean acceptStreams;
        final List<MicBuzzerSound> sounds = new ArrayList<>();

        MicConfigureRequest(List<MicRule> offlineRules, List<MicRule> onlineRules, boolean onlineSameAsOffline, boolean acceptStreams) {
            if (onlineSameAsOffline && (offlineRules == null || onlineRules != null)) {
                throw new IllegalArgumentException("onlineSameAsOffline requires offline rules and no online rules");
            }
            if (offlineRules != null && offlineRules.size() > 14) {
                throw new IllegalArgumentException("Too many offline rules (" + offlineRules.size() + "), max: 14");
            }
            if (onlineRules != null && onlineRules.size() > 13) {
                throw new IllegalArgumentException("Too many online rules (" + onlineRules.size() + "), max: 13");
            }
            if ((onlineRules != null || onlineSameAsOffline) && !acceptStreams) {
                throw new IllegalArgumentException("acceptStreams must be true if online rules are included");
            }
            this.offlineRules = offlineRules;
            this.onlineRules = onlineRules;
            this.onlineSameAsOffline = onlineSameAsOffline;
            this.acceptStreams = acceptStreams;
            for (List<MicRule> rules : Arrays.asList(offlineRules, onlineRules)) {
                if (rules != null) {
                    String mapName = rules == offlineRules ? "offline" : "online";
                    int usedBig = 0;
                    int usedSmall = 0;
                    for (MicRule rule : rules) {
                        if (rule == null) {
                            throw new IllegalArgumentException("An " + mapName + " rule is null");
                        }
                        rule.validate();
                        if ((rule.bigButtonStartTriggers & usedBig) != 0 || (rule.smallButtonStartTriggers & usedSmall) != 0) {
                            throw new IllegalArgumentException("A start trigger is used in more than one " + mapName + " rule for the same button");
                        }
                        usedBig |= rule.bigButtonStartTriggers;
                        usedSmall |= rule.smallButtonStartTriggers;
                        rule.collectSounds(sounds);
                    }
                }
            }
            if (sounds.size() > 15) {
                throw new IllegalArgumentException("Too many distinct buzzer sounds (" + sounds.size() + "), max: 15");
            }
            int numRules = (offlineRules != null ? offlineRules.size() : 0) + (onlineRules != null ? onlineRules.size() : 0);
            checkSignedPacketLength(FIXED_LENGTH + numRules * RULE_LENGTH + encodedLength(sounds), FIXED_LENGTH,
                    "Rules (17 bytes each) and distinct buzzer sounds (1 + 2 * notes bytes each)");
        }

        @Override
        protected void write(Writer w) {
            w.opcode(MIC_CONFIGURE_REQUEST);
            w.bits(offlineRules == null ? DONT_CHANGE : offlineRules.size(), 4);
            w.bits(onlineSameAsOffline ? ONLINE_SAME_AS_OFFLINE : onlineRules == null ? DONT_CHANGE : onlineRules.size(), 4);
            w.bits(sounds.size(), 4);
            w.bitBool(acceptStreams);
            w.bitsPadding(3);
            for (List<MicRule> rules : Arrays.asList(offlineRules, onlineRules)) {
                if (rules != null) {
                    for (MicRule rule : rules) {
                        rule.write(w, sounds);
                    }
                }
            }
            for (MicBuzzerSound sound : sounds) {
                sound.write(w);
            }
        }
    }

    static class MicStartRequest extends TxPacket {
        final long hostId;
        final MicStreamParams params;
        final List<MicBuzzerSound> sounds = new ArrayList<>();

        static final int FIXED_LENGTH = 1 + 8 + 13 + 1; // Opcode, host id, params and number of sounds

        MicStartRequest(long hostId, MicStreamParams params) {
            if (params == null) {
                throw new IllegalArgumentException("params is null");
            }
            params.validate();
            params.collectSounds(sounds);
            checkSignedPacketLength(FIXED_LENGTH + encodedLength(sounds), FIXED_LENGTH,
                    "Distinct buzzer sounds (1 + 2 * notes bytes each)");
            this.hostId = hostId;
            this.params = params;
        }

        @Override
        protected void write(Writer w) {
            w.opcode(MIC_START_REQUEST);
            w.l(hostId);
            params.write(w, sounds);
            w.b(sounds.size());
            for (MicBuzzerSound sound : sounds) {
                sound.write(w);
            }
        }
    }

    static class MicStopRequest extends TxPacket {
        final boolean idIsDeviceDefined;
        final boolean discard;
        final long id;

        MicStopRequest(boolean idIsDeviceDefined, boolean discard, long id) {
            this.idIsDeviceDefined = idIsDeviceDefined;
            this.discard = discard;
            this.id = id;
        }

        @Override
        protected void write(Writer w) {
            w.opcode(MIC_STOP_REQUEST);
            w.bitBool(idIsDeviceDefined);
            w.bitBool(discard);
            w.bitsPadding(6);
            w.l(id);
        }
    }

    static class MicAckInd extends TxPacket {
        final int shortId;
        final long receivedSoFar;
        final boolean seenEnd;

        MicAckInd(int shortId, long receivedSoFar, boolean seenEnd) {
            this.shortId = shortId;
            this.receivedSoFar = receivedSoFar;
            this.seenEnd = seenEnd;
        }

        @Override
        protected void write(Writer w) {
            w.opcode(MIC_ACK_IND);
            w.bits(shortId, 13);
            w.bits(receivedSoFar, 42);
            w.bitBool(seenEnd);
        }
    }

    static class MicDiscardRequest extends TxPacket {
        final boolean keepOngoingRecording;
        final boolean clearConfigs;

        MicDiscardRequest(boolean keepOngoingRecording, boolean clearConfigs) {
            this.keepOngoingRecording = keepOngoingRecording;
            this.clearConfigs = clearConfigs;
        }

        @Override
        protected void write(Writer w) {
            w.opcode(MIC_DISCARD_REQUEST);
            w.bitBool(keepOngoingRecording);
            w.bitBool(clearConfigs);
            w.bitsPadding(6);
        }
    }

    static class GetMicOfflineConfigRequest extends TxPacket {
        @Override
        protected void write(Writer w) {
            w.opcode(GET_MIC_OFFLINE_CONFIG_REQUEST);
        }
    }
}

abstract class RxPacket {
    public static final int FULL_VERIFY_RESPONSE_1 = 0;
    public static final int FULL_VERIFY_RESPONSE_2 = 1;
    public static final int NO_LOGICAL_CONNECTION_SLOTS = 2;
    public static final int FULL_VERIFY_FAIL_RESPONSE = 3;
    public static final int TEST_IF_REALLY_UNPAIRED_RESPONSE = 4;
    public static final int GET_FIRMWARE_VERSION_RESPONSE = 5;
    public static final int QUICK_VERIFY_NEGATIVE_RESPONSE = 6;
    public static final int PAIRING_FINISHED_IND = 7;

    public static final int QUICK_VERIFY_RESPONSE = 8;
    public static final int DISCONNECT_VERIFIED_LINK = 9;

    public static final int INIT_BUTTON_EVENTS_RESPONSE_WITH_BOOT_ID = 10;
    public static final int INIT_BUTTON_EVENTS_RESPONSE_WITHOUT_BOOT_ID = 11;
    public static final int BUTTON_EVENT_NOTIFICATION = 12;
    public static final int API_TIMER_NOTIFICATION = 13;
    public static final int NAME_UPDATED_NOTIFICATION = 14;
    public static final int PING_REQUEST = 15;
    public static final int GET_NAME_RESPONSE = 16;
    public static final int SET_NAME_RESPONSE = 17;
    public static final int START_FIRMWARE_UPDATE_RESPONSE = 18;
    public static final int FIRMWARE_UPDATE_NOTIFICATION = 19;
    public static final int GET_BATTERY_LEVEL_RESPONSE = 20;

    public static final int SET_ADV_PARAMETERS_RESPONSE = 25;
    public static final int SET_HID_MIDI_CONFIG_APPLY_RESPONSE = 26;
    public static final int GET_HID_MIDI_CONFIG_DATA_IND = 27;
    public static final int GET_HID_MIDI_CONFIG_RESPONSE = 28;

    public static final int INIT_BUTTON_EVENTS_DUO_RESPONSE_WITH_BOOT_ID = 30;
    public static final int INIT_BUTTON_EVENTS_DUO_RESPONSE_WITHOUT_BOOT_ID = 31;
    public static final int BUTTON_EVENT_DUO_NOTIFICATION = 32;
    public static final int PUSH_TWIST_DATA_NOTIFICATION = 33;

    public static final int CONFIGURE_ACCELEROMETER_STREAMING_RESPONSE = 35;
    public static final int DISABLE_ACCELEROMETER_STREAMING_RESPONSE = 36;
    public static final int ACCELEROMETER_STREAMING_NOTIFICATION = 37;
    public static final int PLAY_BUZZER_SOUND_RESPONSE = 38;
    public static final int CONFIGURE_FALL_DETECTION_RESPONSE = 39;
    public static final int FALL_DETECTION_TRIGGERED_NOTIFICATION = 40;
    public static final int FALL_DETECTION_SAMPLES_NOTIFICATION = 41;
    public static final int CANCEL_FALL_DETECTION_RESPONSE = 42;
    public static final int MIC_CONFIGURE_RESPONSE = 43;
    public static final int MIC_START_RESPONSE = 44;
    public static final int MIC_STOP_RESPONSE = 45;
    public static final int MIC_DISCARD_RESPONSE = 46;
    public static final int MIC_STREAM_STARTED_NOTIFICATION = 47;
    public static final int MIC_STREAM_ENDED_NOTIFICATION = 48;
    public static final int MIC_DATA_NOTIFICATION = 49;
    public static final int MIC_DATA_NO_DROP_NOTIFICATION = 50;
    public static final int MIC_DETACHED_NOTIFICATION = 51;
    public static final int GET_MIC_OFFLINE_CONFIG_RESPONSE = 52;

    static class UnexpectedEndOfPacketException extends Exception {
    }

    protected static class Reader {
        private byte[] buf;
        private int pos;
        private int bitpos;

        Reader(byte[] arr) {
            buf = arr;
        }
        int left() throws UnexpectedEndOfPacketException {
            int left = buf.length - pos;
            if (left < 0) {
                throw new UnexpectedEndOfPacketException();
            }
            return left;
        }
        boolean bool() throws UnexpectedEndOfPacketException {
            if (pos >= buf.length) {
                throw new UnexpectedEndOfPacketException();
            }
            return buf[pos++] != 0;
        }
        int b() throws UnexpectedEndOfPacketException {
            if (pos >= buf.length) {
                throw new UnexpectedEndOfPacketException();
            }
            return buf[pos++] & 0xff;
        }
        long bits(int width) throws UnexpectedEndOfPacketException {
            if (width > 8) {
                return bits(8) | (bits(width - 8) << 8);
            }
            if (bitpos == 0) {
                if (pos >= buf.length) {
                    throw new UnexpectedEndOfPacketException();
                }
                int val = (buf[pos++] & 0xff) & ((1 << width) - 1);
                if (width != 8) {
                    bitpos = width;
                }
                return val;
            } else {
                int val = ((buf[pos - 1] & 0xff) >> bitpos) & ((1 << width) - 1);
                if (bitpos + width > 8) {
                    if (pos >= buf.length) {
                        throw new UnexpectedEndOfPacketException();
                    }
                    val |= ((buf[pos++] & 0xff) << (8 - bitpos)) & ((1 << width) - 1);
                    bitpos -= 8;
                }
                bitpos += width;
                if (bitpos == 8) {
                    bitpos = 0;
                }
                return val;
            }
        }
        void bitsPadding(int width) throws UnexpectedEndOfPacketException {
            bits(width);
        }
        boolean bitBool() throws UnexpectedEndOfPacketException {
            return bits(1) != 0;
        }
        int s() throws UnexpectedEndOfPacketException {
            if (pos + 2 > buf.length) {
                throw new UnexpectedEndOfPacketException();
            }
            return (buf[pos++] & 0xff) | ((buf[pos++] & 0xff) << 8);
        }
        int i() throws UnexpectedEndOfPacketException {
            if (pos + 4 > buf.length) {
                throw new UnexpectedEndOfPacketException();
            }
            return (buf[pos++] & 0xff) | ((buf[pos++] & 0xff) << 8) | ((buf[pos++] & 0xff) << 16) | ((buf[pos++] & 0xff) << 24);
        }
        long l() throws UnexpectedEndOfPacketException {
            return (i() & 0xffffffffL) | ((long)i() << 32);
        }
        byte[] ba(int len) throws UnexpectedEndOfPacketException {
            if (pos + len > buf.length) {
                throw new UnexpectedEndOfPacketException();
            }
            byte[] ret = Arrays.copyOfRange(buf, pos, pos + len);
            pos += len;
            return ret;
        }
        String str(int len) throws UnexpectedEndOfPacketException {
            return new String(ba(len), StandardCharsets.UTF_8);
        }
        void skip(int len) throws UnexpectedEndOfPacketException {
            if (pos + len > buf.length) {
                throw new UnexpectedEndOfPacketException();
            }
            pos += len;
        }
    }

    protected Reader r;

    protected RxPacket(byte[] arr) {
        r = new Reader(arr);
    }

    static class FullVerifyResponse1 extends RxPacket {
        int tmpId;
        byte[] signature;
        byte[] bdAddr;
        boolean bdAddrType;
        byte[] publicKey;
        byte[] random;
        boolean linkIsEncrypted;
        boolean isInPublicMode;
        boolean hasBondInfo;
        boolean supportsAesCtr;

        FullVerifyResponse1(byte[] arr) throws UnexpectedEndOfPacketException {
            super(arr);
            tmpId = r.i();
            signature = r.ba(64);
            bdAddr = r.ba(6);
            bdAddrType = r.bool();
            publicKey = r.ba(32);
            random = r.ba(8);
            linkIsEncrypted = r.bitBool();
            isInPublicMode = r.bitBool();
            hasBondInfo = r.bitBool();
            supportsAesCtr = r.bitBool();
            r = null;
        }
    }

    static class FullVerifyResponse2 extends RxPacket {
        boolean appCredentialsMatch;
        boolean caresAboutAppCredentials;
        boolean isDuo;
        byte[] buttonUuid;
        String name;
        int firmwareVersion;
        int batteryLevel;
        String serialNumber;
        boolean hasMic;

        FullVerifyResponse2(byte[] arr) throws UnexpectedEndOfPacketException {
            super(arr);
            appCredentialsMatch = r.bitBool();
            caresAboutAppCredentials = r.bitBool();
            isDuo = r.bitBool();
            hasMic = r.bitBool();
            r.bitsPadding(4);
            buttonUuid = r.ba(16);
            int nameLen = r.b();
            if (nameLen < 0 || nameLen > 23) {
                nameLen = 0;
            }
            name = nameLen == 0 ? "" : r.str(nameLen);
            r.skip(23 - nameLen);
            firmwareVersion = r.i();
            batteryLevel = r.s();
            serialNumber = r.str(11);
        }
    }

    static class FullVerifyFailResponse extends RxPacket {
        static final int INVALID_VERIFIER = 0;
        static final int NOT_IN_PUBLIC_MODE = 1;

        int reason;

        protected FullVerifyFailResponse(byte[] arr) throws UnexpectedEndOfPacketException {
            super(arr);
            reason = r.b();
        }
    }

    static class TestIfReallyUnpairedResponse extends RxPacket {
        byte[] result;

        TestIfReallyUnpairedResponse(byte[] arr) throws UnexpectedEndOfPacketException {
            super(arr);
            result = r.ba(16);
        }
    }

    static class NoLogicalConnectionSlots extends RxPacket {
        int[] tmpIds;

        NoLogicalConnectionSlots(byte[] arr) throws UnexpectedEndOfPacketException {
            super(arr);
            tmpIds = new int[r.left() / 4];
            for (int i = 0; i < tmpIds.length; i++) {
                tmpIds[i] = r.i();
            }
        }
    }

    static class QuickVerifyResponse extends RxPacket {
        /** Length of the packet (excluding opcode and signature) when the x25519 extension is included. */
        static final int LENGTH_WITH_X25519 = 13 + 4 + 64 + 6 + 1 + 32;

        byte[] random;
        int tmpId;
        boolean linkIsEncrypted;
        boolean hasBondInfo;
        boolean isDuo;
        boolean hasMic;
        boolean encryptionApplied;

        // x25519 extension
        boolean hasX25519;
        int firmwareVersion;
        byte[] signature;
        byte[] bdAddr;
        boolean bdAddrType;
        byte[] ecdhPublicKey;

        QuickVerifyResponse(byte[] arr, boolean parseX25519) throws UnexpectedEndOfPacketException {
            super(arr);
            random = r.ba(8);
            tmpId = r.i();
            linkIsEncrypted = r.bitBool();
            hasBondInfo = r.bitBool();
            isDuo = r.bitBool();
            hasMic = r.bitBool();
            encryptionApplied = r.bitBool();
            r.bitsPadding(3);
            if (parseX25519) {
                hasX25519 = true;
                firmwareVersion = r.i();
                signature = r.ba(64);
                bdAddr = r.ba(6);
                bdAddrType = r.bool();
                ecdhPublicKey = r.ba(32);
            }
        }
    }

    static class QuickVerifyNegativeResponse extends RxPacket {
        int tmpId;

        QuickVerifyNegativeResponse(byte[] arr) throws UnexpectedEndOfPacketException {
            super(arr);
            tmpId = r.i();
        }
    }

    static class InitButtonEventsResponse extends RxPacket {
        boolean hasQueuedEvents;
        long timestamp;
        int eventCount;
        int bootId;

        InitButtonEventsResponse(byte[] arr) throws UnexpectedEndOfPacketException {
            super(arr);
            hasQueuedEvents = r.bitBool();
            timestamp = r.bits(47) * 1000 / 32768;
            eventCount = r.i();
            bootId = r.i();
        }
    }

    static class InitButtonEventsDuoResponse extends RxPacket {
        boolean hasQueuedEvents;
        long timestamp;
        int[] eventCount;
        int bootId;

        InitButtonEventsDuoResponse(InitButtonEventsResponse r) {
            super(null);
            hasQueuedEvents = r.hasQueuedEvents;
            timestamp = r.timestamp;
            eventCount = new int[] {r.eventCount, 0};
            bootId = r.bootId;
        }

        InitButtonEventsDuoResponse(byte[] arr) throws UnexpectedEndOfPacketException {
            super(arr);
            hasQueuedEvents = r.bitBool();
            timestamp = r.bits(47);
            eventCount = new int[] {r.i(), r.i()};
            bootId = r.i();
        }
    }

    static class NameUpdatedNotification extends RxPacket {
        String name;

        NameUpdatedNotification(byte[] arr) throws UnexpectedEndOfPacketException {
            super(arr);
            name = r.str(r.left());
        }
    }

    static class GetSetNameResponse extends RxPacket {
        long timestampUtcMs;
        String name;

        GetSetNameResponse(byte[] arr) throws UnexpectedEndOfPacketException {
            super(arr);
            timestampUtcMs = r.bits(48);
            name = r.str(r.left());
        }
    }

    static class ButtonEventNotificationItem {
        long timestamp;
        int eventEncoded;
        boolean wasQueued;
        boolean wasQueuedLast;
        int eventCount; // Not in original packet
    }

    static class ButtonEventNotification extends RxPacket {
        int eventCounter;
        ButtonEventNotificationItem[] items;

        ButtonEventNotification(byte[] arr) throws UnexpectedEndOfPacketException {
            super(arr);
            eventCounter = r.i();
            items = new ButtonEventNotificationItem[r.left() / 7];
            if (items.length == 0) {
                throw new UnexpectedEndOfPacketException();
            }
            for (int i = 0; i < items.length; i++) {
                ButtonEventNotificationItem item = new ButtonEventNotificationItem();
                item.timestamp = r.bits(48) * 1000 / 32768;
                item.eventEncoded = (int)r.bits(4);
                item.wasQueued = r.bitBool();
                item.wasQueuedLast = r.bitBool();
                r.bitsPadding(2);
                items[i] = item;
            }
        }
    }

    static class GetFirmwareVersionResponse extends RxPacket {
        int version;

        GetFirmwareVersionResponse(byte[] arr) throws UnexpectedEndOfPacketException {
            super(arr);
            version = r.i();
        }
    }

    static class StartFirmwareUpdateResponse extends RxPacket {
        int startPos;

        StartFirmwareUpdateResponse(byte[] arr) throws UnexpectedEndOfPacketException {
            super(arr);
            startPos = r.i();
        }
    }

    static class FirmwareUpdateNotification extends RxPacket {
        int pos;

        FirmwareUpdateNotification(byte[] arr) throws UnexpectedEndOfPacketException {
            super(arr);
            pos = r.i();
        }
    }

    static class GetBatteryLevelResponse extends RxPacket {
        int level;

        GetBatteryLevelResponse(byte[] arr) throws UnexpectedEndOfPacketException {
            super(arr);
            level = r.s();
        }
    }

    static class SetHidMidiConfigApplyResponse extends RxPacket {
        int result;

        SetHidMidiConfigApplyResponse(byte[] arr) throws UnexpectedEndOfPacketException {
            super(arr);
            result = r.b();
        }
    }

    static class GetHidMidiConfigDataInd extends RxPacket {
        byte[] data;

        GetHidMidiConfigDataInd(byte[] arr) throws UnexpectedEndOfPacketException {
            super(arr);
            data = r.ba(r.left());
        }
    }

    static class GetHidMidiConfigDataResponse extends RxPacket {
        int result;

        GetHidMidiConfigDataResponse(byte[] arr) throws UnexpectedEndOfPacketException {
            super(arr);
            result = r.b();
        }
    }

    static class PushTwistDataNotification extends RxPacket {
        boolean[] buttonsPressed;
        boolean[] isFirstEvent;
        boolean[] buttonsPressedForAtLeastHalfASecond;
        int angleDiff; // 65536 per 360 degrees

        PushTwistDataNotification(byte[] arr) throws UnexpectedEndOfPacketException {
            super(arr);
            buttonsPressed = new boolean[] {r.bitBool(), r.bitBool()};
            isFirstEvent = new boolean[] {r.bitBool(), r.bitBool()};
            buttonsPressedForAtLeastHalfASecond = new boolean[] {r.bitBool(), r.bitBool()};
            r.bitsPadding(2);
            angleDiff = r.i();
        }
    }

    static class ConfigureAccelerometerStreamingResponse extends RxPacket {
        int result;

        public ConfigureAccelerometerStreamingResponse(byte[] arr) throws UnexpectedEndOfPacketException {
            super(arr);
            result = r.b();
        }
    }

    static class AccelerometerStreamingNotification extends RxPacket {
        short[] samples;

        public AccelerometerStreamingNotification(byte[] arr) throws UnexpectedEndOfPacketException {
            super(arr);
            int numSamplesInPacket = arr.length / 6;
            samples = new short[numSamplesInPacket * 3];
            for (int i = 0; i < numSamplesInPacket * 3; i++) {
                samples[i] = (short)r.s();
            }
        }
    }

    static class ConfigureFallDetectionResponse extends RxPacket {
        int result;

        public ConfigureFallDetectionResponse(byte[] arr) throws UnexpectedEndOfPacketException {
            super(arr);
            result = r.b();
        }
    }

    static class FallDetectionTriggeredNotification extends RxPacket {
        int phase0SampleRate;
        int phase0NumSamples;
        int phase1SampleRate;
        int phase1NumSamples;
        short[] samples;

        public FallDetectionTriggeredNotification(byte[] arr) throws UnexpectedEndOfPacketException {
            super(arr);
            phase0SampleRate = r.s();
            phase0NumSamples = r.s();
            phase1SampleRate = r.s();
            phase1NumSamples = r.s();
            int numSamplesInPacket = (arr.length - 4 * 2) / 6;
            samples = new short[numSamplesInPacket * 3];
            for (int i = 0; i < numSamplesInPacket * 3; i++) {
                samples[i] = (short)r.s();
            }
        }
    }

    static class FallDetectionSamplesNotification extends RxPacket {
        short[] samples;

        public FallDetectionSamplesNotification(byte[] arr) throws UnexpectedEndOfPacketException {
            super(arr);
            int numSamplesInPacket = arr.length / 6;
            samples = new short[numSamplesInPacket * 3];
            for (int i = 0; i < numSamplesInPacket * 3; i++) {
                samples[i] = (short)r.s();
            }
        }
    }

    static class MicConfigureResponse extends RxPacket {
        int status;
        boolean hasOngoingHostStream;
        boolean hasBufferedData;
        long hostId;

        MicConfigureResponse(byte[] arr) throws UnexpectedEndOfPacketException {
            super(arr);
            status = r.b();
            hasOngoingHostStream = r.bitBool();
            hasBufferedData = r.bitBool();
            r.bitsPadding(6);
            hostId = r.l();
        }
    }

    static class MicStartResponse extends RxPacket {
        int status;

        MicStartResponse(byte[] arr) throws UnexpectedEndOfPacketException {
            super(arr);
            status = r.b();
        }
    }

    static class MicStopResponse extends RxPacket {
        int status;

        MicStopResponse(byte[] arr) throws UnexpectedEndOfPacketException {
            super(arr);
            status = r.b();
        }
    }

    static class MicStreamStartedNotification extends RxPacket {
        MicStream stream = new MicStream();

        MicStreamStartedNotification(byte[] arr) throws UnexpectedEndOfPacketException {
            super(arr);
            stream.hostId = r.l();
            stream.deviceId = r.l();
            stream.triggerTimestamp = r.bits(48);
            stream.originHost = r.bitBool();
            stream.button = (int) r.bits(1);
            stream.triggerId = (int) r.bits(4);
            stream.recordedOffline = r.bitBool();
            stream.startedBeforeAttach = r.bitBool();
            stream.recordedSoFar = r.bits(42);
            stream.recordingCompleted = r.bitBool();
            r.bitsPadding(5);
            stream.preSkip = r.s();
            stream.params = new MicStreamParams();
            stream.hasBuzzerSound = stream.params.readSummary(r);
        }
    }

    static class MicStreamEndedNotification extends RxPacket {
        long stopTimestamp;
        long totalLength;
        int reason;
        int stopTriggerId;
        int stopButton;

        MicStreamEndedNotification(byte[] arr) throws UnexpectedEndOfPacketException {
            super(arr);
            stopTimestamp = r.bits(48);
            totalLength = r.bits(42);
            reason = (int) r.bits(4);
            stopTriggerId = (int) r.bits(4);
            stopButton = (int) r.bits(1);
            r.bitsPadding(5);
        }
    }

    static class MicDataNotification extends RxPacket {
        long droppedAudio; // 2.5 ms units
        byte[] opusPacket;

        MicDataNotification(byte[] arr, boolean withDroppedAudio) throws UnexpectedEndOfPacketException {
            super(arr);
            if (withDroppedAudio) {
                // Protobuf style varint, little endian
                int shift = 0;
                while (true) {
                    int b = r.b();
                    droppedAudio |= (long) (b & 0x7f) << shift;
                    if ((b & 0x80) == 0) {
                        break;
                    }
                    shift += 7;
                    if (shift > 56) {
                        throw new UnexpectedEndOfPacketException();
                    }
                }
            }
            opusPacket = r.ba(r.left());
        }
    }

    static class GetMicOfflineConfigResponse extends RxPacket {
        List<MicRule> rules = new ArrayList<>();

        GetMicOfflineConfigResponse(byte[] arr) throws UnexpectedEndOfPacketException {
            super(arr);
            int numRules = (int) r.bits(4);
            int numSounds = (int) r.bits(4);
            List<int[]> soundIndices = new ArrayList<>();
            for (int i = 0; i < numRules; i++) {
                MicRule rule = new MicRule();
                soundIndices.add(rule.read(r));
                rules.add(rule);
            }
            List<MicBuzzerSound> sounds = new ArrayList<>();
            for (int i = 0; i < numSounds; i++) {
                sounds.add(MicBuzzerSound.read(r));
            }
            for (int i = 0; i < numRules; i++) {
                rules.get(i).resolveSounds(soundIndices.get(i), sounds);
            }
        }
    }
}


