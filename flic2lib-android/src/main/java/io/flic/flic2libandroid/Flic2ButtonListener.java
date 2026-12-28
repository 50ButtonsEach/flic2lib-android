package io.flic.flic2libandroid;

/**
 * Flic 2 button listener.
 *
 * <p>This class should be overridden in order to get callbacks.</p>
 *
 * <p>This class also defines error codes used in {@link #onFailure(Flic2Button, int, int)} and {@link Flic2ScanCallback#onComplete(int, int, Flic2Button)}.</p>
 */
public class Flic2ButtonListener {
    /**
     * Failure indicating that app credentials are not matching and the button therefore denied a pairing attempt to us.
     */
    public static final int FAILURE_APP_CREDENTIALS_NOT_MATCHING_DENIED_BY_BUTTON = 10;

    /**
     * Failure indicating that we denied the button's app credentials, since they don't match ours.
     */
    public static final int FAILURE_APP_CREDENTIALS_NOT_MATCHING_DENIED_BY_APP = 11;

    /**
     * Failure indicating the verification attempt didn't pass genuineness check.
     *
     * This will include a subcode.
     */
    public static final int FAILURE_GENUINE_CHECK_FAILED = 12;

    /**
     * Subcode indicating the button's certificate is for a different Bluetooth device address than the one we are connected to.
     */
    public static final int FAILURE_GENUINE_CHECK_FAILED_SUBCODE_UNEXPECTED_BD_ADDR = 0;

    /**
     * Subcode indicating the button's certificate wasn't properly signed by Shortcut Labs.
     */
    public static final int FAILURE_GENUINE_CHECK_FAILED_SUBCODE_INVALID_CERTIFICATE = 1;

    /**
     * Subcode indicating that the button couldn't validate our verifier.
     */
    public static final int FAILURE_GENUINE_CHECK_FAILED_SUBCODE_INVALID_VERIFIER = 2;

    /**
     * Subcode indicating that we couldn't verify data supposed to be signed by the button's certificate.
     */
    public static final int FAILURE_GENUINE_CHECK_FAILED_SUBCODE_INVALID_CALCULATED_SIGNATURE = 3;

    /**
     * Subcode indicating that the X25519 public key the button sent in a quick verify didn't match the stored one.
     */
    public static final int FAILURE_GENUINE_CHECK_FAILED_SUBCODE_PUBLIC_KEY_MISMATCH = 4;

    /**
     * Failure indicating that for an already paired button, verification of the button failed.
     */
    public static final int FAILURE_QUICK_VERIFY_SIGNATURE_MISMATCH = 13;

    /**
     * Failure indicating that a packet was not signed correctly.
     */
    public static final int FAILURE_PACKET_SIGNATURE_MISMATCH = 14;

    /**
     * Failure indicating that too many apps on this device are already communicating with the button.
     */
    public static final int FAILURE_TOO_MANY_APPS_CONNECTED = 15;

    /**
     * Failure indicating that the GATT DB didn't match the Flic 2 specification.
     *
     * <p>This might indicate a buggy Android Bluetooth stack.</p>
     */
    public static final int FAILURE_SERVICE_DISCOVERY_UNEXPECTED_GATT_DB = 16;

    /**
     * Failure indicating that Android couldn't initiate a connection attempt.
     *
     * <p>This usually happens when too many Bluetooth devices are connected to the device or due to some internal Android bug.
     * Subcode might be set to Android's status code.</p>
     */
    public static final int FAILURE_GATT_CONNECT_ANDROID_ERROR = 17;

    /**
     * Failure indicating that the button failed the full verify process and sent an unknown result code.
     *
     * <p>The raw unknown result code is included as subcode.</p>
     */
    public static final int FAILURE_FULL_VERIFY_FAILED_WITH_UNKNOWN_RESULT_CODE = 18;

    /**
     * Failure indicating that the requested security features (application level AES-CTR or x25519 quick verify)
     * were not applied although the button's last known firmware supports them, which indicates a downgrade attack.
     *
     * <p>This will include a subcode.</p>
     */
    public static final int FAILURE_SECURITY_NEGOTIATION_FAILED = 19;

    /**
     * Subcode indicating that the button didn't apply the requested AES-CTR encryption.
     */
    public static final int FAILURE_SECURITY_NEGOTIATION_FAILED_SUBCODE_AES_NOT_APPLIED = 0;

    /**
     * Subcode indicating that the button didn't apply the requested x25519 quick verify.
     */
    public static final int FAILURE_SECURITY_NEGOTIATION_FAILED_SUBCODE_X25519_NOT_APPLIED = 1;

    /**
     * Subcode indicating that the negotiated MTU is too small for an x25519 quick verify request although a large
     * MTU was offered.
     */
    public static final int FAILURE_SECURITY_NEGOTIATION_FAILED_SUBCODE_MTU_TOO_SMALL = 2;

    /**
     * Subcode indicating that the button applied encryption that was not requested.
     */
    public static final int FAILURE_SECURITY_NEGOTIATION_FAILED_SUBCODE_UNEXPECTED_ENCRYPTION = 3;

    /**
     * Failure that can only happen during scan when the button is not in pairable mode.
     *
     * <p>This usually happens when the button was initially held down 6 seconds and had entered pairable mode,
     * but time has passed so that when we initiated the pairing attempt, the button had already exited pairable mode.</p>
     */
    public static final int FAILURE_BUTTON_NOT_IN_PAIRABLE_MODE = 50;


    /**
     * Connection event handler.
     *
     * <p>Called after a connection from the Flic button to the device has
     * completed. When ready, {@link #onReady(Flic2Button, long)} will be called.</p>
     *
     * @param button The {@link Flic2Button} that fired the event.
     */
    public void onConnect(Flic2Button button) {
    }

    /**
     * Connection on ready event handler.
     *
     * <p>Called after a connection from the Flic button to the device has
     * completed and the button is verified and ready to use.</p>
     *
     * <p>The timestamp is mainly used to calculate how old queued events are, that will be sent shortly after this callback.</p>
     *
     * @param button The {@link Flic2Button} that fired the event.
     * @param timestamp Timestamp in milliseconds since the button booted when the button became ready.
     */
    public void onReady(Flic2Button button, long timestamp) {
    }

    /**
     * Disconnection event handler.
     *
     * <p>Called after the Flic button has disconnected for any reason.
     * Unless {@link Flic2Button#disconnectOrAbortPendingConnection()} has been called,
     * a new connection attempt will automatically be made.</p>
     *
     * @param button The {@link Flic2Button} that fired the event.
     */
    public void onDisconnect(Flic2Button button) {
    }

    /**
     * Button unpaired handler.
     *
     * <p>Called when our pairing does not exist anymore in the button,
     * for example due to factory reset. The user has to scan and pair the button again.
     * The button is now also removed from the manager.</p>
     *
     * @param button The {@link Flic2Button} that fired the event.
     */
    public void onUnpaired(Flic2Button button) {
    }

    /**
     * Failure handler.
     *
     * <p>Called when a the connection has been aborted. See {@link Flic2ButtonListener} for a list of error codes.</p>
     *
     * <p>A new attempt will be made again at some later point in time automatically, unless you call {@link Flic2Button#disconnectOrAbortPendingConnection()}.</p>
     *
     * @param button The {@link Flic2Button} that fired the event.
     * @param errorCode the error code
     * @param subCode the sub code
     */
    public void onFailure(Flic2Button button, int errorCode, int subCode) {
    }

    /**
     * Name updated handler.
     *
     * <p>Called when the name has been updated by another app.</p>
     *
     * @param button The {@link Flic2Button} that fired the event.
     * @param newName The new name.
     */
    public void onNameUpdated(Flic2Button button, String newName) {
    }


    /**
     * Called when a firmware version check to the Flic 2 backend has been made.
     *
     * @param button        The {@link Flic2Button} that fired the event.
     * @param checkSuccess  The request to the backend succeeded
     * @param hasNewVersion The result indicates that the button shall update to a new version
     */
    public void onFirmwareVersionCheckComplete(Flic2Button button, boolean checkSuccess, boolean hasNewVersion) {
    }

    /**
     * Firmware version was updated.
     *
     * <p>Called when the button has reported another version than was knew before.</p>
     *
     * @param button     The {@link Flic2Button} that fired the event.
     * @param newVersion The new version.
     */
    public void onFirmwareVersionUpdated(Flic2Button button, int newVersion) {
    }

    /**
     * Battery level was updated.
     *
     * <p>Usually called shortly after {@link #onReady(Flic2Button, long)} and then every third hour,
     * as long as the button stays connected.</p>
     *
     * @param button The {@link Flic2Button} that fired the event.
     * @param level A non-null {@link BatteryLevel} object
     */
    public void onBatteryLevelUpdated(Flic2Button button, BatteryLevel level) {
    }

    /**
     * Button up/down handler.
     *
     * <p>Called after the button has been pressed or released.</p>
     *
     * <p>One of isUp and isDown will be true, the other will be false.</p>
     *
     * @param button The {@link Flic2Button} that fired the event.
     * @param wasQueued true if the event happened before the connection was established
     * @param lastQueued true if this is the last queued event
     * @param timestamp when the event occurred in milliseconds, relative to button boot
     * @param isUp   true if it was released
     * @param isDown true if it was pressed
     */
    public void onButtonUpOrDown(Flic2Button button, boolean wasQueued, boolean lastQueued, long timestamp, boolean isUp, boolean isDown) {
    }

    /**
     * Button click/hold handler.
     *
     * <p>Used to distinguish between click and hold.</p>
     *
     * <p>Click will be fired when the button is released if it was pressed for maximum 1 second.
     * Otherwise, hold will be fired 1 second after the button was pressed. Click will then not be fired upon release.</p>
     *
     * <p>One of isClick and isHold will be true, the other will be false.</p>
     *
     * @param button  The {@link Flic2Button} that fired the event.
     * @param wasQueued true if the event happened before the connection was established
     * @param lastQueued true if this is the last queued event
     * @param timestamp when the event occurred in milliseconds, relative to button boot
     * @param isClick true if it was clicked
     * @param isHold  true if it was held
     */
    public void onButtonClickOrHold(Flic2Button button, boolean wasQueued, boolean lastQueued, long timestamp, boolean isClick, boolean isHold) {
    }

    /**
     * Button single/double click handler.
     *
     * <p>Used to distinguish between single and double click.</p>
     *
     * <p>Double click will be fired if the time between two button down events was at most 0.5 seconds.
     * The double click event will then be fired upon button release.
     * If the time was more than 0.5 seconds, a single click event will be fired;
     * either directly upon button release if the button was down for more than 0.5 seconds,
     * or after 0.5 seconds if the button was down for less than 0.5 seconds.</p>
     *
     * <p>One of isSingleClick and isDoubleClick will be true, the other will be false.</p>
     *
     * <p>Note: Three fast consecutive clicks means one double click and then one single click.
     * Four fast consecutive clicks means two double clicks.</p>
     *
     * @param button        The {@link Flic2Button} that fired the event.
     * @param wasQueued true if the event happened before the connection was established
     * @param lastQueued true if this is the last queued event
     * @param timestamp when the event occurred in milliseconds, relative to button boot
     * @param isSingleClick true if it was a single click
     * @param isDoubleClick true if it was a double click
     */
    public void onButtonSingleOrDoubleClick(Flic2Button button, boolean wasQueued, boolean lastQueued, long timestamp, boolean isSingleClick, boolean isDoubleClick) {
    }

    /**
     * Button single/double click handler.
     *
     * <p>Used to distinguish between single click, double click and hold.</p>
     *
     * <p>If the time between the first button down and button up event was more than 1 second,
     * a hold event will be fired.</p>
     *
     * <p>Else, double click will be fired if the time between two button down events was at most 0.5 seconds.
     * The double click event will then be fired upon button release.
     * If the time was more than 0.5 seconds, a single click event will be fired;
     * either directly upon button release if the button was down for more than 0.5 seconds,
     * or after 0.5 seconds if the button was down for less than 0.5 seconds.</p>
     *
     * <p>One of isHold, isSingleClick and isDoubleClick will be true, the other ones will be false.</p>
     *
     * <p>Note: Three fast consecutive clicks means one double click and then one single click.
     * Four fast consecutive clicks means two double clicks.</p>
     *
     * @param button        The {@link Flic2Button} that fired the event.
     * @param wasQueued true if the event happened before the connection was established
     * @param lastQueued true if this is the last queued event
     * @param timestamp when the event occurred in milliseconds, relative to button boot
     * @param isSingleClick true if it was a single click
     * @param isDoubleClick true if it was a double click
     * @param isHold        true if it was a hold
     */
    public void onButtonSingleOrDoubleClickOrHold(Flic2Button button, boolean wasQueued, boolean lastQueued, long timestamp, boolean isSingleClick, boolean isDoubleClick, boolean isHold) {
    }

    /**
     * Generic button event handler.
     *
     * <p>This handler can be used as an alternative to {@link #onButtonUpOrDown(Flic2Button, boolean, boolean, long, boolean, boolean)},
     * {@link #onButtonClickOrHold(Flic2Button, boolean, boolean, long, boolean, boolean)},
     * {@link #onButtonSingleOrDoubleClick(Flic2Button, boolean, boolean, long, boolean, boolean)} and
     * {@link #onButtonSingleOrDoubleClickOrHold(Flic2Button, boolean, boolean, long, boolean, boolean, boolean)}
     * when more information about the event is needed. For Flic Duo, this handler also contains events and
     * information not exposed by the other methods, and must be used to receive events for the small button.</p>
     *
     * @param button The {@link Flic2Button} that fired the event.
     * @param event The {@link Flic2ButtonEvent} that was fired.
     */
    public void onButtonEvent(Flic2Button button, Flic2ButtonEvent event) {
    }

    /**
     * All queued button events processed handler.
     *
     * <p>Emitted after all queued button events have been emitted, or immediately after {@link #onReady(Flic2Button, long)} if there are no queued events.</p>
     *
     * @param button The {@link Flic2Button} that fired the event.
     */
    public void onAllQueuedButtonEventsProcessed(Flic2Button button) {
    }

    /**
     * Push twist notifications for Flic Duo.
     *
     * <p>This event is emitted continuously when the push twist feature has been activated (see {@link Flic2Button#enableDuoPushTwist(boolean, boolean)}.</p>
     *
     * @param buttonInfo An array of always two {@link FlicDuoPushTwistNotificationButtonInfo} objects. The first corresponds to the big button and the second to the small button.
     *                   If the push twist feature has not been enabled for one particular button, the corresponding object will contain {@code false} for every field.
     * @param angleDiff The angle difference since the previous value (can be negative). A full rotation (360 degrees) corresponds to the value 65536.
     */
    public void onDuoPushTwistNotification(FlicDuoPushTwistNotificationButtonInfo[] buttonInfo, int angleDiff) {
    }

    /**
     * Accelerometer streaming samples handler.
     *
     * <p>This event is emitted continuously when the accelerometer streaming feature has been activated,
     * conditionally only while pressed according to the configuration (see {@link Flic2Button#enableAccelerometerStreaming(AccelerometerStreamingConfig, EnableAccelerometerStreamingCallback)}).</p>
     *
     * @param dataPoints An array of samples.
     */
    public void onAccelerometerStreamingData(AccelerometerDataPoint[] dataPoints) {
    }

    /**
     * Fall detection event handler.
     *
     * <p>Triggered whenever a fall is detected. The {@link FallDetectionEvent#STATE_TRIGGERED} event will first be triggered for a specific fall,
     * followed by the {@link FallDetectionEvent#STATE_PRE_FALL_DATA_COLLECTED} and {@link FallDetectionEvent#STATE_COMPLETED} events.</p>
     *
     * <p>The {@link FallDetectionEvent#getPreFallAccelerometerData()} will only be populated with a non-zero array once {@link FallDetectionEvent#STATE_PRE_FALL_DATA_COLLECTED} has been emitted.
     * Similarly, {@link FallDetectionEvent#getPostFallAccelerometerData()} will only be populated with a non-zero array once {@link FallDetectionEvent#STATE_COMPLETED} has been emitted.</p>
     *
     * <p>If the Bluetooth connection drops, or the fall detection is disabled or restarted,
     * it is possible that the subsequent {@link FallDetectionEvent#STATE_PRE_FALL_DATA_COLLECTED}
     * and/or {@link FallDetectionEvent#STATE_COMPLETED} events might never arrive
     * after the {@link FallDetectionEvent#STATE_TRIGGERED} has been emitted.</p>
     *
     * @param event An event that indicates the progress of the collection of data from the fall event.
     */
    public void onFallDetectionUpdated(FallDetectionEvent event) {
    }

    /**
     * Mic stream started.
     *
     * <p>Emitted when the button announces a stream. This happens when a stream starts, and also when the mic gets
     * attached (see {@link Flic2Button#micConfigure}) and streams with undelivered data are replayed.</p>
     *
     * <p>All subsequent {@link #onMicStreamData} events, until {@link #onMicStreamEnded}, belong to this stream. If the
     * connection is lost or the mic is detached before that, no {@link #onMicStreamEnded} is emitted for this object.
     * Instead, when the mic is attached again, the stream is announced again with a new {@link MicStream} object. Use
     * {@link MicStream#getDeviceDefinedId()} to match it with the previous one.</p>
     *
     * @param button The {@link Flic2Button} that fired the event.
     * @param stream The stream.
     */
    public void onMicStreamStarted(Flic2Button button, MicStream stream) {
    }

    /**
     * Mic stream data.
     *
     * <p>Contains one Opus packet (RFC 6716 section 3), possibly with multiple frames. Received audio is acknowledged
     * automatically by the library.</p>
     *
     * <p>If {@code droppedAudio} is non-zero for the first packet received for this stream on this connection, the stream is
     * resumed from a later position (e.g. after a reconnect). The decoder should then not perform packet loss concealment, but
     * instead be fed with the actual packets and discard the first 80 ms of output (pre-roll). If the first packet starts at
     * position 0, {@link MicStream#getPreSkip()} samples should be discarded instead. For later packets, non-zero
     * {@code droppedAudio} indicates a gap that should be filled using packet loss concealment.</p>
     *
     * <p>Audio received before a disconnect may be received again when the stream is announced again after a reconnect.
     * Discard such duplicate audio by position.</p>
     *
     * @param button The {@link Flic2Button} that fired the event.
     * @param stream The stream the data belongs to.
     * @param position Stream position (2.5 ms units) of the start of this Opus packet, i.e. after the dropped audio.
     * @param droppedAudio Length of dropped audio (2.5 ms units) immediately preceding this Opus packet.
     * @param opusPacket The Opus packet.
     */
    public void onMicStreamData(Flic2Button button, MicStream stream, long position, long droppedAudio, byte[] opusPacket) {
    }

    /**
     * Mic stream ended.
     *
     * <p>The stream is complete. The end reason and total length are available in the {@link MicStream} object.</p>
     *
     * @param button The {@link Flic2Button} that fired the event.
     * @param stream The stream.
     */
    public void onMicStreamEnded(Flic2Button button, MicStream stream) {
    }

    /**
     * Mic detached.
     *
     * <p>Emitted when another logical connection (e.g. another app on this device) attached the mic. No more mic audio will
     * be delivered to this app until it attaches again with {@link Flic2Button#micConfigure} or
     * {@link Flic2Button#micStart}.</p>
     *
     * @param button The {@link Flic2Button} that fired the event.
     */
    public void onMicDetached(Flic2Button button) {
    }
}
