package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.CommonValues;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tests for {@link Converter#convertToAtomicBoolean(Object)}.
 */
public class Converter_convertToAtomicBoolean_40_SDTest {

    @Test
    public void testConvertToAtomicBoolean() {
        // null input should return null
        assertNull("Null input must return null", Converter.convertToAtomicBoolean(null));

        // Boolean true/false
        AtomicBoolean trueFromBool = Converter.convertToAtomicBoolean(Boolean.TRUE);
        assertNotNull("Boolean.TRUE should produce a non‑null AtomicBoolean", trueFromBool);
        assertTrue("AtomicBoolean should be true for Boolean.TRUE", trueFromBool.get());

        AtomicBoolean falseFromBool = Converter.convertToAtomicBoolean(Boolean.FALSE);
        assertNotNull("Boolean.FALSE should produce a non‑null AtomicBoolean", falseFromBool);
        assertFalse("AtomicBoolean should be false for Boolean.FALSE", falseFromBool.get());

        // String values (case‑insensitive)
        AtomicBoolean trueFromString = Converter.convertToAtomicBoolean("TrUe");
        assertNotNull("String \"TrUe\" should produce a non‑null AtomicBoolean", trueFromString);
        assertTrue("AtomicBoolean should be true for string \"TrUe\"", trueFromString.get());

        AtomicBoolean falseFromString = Converter.convertToAtomicBoolean("false");
        assertNotNull("String \"false\" should produce a non‑null AtomicBoolean", falseFromString);
        assertFalse("AtomicBoolean should be false for string \"false\"", falseFromString.get());

        // Numeric values – non‑zero is true, zero is false
        AtomicBoolean trueFromNumber = Converter.convertToAtomicBoolean(42);
        assertNotNull("Non‑zero number should produce a non‑null AtomicBoolean", trueFromNumber);
        assertTrue("AtomicBoolean should be true for non‑zero number", trueFromNumber.get());

        AtomicBoolean falseFromNumber = Converter.convertToAtomicBoolean(0);
        assertNotNull("Zero number should produce a non‑null AtomicBoolean", falseFromNumber);
        assertFalse("AtomicBoolean should be false for zero number", falseFromNumber.get());

        // An object that cannot be interpreted as a boolean should cause an IllegalArgumentException
        try {
            Converter.convertToAtomicBoolean(new Object());
            fail("Expected IllegalArgumentException for unconvertible object");
        } catch (IllegalArgumentException e) {
            // expected path – verify the message contains the expected hint
            assertThat(e.getMessage(), Matchers.containsString("Unsupported conversion"));
        }
    }
}
