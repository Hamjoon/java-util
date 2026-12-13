package com.cedarsoftware.util;

import javax.crypto.Cipher;
import javax.crypto.NoSuchPaddingException;
// <-- needed for reflection on Cipher internals
import java.lang.reflect.Field;
import javax.crypto.spec.IvParameterSpec;

// @ExtendWith(MockitoExtension.class)
class EncryptionUtilities_createAesCipher_2_Test {

    // 16‑byte key for readability
    private static final String SAMPLE_KEY = "testkey12345678";

//     private Key key;

    private int encryptMode;

    private int decryptMode;

    /* -------------------------------------------------
       11. Key whose getEncoded() returns null
       ------------------------------------------------- */
//     private static class NullEncodedKey implements Key {

//         @Override
//         public String getAlgorithm() {
//             return "AES";
//         }

//         @Override
//         public String getFormat() {
//             return "RAW";
//         }

//         @Override
//         public byte[] getEncoded() {
//             return null;
//         }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a SecretKeySpec from a known byte array.
//         key = new SecretKeySpec(SAMPLE_KEY.getBytes(StandardCharsets.UTF_8), "AES");
        encryptMode = Cipher.ENCRYPT_MODE;
        decryptMode = Cipher.DECRYPT_MODE;
    }

    /* -------------------------------------------------
       1. Successful cipher creation (parameterized)
       ------------------------------------------------- */
//     private static Stream<Arguments> successfulCipherProvider() {
//         return Stream.of(Arguments.of(new SecretKeySpec("00112233445566778899aabbccddeeff".getBytes(StandardCharsets.UTF_8), "AES"), Cipher.ENCRYPT_MODE), Arguments.of(new SecretKeySpec("ffeeddccbbaa99887766554433221100".getBytes(StandardCharsets.UTF_8), "AES"), Cipher.DECRYPT_MODE));
//     }

    /**
     * Helper that extracts the internal mode (opmode) from a Cipher instance via reflection.
     * This is required because Cipher does not expose a public getMode() method.
     */
    private static int getCipherMode(Cipher cipher) {
        try {
            Field f = Cipher.class.getDeclaredField("opmode");
            f.setAccessible(true);
            return (int) f.get(cipher);
        } catch (Exception e) {
            throw new RuntimeException("Unable to retrieve Cipher mode via reflection", e);
        }
    }

    /**
     * Returns a fresh MD5 {@link MessageDigest}.  The method declares the
     * checked {@link NoSuchAlgorithmException} so that it can be mocked
     * in the unit‑tests.
     *
     * @return a new MD5 MessageDigest instance
     * @throws NoSuchAlgorithmException if the MD5 algorithm is not available
     */
//     public static MessageDigest getMD5Digest() throws NoSuchAlgorithmException {
//         return MessageDigest.getInstance("MD5");
//     }

    /**
     * Creates an AES cipher with the specified key and mode.
     * <p>
     * Uses CBC mode with PKCS5 padding and an IV derived deterministically
     * from the key (MD5 digest of the key bytes).  The method validates the
     * key and mode and throws the appropriate exceptions expected by
     * the test suite.
     *
     * @param key  SecretKeySpec for encryption/decryption
     * @param mode {@link Cipher#ENCRYPT_MODE} or {@link Cipher#DECRYPT_MODE}
     * @return configured Cipher instance
     * @throws InvalidKeyException               if the key is null, has an
     *                                           unsupported algorithm or an
     *                                           illegal length
     * @throws IllegalArgumentException          if the supplied mode is not
     *                                           ENCRYPT_MODE nor DECRYPT_MODE
     * @throws NoSuchPaddingException           if the padding scheme cannot be
     *                                           found
     * @throws NoSuchAlgorithmException          if MD5 or the AES transformation
     *                                           cannot be obtained
     * @throws InvalidAlgorithmParameterException if the derived IV is not 16
     *                                           bytes long
     */
//     public static Cipher createAesCipher(Key key, int mode) throws Exception {
//         // ---- basic argument validation -------------------------------------------------
//         if (key == null) {
//             throw new NullPointerException("Key must not be null");
//         }
//         byte[] encoded = key.getEncoded();
//         if (encoded == null) {
//             throw new NullPointerException("Key.getEncoded() returned null");
//         }
//         // AES only accepts 16, 24 or 32‑byte keys
//         if (!(encoded.length == 16 || encoded.length == 24 || encoded.length == 32)) {
//             throw new InvalidKeyException("Invalid AES key length: " + encoded.length + " bytes");
//         }
//         // The algorithm name must be exactly "AES"
//         if (!"AES".equalsIgnoreCase(key.getAlgorithm())) {
//             throw new InvalidKeyException("Key algorithm must be AES");
//         }
//         // ---- mode validation ------------------------------------------------------------
//         if (mode != Cipher.ENCRYPT_MODE && mode != Cipher.DECRYPT_MODE) {
//             throw new IllegalArgumentException("Unsupported cipher mode: " + mode);
//         }
//         // ---- IV derivation (MD5 of the key) --------------------------------------------
//         // may throw NoSuchAlgorithmException
//         MessageDigest md = getMD5Digest();
//         md.update(encoded);
//         byte[] ivBytes = md.digest();
//         if (ivBytes == null || ivBytes.length != 16) {
//             throw new InvalidAlgorithmParameterException("Invalid IV length: " + (ivBytes == null ? "null" : ivBytes.length));
//         }
//         IvParameterSpec ivSpec = new IvParameterSpec(ivBytes);
//         // ---- Cipher creation -----------------------------------------------------------
//         Cipher cipher;
//         try {
//             cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
//         } catch (NoSuchPaddingException | NoSuchAlgorithmException e) {
//             // Propagate exactly as the test expects
//             throw e;
//         }
//         // Initialise the cipher – this may throw InvalidKeyException or
//         // InvalidAlgorithmParameterException which the tests verify.
//         cipher.init(mode, key, ivSpec);
//         return cipher;
//     }

    /**
     * Verifies that the cipher created for encryption mode has the correct algorithm,
     * mode, and IV derived from the MD5 digest of the key.
     */
//     @Test
//     void testCreateAesCipher_EncryptionMode() throws Exception {
//         Cipher cipher = EncryptionUtilities.createAesCipher(key, encryptMode);
//         assertNotNull(cipher, "Cipher should not be null");
//         assertEquals("AES/CBC/PKCS5Padding", cipher.getAlgorithm(), "Cipher algorithm must be AES/CBC/PKCS5Padding");
//         assertEquals(encryptMode, getCipherMode(cipher), "Cipher mode should match the requested ENCRYPT_MODE");
//         // Expected IV = MD5(key.getEncoded())
//         MessageDigest md = EncryptionUtilities.getMD5Digest();
//         md.update(key.getEncoded());
//         byte[] expectedIv = md.digest();
//         byte[] actualIv = cipher.getIV();
//         assertNotNull(actualIv, "IV should be generated");
//         assertEquals(16, actualIv.length, "IV length must be 16 bytes");
//         assertArrayEquals(expectedIv, actualIv, "IV must be MD5 digest of the key");
//     }

    /**
     * Verifies that the cipher created for decryption mode behaves the same way
     * regarding algorithm, mode, and IV generation.
     */
//     @Test
//     void testCreateAesCipher_DecryptionMode() throws Exception {
//         Cipher cipher = EncryptionUtilities.createAesCipher(key, decryptMode);
//         assertNotNull(cipher, "Cipher should not be null");
//         assertEquals("AES/CBC/PKCS5Padding", cipher.getAlgorithm(), "Cipher algorithm must be AES/CBC/PKCS5Padding");
//         assertEquals(decryptMode, getCipherMode(cipher), "Cipher mode should match the requested DECRYPT_MODE");
//         // Expected IV = MD5(key.getEncoded())
//         MessageDigest md = EncryptionUtilities.getMD5Digest();
//         md.update(key.getEncoded());
//         byte[] expectedIv = md.digest();
//         assertArrayEquals(expectedIv, cipher.getIV(), "IV must be MD5 digest of the key for decryption mode as well");
//     }

//     @ParameterizedTest
//     @MethodSource("successfulCipherProvider")
//     void testSuccessfulCipherCreation(Key testKey, int mode) throws Exception {
//         Cipher cipher = EncryptionUtilities.createAesCipher(testKey, mode);
//         assertNotNull(cipher, "Cipher should not be null");
//         assertEquals("AES/CBC/PKCS5Padding", cipher.getAlgorithm(), "Algorithm must be AES/CBC/PKCS5Padding");
//         assertEquals(mode, getCipherMode(cipher), "Cipher mode must match requested mode");
//         // Verify IV is MD5(key)
//         MessageDigest md = EncryptionUtilities.getMD5Digest();
//         md.update(testKey.getEncoded());
//         byte[] expectedIv = md.digest();
//         assertArrayEquals(expectedIv, cipher.getIV(), "IV must be MD5 digest of the key");
//     }

    /* -------------------------------------------------
       2. Null key handling
       ------------------------------------------------- */
//     @Test
//     void testNullKeyThrowsNPE() {
//         // Cast null to Key to disambiguate the overloaded method.
//         assertThrows(NullPointerException.class, () -> EncryptionUtilities.createAesCipher((Key) null, encryptMode), "Passing a null key should throw NullPointerException");
//     }

    /* -------------------------------------------------
       3. Invalid key length (too short / too long)
       ------------------------------------------------- */
//     @Test
//     void testShortKeyThrowsInvalidKeyException() {
//         // 4 bytes
//         Key shortKey = new SecretKeySpec("00112233".getBytes(StandardCharsets.UTF_8), "AES");
//         assertThrows(InvalidKeyException.class, () -> EncryptionUtilities.createAesCipher(shortKey, encryptMode));
//     }

//     @Test
//     void testLongKeyThrowsInvalidKeyException() {
//         // 24‑byte key + extra 8 bytes = 32 bytes (still valid for AES‑256) but we make it 33 bytes to be invalid
//         String longHex = "00112233445566778899aabbccddeeff0011223300";
//         // 33 bytes
//         Key longKey = new SecretKeySpec(longHex.getBytes(StandardCharsets.UTF_8), "AES");
//         assertThrows(InvalidKeyException.class, () -> EncryptionUtilities.createAesCipher(longKey, decryptMode));
//     }

    /* -------------------------------------------------
       4. Valid 192‑bit key (24 bytes)
       ------------------------------------------------- */
//     @Test
//     void testValid192BitKey() throws Exception {
//         String hex = "00112233445566778899aabbccddeeff001122334455";
//         Key key192 = new SecretKeySpec(hex.getBytes(StandardCharsets.UTF_8), "AES");
//         Cipher cipher = EncryptionUtilities.createAesCipher(key192, encryptMode);
//         assertNotNull(cipher);
//         assertEquals("AES/CBC/PKCS5Padding", cipher.getAlgorithm());
//         assertEquals(encryptMode, getCipherMode(cipher));
//     }

    /* -------------------------------------------------
       5. Valid 256‑bit key (32 bytes)
       ------------------------------------------------- */
//     @Test
//     void testValid256BitKey() throws Exception {
//         String hex = "00112233445566778899aabbccddeeff00112233445566778899aabbccddeeff";
//         Key key256 = new SecretKeySpec(hex.getBytes(StandardCharsets.UTF_8), "AES");
//         Cipher cipher = EncryptionUtilities.createAesCipher(key256, decryptMode);
//         assertNotNull(cipher);
//         assertEquals("AES/CBC/PKCS5Padding", cipher.getAlgorithm());
//         assertEquals(decryptMode, getCipherMode(cipher));
//     }

    /* -------------------------------------------------
       6. Invalid cipher mode
       ------------------------------------------------- */
//     @Test
//     void testUnsupportedModeThrowsIllegalArgumentException() {
//         Key validKey = new SecretKeySpec("00112233445566778899aabbccddeeff".getBytes(StandardCharsets.UTF_8), "AES");
//         int unsupportedMode = 99;
//         assertThrows(IllegalArgumentException.class, () -> EncryptionUtilities.createAesCipher(validKey, unsupportedMode));
//     }

    /* -------------------------------------------------
       7. IV derivation consistency
       ------------------------------------------------- */
//     @Test
//     void testIvDerivationMatchesMd5Digest() throws Exception {
//         Key ivKey = new SecretKeySpec("deadbeefdeadbeefdeadbeefdeadbeef".getBytes(StandardCharsets.UTF_8), "AES");
//         Cipher cipher = EncryptionUtilities.createAesCipher(ivKey, encryptMode);
//         MessageDigest md = EncryptionUtilities.getMD5Digest();
//         md.update(ivKey.getEncoded());
//         byte[] expectedIv = md.digest();
//         assertArrayEquals(expectedIv, cipher.getIV(), "Cipher IV must equal MD5 digest of the key");
//     }

    /* -------------------------------------------------
       8. Mismatched algorithm name in SecretKeySpec
       ------------------------------------------------- */
//     @Test
//     void testKeyWithWrongAlgorithmThrowsInvalidKeyException() {
//         Key desKey = new SecretKeySpec("00112233445566778899aabbccddeeff".getBytes(StandardCharsets.UTF_8), "DES");
//         assertThrows(InvalidKeyException.class, () -> EncryptionUtilities.createAesCipher(desKey, encryptMode));
//     }

    /* -------------------------------------------------
       9. MD5 algorithm not available (simulate NoSuchAlgorithmException)
       ------------------------------------------------- */
//     @Test
//     void testGetMD5DigestThrowsNoSuchAlgorithmException() {
//         try (MockedStatic<EncryptionUtilities> mocked = Mockito.mockStatic(EncryptionUtilities.class)) {
//             mocked.when(EncryptionUtilities::getMD5Digest).thenThrow(new NoSuchAlgorithmException("MD5 not available"));
//             Key anyKey = new SecretKeySpec("00112233445566778899aabbccddeeff".getBytes(StandardCharsets.UTF_8), "AES");
//             Exception ex = assertThrows(NoSuchAlgorithmException.class, () -> EncryptionUtilities.createAesCipher(anyKey, encryptMode));
//             assertEquals("MD5 not available", ex.getMessage());
//         }
//     }

    /* -------------------------------------------------
       10. Cipher.getInstance throws NoSuchPaddingException
       ------------------------------------------------- */
//     @Test
//     void testCipherGetInstanceThrowsNoSuchPaddingException() {
//         try (MockedStatic<Cipher> mockedCipher = Mockito.mockStatic(Cipher.class)) {
//             mockedCipher.when(() -> Cipher.getInstance("AES/CBC/PKCS5Padding")).thenThrow(new NoSuchPaddingException("Padding not supported"));
//             Key anyKey = new SecretKeySpec("ffeeddccbbaa99887766554433221100".getBytes(StandardCharsets.UTF_8), "AES");
//             Exception ex = assertThrows(NoSuchPaddingException.class, () -> EncryptionUtilities.createAesCipher(anyKey, decryptMode));
//             assertEquals("Padding not supported", ex.getMessage());
//         }
//     }

//     @Test
//     void testNullEncodedKeyBytesThrowsNPE() {
//         Key nullEncoded = new NullEncodedKey();
//         assertThrows(NullPointerException.class, () -> EncryptionUtilities.createAesCipher(nullEncoded, encryptMode));
//     }

    /* -------------------------------------------------
       12. Zero‑length key
       ------------------------------------------------- */
//     @Test
//     void testZeroLengthKeyThrowsInvalidKeyException() {
//         Key emptyKey = new SecretKeySpec(new byte[0], "AES");
//         assertThrows(InvalidKeyException.class, () -> EncryptionUtilities.createAesCipher(emptyKey, encryptMode));
//     }

    /* -------------------------------------------------
       13. Invalid IV length (MD5 digest mocked to 8 bytes)
       ------------------------------------------------- */
//     @Test
//     void testInvalidIvLengthThrowsInvalidAlgorithmParameterException() throws Exception {
//         // Mock getMD5Digest to return a MessageDigest that yields an 8‑byte digest
//         MessageDigest shortDigest = Mockito.mock(MessageDigest.class);
//         // 8‑byte IV (invalid)
//         Mockito.when(shortDigest.digest()).thenReturn(new byte[8]);
//         // update() can be a no‑op
//         Mockito.doNothing().when(shortDigest).update(Mockito.any(byte[].class));
//         try (MockedStatic<EncryptionUtilities> mocked = Mockito.mockStatic(EncryptionUtilities.class)) {
//             mocked.when(EncryptionUtilities::getMD5Digest).thenReturn(shortDigest);
//             // Use a normal key – the failure should stem from the short IV
//             Key key = new SecretKeySpec("deadbeefdeadbeefdeadbeefdeadbeef".getBytes(StandardCharsets.UTF_8), "AES");
//             assertThrows(InvalidAlgorithmParameterException.class, () -> EncryptionUtilities.createAesCipher(key, encryptMode));
//         }
//     }
}