package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toAtomicBoolean(Object, Converter)}.
 */
public class StringConversions_toAtomicBoolean_8_SBTest {

    @Test
    public void testToAtomicBoolean() {
        // Arrange – a mock Converter (the implementation of toAtomicBoolean does not use it,
        // but the method signature requires it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Define a set of inputs and the expected boolean value after conversion
        Object[] inputs = {
                Boolean.TRUE,
                Boolean.FALSE,
                "true",
                "TRUE",
                "false",
                "FALSE",
                "TrUe",
                "FaLsE",
                null,
                "yes",          // not a standard true value – should be false
                "no",           // not a standard false value – should be false
                1,              // numeric values are not recognised as true by the default conversion
                0
        };
        boolean[] expected = {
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
        AtomicBoolean first = StringConversions.toAtomicBoolean(Boolean.TRUE, mockConverter);
        AtomicBoolean second = StringConversions.toAtomicBoolean(Boolean.TRUE, mockConverter);
        assertNotSame("Each call should return a distinct AtomicBoolean instance", first, second);
        assertTrue(first.get());
        assertTrue(second.get());
    }
}
