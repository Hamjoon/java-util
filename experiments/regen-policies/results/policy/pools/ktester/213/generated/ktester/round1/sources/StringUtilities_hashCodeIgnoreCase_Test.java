package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Locale;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MockitoExtension.class)
class StringUtilities_hashCodeIgnoreCase_Test {

    /**
     * Holds the original value of the private flag so we can restore it after the suite.
     */
    private static boolean originalAsciiCompatibleFlag;

    /**
     * Reflective access to the private static field {@code isAsciiCompatibleLocale}.
     */
    private static Field asciiFlagField;

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Obtain the private static field once.
        asciiFlagField = StringUtilities.class.getDeclaredField("isAsciiCompatibleLocale");
        asciiFlagField.setAccessible(true);
        // Remember the original value to avoid side‑effects on other tests.
        originalAsciiCompatibleFlag = asciiFlagField.getBoolean(null);
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Each test starts with the flag set to the original value.
        asciiFlagField.setBoolean(null, originalAsciiCompatibleFlag);
    }

    @AfterAll
    static void teardownAfterAll() throws Exception {
        // Restore the original flag value.
        asciiFlagField.setBoolean(null, originalAsciiCompatibleFlag);
    }

    /**
     * Helper to force the fast (ASCII) or slow (locale‑aware) path.
     */
    private void setAsciiCompatibleFlag(boolean value) throws Exception {
        asciiFlagField.setBoolean(null, value);
    }

    @Test
    void hashCodeIgnoreCase_nullInput_returnsZero() {
        assertEquals(0, StringUtilities.hashCodeIgnoreCase(null));
    }

    @Test
    void hashCodeIgnoreCase_emptyString_returnsZero() {
        assertEquals(0, StringUtilities.hashCodeIgnoreCase(""));
    }

    @ParameterizedTest
    @ValueSource(strings = { "abc", "ABC", "AbC", "aBcDeF", "Z", "z", "HelloWorld", "12345", "!@#$%" })
    void hashCodeIgnoreCase_asciiPath_caseInsensitiveEquality(String original) throws Exception {
        // force fast path
        setAsciiCompatibleFlag(true);
        String upper = original.toUpperCase(Locale.ROOT);
        String lower = original.toLowerCase(Locale.ROOT);
        int hashUpper = StringUtilities.hashCodeIgnoreCase(upper);
        int hashLower = StringUtilities.hashCodeIgnoreCase(lower);
        int hashOriginal = StringUtilities.hashCodeIgnoreCase(original);
        assertEquals(hashOriginal, hashUpper, "Hash should be identical for original and its upper‑case form");
        assertEquals(hashOriginal, hashLower, "Hash should be identical for original and its lower‑case form");
    }

    @Test
    void hashCodeIgnoreCase_asciiPath_matchesJavaHashCodeOfLowerCase() throws Exception {
        // fast path
        setAsciiCompatibleFlag(true);
        String s = "AbCDeF123";
        // Compute expected hash using Java's String.hashCode on the lower‑cased string.
        int expected = s.toLowerCase(Locale.ROOT).hashCode();
        int actual = StringUtilities.hashCodeIgnoreCase(s);
        assertEquals(expected, actual, "Fast path should produce the same hash as Java's hashCode on the lower‑cased string");
    }

    @ParameterizedTest
    @ValueSource(strings = { // Turkish dotted I, case conversion differs by locale
    "İstanbul", // German sharp s, upper case is "SS"
    "ß", // Greek characters
    "Αθήνα", // Cyrillic
    "Привет", // CJK
    "中文", "aBcDeF" })
    void hashCodeIgnoreCase_localePath_caseInsensitiveEquality(String original) throws Exception {
        // force slow path
        setAsciiCompatibleFlag(false);
        String upper = original.toUpperCase(Locale.ROOT);
        String lower = original.toLowerCase(Locale.ROOT);
        int hashUpper = StringUtilities.hashCodeIgnoreCase(upper);
        int hashLower = StringUtilities.hashCodeIgnoreCase(lower);
        int hashOriginal = StringUtilities.hashCodeIgnoreCase(original);
        // The method uses Character.toLowerCase which is locale‑independent,
        // so the hash must be identical for any case variant.
        assertEquals(hashOriginal, hashUpper, "Hash should be identical for original and its upper‑case form (locale path)");
        assertEquals(hashOriginal, hashLower, "Hash should be identical for original and its lower‑case form (locale path)");
    }

    @Test
    void hashCodeIgnoreCase_localePath_matchesManualLowerCaseHash() throws Exception {
        // slow path
        setAsciiCompatibleFlag(false);
        // contains a character with special case mapping
        String s = "İstanbul";
        // Manually compute the hash using Character.toLowerCase for each char.
        int manualHash = 0;
        for (int i = 0; i < s.length(); i++) {
            manualHash = 31 * manualHash + Character.toLowerCase(s.charAt(i));
        }
        int actual = StringUtilities.hashCodeIgnoreCase(s);
        assertEquals(manualHash, actual, "Slow path should compute hash using Character.toLowerCase for each character");
    }

    @Test
    void hashCodeIgnoreCase_sameResultRegardlessOfFlag() throws Exception {
        String s = "MixedCASE123!";
        // Fast path
        setAsciiCompatibleFlag(true);
        int fastHash = StringUtilities.hashCodeIgnoreCase(s);
        // Slow path
        setAsciiCompatibleFlag(false);
        int slowHash = StringUtilities.hashCodeIgnoreCase(s);
        assertEquals(fastHash, slowHash, "Both execution paths must yield the same result for ASCII‑compatible strings");
    }

    /**
     * Verify that the fast path produces the exact hash values documented in the
     * JSON test cases. These values are derived from the algorithm that adds 32
     * to ASCII upper‑case characters and leaves all other characters untouched.
     */
    @ParameterizedTest
    @CsvSource({ // input, expectedHash (fast path)
    "'abc',   96354", "'ABC',   96354", "'AbC',   96354", "'Z',     122", "'123!',  1509423", "'Ä',     196", "'AÄ',    3203", "'İ',     304" })
    void hashCodeIgnoreCase_fastPath_expectedValues(String input, int expected) throws Exception {
        setAsciiCompatibleFlag(true);
        assertEquals(expected, StringUtilities.hashCodeIgnoreCase(input), "Fast‑path hash mismatch for input: \"" + input + "\"");
    }

    /**
     * Verify that the slow path yields the exact hash values documented in the
     * JSON test cases. The slow path uses {@link Character#toLowerCase(char)} for
     * every character, including non‑ASCII ones.
     */
    @ParameterizedTest
    @CsvSource({ // input, expectedHash (slow path)
    "'abc',   96354", "'ABC',   96354", "'AbC',   96354", "'Z',     122", "'123!',  1509423", "'Ä',     228", "'AÄ',    3235", "'İ',     105" })
    void hashCodeIgnoreCase_slowPath_expectedValues(String input, int expected) throws Exception {
        setAsciiCompatibleFlag(false);
        assertEquals(expected, StringUtilities.hashCodeIgnoreCase(input), "Slow‑path hash mismatch for input: \"" + input + "\"");
    }
}
