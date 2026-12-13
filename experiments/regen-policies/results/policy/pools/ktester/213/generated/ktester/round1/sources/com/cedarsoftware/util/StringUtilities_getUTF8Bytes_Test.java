package com.cedarsoftware.util;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

@org.junit.jupiter.api.extension.ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class StringUtilities_getUTF8Bytes_Test{

    /* --------------------------------------------------------------------- *
     *  Lifecycle hooks – the class under test has no mutable state, so the *
     *  bodies are intentionally left empty. They are kept for symmetry and *
     *  future extensibility.                                                 *
     * --------------------------------------------------------------------- */
    @BeforeAll
    static void setupBeforeAll() {
        // No global resources to initialise.
    }

    @BeforeEach
    void setupBeforeEach() {
        // No per‑test initialisation required.
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup required.
    }

    /* --------------------------------------------------------------------- *
     *  Tests for StringUtilities.getUTF8Bytes(String)                       *
     * --------------------------------------------------------------------- */

    @Test
    void getUTF8Bytes_nullInput_returnsNull() {
        assertNull(StringUtilities.getUTF8Bytes(null),
                "When the input string is null the method should return null.");
    }

    @Test
    void getUTF8Bytes_emptyString_returnsEmptyArray() {
        byte[] result = StringUtilities.getUTF8Bytes("");
        assertNotNull(result, "Result must not be null for an empty string.");
        assertEquals(0, result.length, "Byte array for an empty string should have length 0.");
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "Hello, World!",
            "1234567890",
            "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "abcdefghijklmnopqrstuvwxyz"
    })
    void getUTF8Bytes_asciiString_returnsCorrectBytes(String input) {
        byte[] expected = input.getBytes(StandardCharsets.UTF_8);
        byte[] actual   = StringUtilities.getUTF8Bytes(input);
        assertArrayEquals(expected, actual,
                () -> "UTF‑8 bytes for ASCII string \"" + input + "\" did not match expected value.");
    }

    @Test
    void getUTF8Bytes_unicodeString_returnsCorrectBytes() {
        // String containing characters that require multi‑byte UTF‑8 representation
        String input = "éß漢字🚀";
        byte[] expected = input.getBytes(StandardCharsets.UTF_8);
        byte[] actual   = StringUtilities.getUTF8Bytes(input);
        assertArrayEquals(expected, actual,
                "UTF‑8 bytes for the Unicode string did not match the expected value.");
    }

    @Test
    void getUTF8Bytes_returnsNewArrayInstance() {
        String input = "duplicate";
        byte[] firstCall  = StringUtilities.getUTF8Bytes(input);
        byte[] secondCall = StringUtilities.getUTF8Bytes(input);
        // The two calls must produce distinct array objects (no caching)
        assertNotSame(firstCall, secondCall,
                "Each invocation should return a new byte array instance.");
        // But the contents must be identical
        assertArrayEquals(firstCall, secondCall,
                "Content of the arrays from successive calls should be identical.");
    }

    @Test
    void getUTF8Bytes_modifyingResultDoesNotAffectString() {
        String input = "immutable";
        byte[] bytes = StringUtilities.getUTF8Bytes(input);
        // Change the returned array
        Arrays.fill(bytes, (byte) 0);
        // Re‑obtain bytes and verify they are unchanged
        byte[] fresh = StringUtilities.getUTF8Bytes(input);
        assertFalse(Arrays.equals(bytes, fresh),
                "Altering the returned array must not affect subsequent calls.");
    }
}