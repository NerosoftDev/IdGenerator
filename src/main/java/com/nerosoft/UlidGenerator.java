package com.nerosoft;

import java.util.random.RandomGenerator;

public class UlidGenerator {
    private static final String CROCKFORD_BASE32 = "0123456789ABCDEFGHJKMNPQRSTVWXYZ";

    private static final RandomGenerator RANDOM_GENERATOR = RandomGenerator.getDefault();

    public static String generate() {
        var timestampBytes = getTimestamp();
        var randomBytes = getRandom();

        var ulid = new StringBuilder();
        var ulidBytes = new byte[16];
        System.arraycopy(timestampBytes, 0, ulidBytes, 0, timestampBytes.length);
        System.arraycopy(randomBytes, 0, ulidBytes, timestampBytes.length, randomBytes.length);

        for(byte b : ulidBytes) {
            ulid.append(CROCKFORD_BASE32.charAt((b >> 3) & 0x1F));
            ulid.append(CROCKFORD_BASE32.charAt(b & 0x1F));
        }

        return ulid.toString();
    }

    private static byte[] getTimestamp() {
        // Get UTC time in milliseconds
        var timestamp = System.currentTimeMillis();
        var timestampBytes = new byte[6];
        for (int i = 5; i >= 0; i--) {
            timestampBytes[i] = (byte) (timestamp & 0xFF);
            timestamp >>= 8;
        }

        // check IsLittleEndian
        if (java.nio.ByteOrder.nativeOrder().equals(java.nio.ByteOrder.LITTLE_ENDIAN)) {
            // reverse timestampBytes
            for (int i = 0; i < timestampBytes.length / 2; i++) {
                byte temp = timestampBytes[i];
                timestampBytes[i] = timestampBytes[timestampBytes.length - i - 1];
                timestampBytes[timestampBytes.length - i - 1] = temp;
            }
        }

        var result = new byte[16];
        System.arraycopy(timestampBytes, 0, result, 0, timestampBytes.length);
        return result;
    }

    private static byte[] getRandom() {
        var randomBytes = new byte[10];
        RANDOM_GENERATOR.nextBytes(randomBytes);
        return randomBytes;
    }


}
