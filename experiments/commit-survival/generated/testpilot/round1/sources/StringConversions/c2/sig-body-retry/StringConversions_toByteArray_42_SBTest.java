package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link StringConversions#toByteArray(Object, Converter)}.
 *
 * The test does not depend on the internal {@code ConversionOptions} class – it simply
 * passes {@code null} for the {@code Converter} argument, allowing {@code StringConversions}
 * to fall back to the platform default charset (which is UTF‑8 in the test environment).
 */
public class StringConversions_toByteArray_42_SBTest {

    @Test
    public void testToByteArray() {
        // null input should yield an empty (zero‑length) byte array
        byte[] resultNull = StringConversions.toByteArray(null, null);
        assertNotNull("Result must not be null", resultNull);
        assertEquals("Empty input should produce zero‑length array", 0, resultNull.length);

        // empty string input should also yield a zero‑length array
        byte[] resultEmpty = StringConversions.toByteArray("", null);
        assertNotNull("Result must not be null", resultEmpty);
        assertEquals("Empty string should produce zero‑length array", 0, resultEmpty.length);

        // normal string conversion respects UTF‑8 encoding (the default charset in the test VM)
        String testString = "Café"; // contains a non‑ASCII character
        byte[] expected = testString.getBytes(StandardCharsets.UTF_8);
        byte[] actual = StringConversions.toByteArray(testString, null);
        assertArrayEquals("Byte array should match UTF‑8 encoding of the string", expected, actual);

        // object with custom toString()
        Object customObj = new Object() {
            @Override
            public String toString() {
                return "Hello World";
            }
        };
        byte[] expectedObj = "Hello World".getBytes(StandardCharsets.UTF_8);
        byte[] actualObj = StringConversions.toByteArray(customObj, null);
        assertArrayEquals("Byte array should be derived from object's toString()", expectedObj, actualObj);
    }
}
