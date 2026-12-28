package io.flic.flic2libandroid;

import java.security.GeneralSecurityException;
import java.util.Arrays;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * Application level AES128-CTR for one direction of a session.
 *
 * <p>The 128-bit counter block is the block counter with the direction bit at bit 127, serialized as big endian.
 * Each packet is zero-padded to a multiple of 16 bytes before processing, so a key stream block is never used for
 * more than one packet. The block counter continues from packet to packet.</p>
 */
final class AesCtr {
    private final Cipher cipher;

    /**
     * @param key 16-byte AES key.
     * @param dirBit Direction bit, same as for signatures: {@code true} for host to button.
     */
    AesCtr(byte[] key, boolean dirBit) {
        byte[] iv = new byte[16];
        if (dirBit) {
            iv[0] = (byte) 0x80;
        }
        try {
            cipher = Cipher.getInstance("AES/CTR/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(key, 0, 16, "AES"), new IvParameterSpec(iv));
        } catch (GeneralSecurityException e) {
            throw new RuntimeException(e);
        }
    }

    /** Encrypts or decrypts a packet (opcode and data) and advances the block counter. */
    byte[] process(byte[] data) {
        // Pad to a block boundary so the cipher never keeps a partially used key stream block for the next packet
        int paddedLength = (data.length + 15) & ~15;
        if (paddedLength == 0) {
            return new byte[0];
        }
        byte[] out = cipher.update(Arrays.copyOf(data, paddedLength));
        if (out == null || out.length != paddedLength) {
            throw new IllegalStateException("Unexpected AES-CTR output length");
        }
        return Arrays.copyOf(out, data.length);
    }
}
