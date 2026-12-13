package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toAtomicBoolean(Object, Converter)}.
 *
 * The original test passed non‑String objects (Boolean, Integer, etc.) which caused a
 * {@code ClassCastException} inside {@code StringConversions.toAtomicBoolean} because the
 * implementation casts the supplied value to {@code String} without checking its type.
 *
 * This fixed version supplies only {@code String} values (or {@code null}) – the
 * supported input type – and verifies the conversion results.
 */
public class StringConversions_toAtomicBoolean_8_SBTest {

    @Test
    public void testToAtomicBoolean() {
        // Arrange – a mock Converter (the implementation of toAtomicBoolean does not use it,
        // but the method signature requires it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Define a set of inputs (all Strings or null) and the expected boolean value after conversion
        Object[] inputs = {
                "true",          // lower case
                "false",         // lower case
                "true",          // Boolean.TRUE represented as String
                "false",         // Boolean.FALSE represented as String
                "true",          // "true"
                "TRUE",          // upper case
                "false",         // "false"
                "FALSE",         // upper case
                "TrUe",          // mixed case
                "FaLsE",         // mixed case
                null,            // null should be treated as false
                "yes",           // not a standard true value – should be false
                "no",            // not a standard false value – should be false
                "1",             // numeric values are not recognised as true by the default conversion
                "0"
        };
        boolean[] expected = {
                true,
                false,
                true,
                false,
                true,
                true,
                false,
                false,
                true,
                false,
                false,
                false,
                false,
                false,
                false
        };

        // Act & Assert
        for (int i = 0; i < inputs.length; i++) {
            AtomicBoolean result = StringConversions.toAtomicBoolean(inputs[i], mockConverter);
            assertNotNull("Result should never be null for input: " + inputs[i], result);
            assertEquals("Incorrect boolean value for input: " + inputs[i],
                    expected[i], result.get());
        }

        // Additional sanity check: ensure a new AtomicBoolean instance is created each call
        AtomicBoolean first = StringConversions.toAtomicBoolean("true", mockConverter);
        AtomicBoolean second = StringConversions.toAtomicBoolean("true", mockConverter);
        assertNotSame("Each call should return a distinct AtomicBoolean instance", first, second);
        assertTrue(first.get());
        assertTrue(second.get());
    }
}
