package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_setMaxCacheLengthString_Test {

    /**
     * Reset the static configuration to its default after each test to avoid side effects.
     */
    @AfterEach
    void teardownAfterEach() {
        // The default maximum cache length defined by the library is 100.
        CaseInsensitiveMap.setMaxCacheLengthString(100);
    }

    private static int getCacheLength() {
        try {
            Field f = CaseInsensitiveMap.class.getDeclaredField("maxCacheLengthString");
            f.setAccessible(true);
            return (int) f.get(null);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Unable to access maxCacheLengthString field", e);
        }
    }

    private static Stream<Arguments> validLengthProvider() {
        return Stream.of(Arguments.of(10, 10), Arguments.of(100, 100), Arguments.of(5000, 5000));
    }

    private static Stream<Arguments> invalidLengthProvider() {
        return Stream.of(Arguments.of(9), Arguments.of(0), Arguments.of(-5), // Integer.MIN_VALUE
        Arguments.of(-2147483648));
    }

    @Test
    void setValidLengthDoesNotThrow() {
        // Lengths equal to or greater than 10 are accepted.
        assertDoesNotThrow(() -> CaseInsensitiveMap.setMaxCacheLengthString(10), "Setting length to the minimum allowed (10) should not throw.");
        assertDoesNotThrow(() -> CaseInsensitiveMap.setMaxCacheLengthString(50), "Setting length to a typical value (50) should not throw.");
        assertDoesNotThrow(() -> CaseInsensitiveMap.setMaxCacheLengthString(200), "Setting length to a large value (200) should not throw.");
    }

    @Test
    void settingValidLengthMultipleTimesIsIdempotent() {
        // Call the method several times with different valid values.
        assertDoesNotThrow(() -> CaseInsensitiveMap.setMaxCacheLengthString(100));
        assertDoesNotThrow(() -> CaseInsensitiveMap.setMaxCacheLengthString(150));
        assertDoesNotThrow(() -> CaseInsensitiveMap.setMaxCacheLengthString(150), "Repeatedly setting the same valid value should not cause an error.");
        assertDoesNotThrow(() -> CaseInsensitiveMap.setMaxCacheLengthString(250));
    }

    @Test
    void setInvalidLengthThrowsException() {
        // Any value below 10 must cause an IllegalArgumentException.
        assertThrows(IllegalArgumentException.class, () -> CaseInsensitiveMap.setMaxCacheLengthString(9), "Length 9 is below the minimum and should throw.");
        assertThrows(IllegalArgumentException.class, () -> CaseInsensitiveMap.setMaxCacheLengthString(0), "Length 0 is invalid and should throw.");
        assertThrows(IllegalArgumentException.class, () -> CaseInsensitiveMap.setMaxCacheLengthString(-5), "Negative lengths are invalid and should throw.");
    }

    @Test
    void mapOperatesCorrectlyAfterChangingCacheLength() {
        // Change the cache length to a value larger than the default.
        CaseInsensitiveMap.setMaxCacheLengthString(200);
        // Build a very long string key (150 characters) – longer than the default cache limit (100)
        // but shorter than the new limit (200). The map should still store and retrieve it correctly.
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 150; i++) {
            sb.append('a');
        }
        String longKey = sb.toString();
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put(longKey, "value");
        // Retrieval must be case‑insensitive; using a different case should still work.
        assertEquals("value", map.get(longKey.toUpperCase()), "Map should retrieve the value for a long key irrespective of case.");
        // Verify that a short key also works as expected.
        map.put("Short", "s");
        assertEquals("s", map.get("short"));
    }

    @ParameterizedTest(name = "[{index}] set length = {0}")
    @MethodSource("validLengthProvider")
    void validLengthSettings(int inputLength, int expectedStored) {
        assertDoesNotThrow(() -> CaseInsensitiveMap.setMaxCacheLengthString(inputLength), "Setting a valid length must not throw.");
        assertEquals(expectedStored, getCacheLength(), "Static field should reflect the newly set length.");
    }

    @ParameterizedTest(name = "[{index}] set invalid length = {0}")
    @MethodSource("invalidLengthProvider")
    void invalidLengthSettings(int invalidLength) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> CaseInsensitiveMap.setMaxCacheLengthString(invalidLength), "Invalid lengths must cause IllegalArgumentException.");
        assertEquals("Max cache String length must be at least 10.", ex.getMessage(), "Exception message must match the specification.");
        // Ensure the static field was NOT changed (should stay at default 100 because @AfterEach resets it,
        // but we also verify it hasn't been altered by this call).
        assertEquals(100, getCacheLength(), "Static field must remain unchanged after a failed call.");
    }

    @Test
    void justAboveMinimum() {
        int length = 11;
        assertDoesNotThrow(() -> CaseInsensitiveMap.setMaxCacheLengthString(length));
        assertEquals(length, getCacheLength(), "Length just above the minimum should be accepted.");
    }

    @Test
    void upperBoundary() {
        int max = Integer.MAX_VALUE;
        assertDoesNotThrow(() -> CaseInsensitiveMap.setMaxCacheLengthString(max));
        assertEquals(max, getCacheLength(), "Integer.MAX_VALUE should be stored without error.");
    }

    @Test
    void largeValid() {
        int length = 1_000_000;
        assertDoesNotThrow(() -> CaseInsensitiveMap.setMaxCacheLengthString(length));
        assertEquals(length, getCacheLength(), "Large valid length should be stored correctly.");
    }

    @Test
    void statePreservationAfterException() {
        // first valid call
        CaseInsensitiveMap.setMaxCacheLengthString(20);
        assertEquals(20, getCacheLength(), "First valid call should set the field to 20.");
        // second invalid call – should throw and leave the field unchanged
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> CaseInsensitiveMap.setMaxCacheLengthString(5));
        assertEquals("Max cache String length must be at least 10.", ex.getMessage());
        assertEquals(20, getCacheLength(), "After a failing call the field must stay at the previous valid value.");
    }

    @Test
    void sequentialValidSettings() {
        int[] values = { 200, 300, 400 };
        for (int v : values) {
            assertDoesNotThrow(() -> CaseInsensitiveMap.setMaxCacheLengthString(v));
            assertEquals(v, getCacheLength(), "After setting to " + v + " the static field must reflect that value.");
        }
    }

    @Test
    void validAfterInvalidSequence() {
        // initial valid
        CaseInsensitiveMap.setMaxCacheLengthString(150);
        assertEquals(150, getCacheLength(), "Initial valid setting should be 150.");
        // invalid attempt
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> CaseInsensitiveMap.setMaxCacheLengthString(5));
        assertEquals("Max cache String length must be at least 10.", ex.getMessage());
        assertEquals(150, getCacheLength(), "Field must remain 150 after failed attempt.");
        // final valid
        assertDoesNotThrow(() -> CaseInsensitiveMap.setMaxCacheLengthString(350));
        assertEquals(350, getCacheLength(), "Final valid setting should update the field to 350.");
    }

    @Test
    void invalidNegativeOne() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> CaseInsensitiveMap.setMaxCacheLengthString(-1));
        assertEquals("Max cache String length must be at least 10.", ex.getMessage());
        assertEquals(100, getCacheLength(), "Static field must stay at default after invalid -1.");
    }
}
