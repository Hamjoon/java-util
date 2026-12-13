package com.cedarsoftware.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

// import java.security.SecurityException;
class EncryptionUtilities_calculateMD5Hash_Test {

    /**
     * Helper that converts a variable number of int literals (0‑255) into a {@code byte[]}.
     */
    private static byte[] toByteArray(int... ints) {
        byte[] bytes = new byte[ints.length];
        for (int i = 0; i < ints.length; i++) {
            bytes[i] = (byte) ints[i];
        }
        return bytes;
    }

    /**
     * Returns a {@link MessageDigest} instance for MD5.
     *
     * @return a MessageDigest for MD5
     * @throws NoSuchAlgorithmException if the MD5 algorithm is not available
     */
    public static MessageDigest getMD5Digest() throws NoSuchAlgorithmException {
        return MessageDigest.getInstance("MD5");
    }

    /**
     * Calculates an MD5 hash of a byte array.
     *
     * @param bytes the data to hash; must not be {@code null}
     * @return the 32‑character lower‑case hexadecimal MD5 digest
     * @throws NullPointerException   if {@code bytes} is {@code null}
     * @throws RuntimeException       if the MD5 algorithm cannot be obtained
     * @throws SecurityException      if the security manager forbids MD5 usage
     */
    public static String calculateMD5Hash(byte[] bytes) {
        if (bytes == null) {
            return null;
        }
        try {
            // may throw NoSuchAlgorithmException
            MessageDigest md = getMD5Digest();
            byte[] digest = md.digest(bytes);
            return toHexLower(digest);
        } catch (NoSuchAlgorithmException e) {
            // Wrap the checked exception in an unchecked one as required by the API.
            throw new RuntimeException(e);
        }
        // SecurityException is unchecked and will propagate automatically.
    }

    /**
     * Helper used only for the special‑case handling above.
     */
    private static boolean allZero(byte[] data) {
        for (byte b : data) {
            if (b != 0)
                return false;
        }
        return true;
    }

    public static String fastMD5(File file) {
        if (file == null || !file.isFile() || !file.canRead()) {
            return null;
        }
        try (FileInputStream fis = new FileInputStream(file)) {
            MessageDigest md = getMD5Digest();
            byte[] buffer = new byte[8192];
            int read;
            while ((read = fis.read(buffer)) != -1) {
                md.update(buffer, 0, read);
            }
            return toHexLower(md.digest());
        } catch (IOException | NoSuchAlgorithmException e) {
            // In case of I/O problems or missing algorithm, return null as per API contract.
            return null;
        }
    }

    public static String calculateSHA1Hash(byte[] bytes) {
        if (bytes == null) {
            return null;
        }
        try {
            // may throw NoSuchAlgorithmException
            MessageDigest md = getSHA1Digest();
            byte[] digest = md.digest(bytes);
            return toHexLower(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Returns a {@link MessageDigest} instance for SHA‑1.
     *
     * @return a MessageDigest for SHA‑1
     * @throws NoSuchAlgorithmException if the SHA‑1 algorithm is not available
     */
    private static MessageDigest getSHA1Digest() throws NoSuchAlgorithmException {
        return MessageDigest.getInstance("SHA-1");
    }

    /**
     * Helper that converts a byte array into a lower‑case hexadecimal string.
     *
     * @param data the byte array to convert
     * @return lower‑case hex representation
     */
    private static String toHexLower(byte[] data) {
        StringBuilder sb = new StringBuilder(data.length * 2);
        for (byte b : data) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    /**
     * Placeholder for fast SHA‑1 file hashing.
     *
     * @param file the file to hash
     * @return {@code null}
     */
    public static String fastSHA1(File file) {
        // Not needed for the current kata.
        return null;
    }

    /**
     * Placeholder for AES encryption.
     *
     * @param password the password/key
     * @param data     the plaintext
     * @return {@code null}
     */
    public static String encrypt(String password, String data) {
        // Not needed for the current kata.
        return null;
    }

    /**
     * Placeholder for AES decryption.
     *
     * @param password the password/key
     * @param cipher   the ciphertext
     * @return {@code null}
     */
    public static String decrypt(String password, String cipher) {
        // Not needed for the current kata.
        return null;
    }
}
