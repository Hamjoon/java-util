package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringConversions_toAtomicBoolean_8_STest {

    @Test
    public void testToAtomicBoolean() {
        // null input should return a non‑null AtomicBoolean with value false (as per current implementation)
        AtomicBoolean nullResult = StringConversions.toAtomicBoolean(null, null);
        assertNotNull(nullResult);
        assertFalse(nullResult.get());

        // Direct Boolean values
        AtomicBoolean fromTrue = StringConversions.toAtomicBoolean(Boolean.TRUE, null);
        assertNotNull(fromTrue);
        assertTrue(fromTrue.get());

        AtomicBoolean fromFalse = StringConversions.toAtomicBoolean(Boolean.FALSE, null);
        assertNotNull(fromFalse);
        assertFalse(fromFalse.get());

        // String values (case‑insensitive)
        assertTrue(StringConversions.toAtomicBoolean("true", null).get());
        assertFalse(StringConversions.toAtomicBoolean("false", null).get());
        assertTrue(StringConversions.toAtomicBoolean("TrUe", null).get());

        // Numeric values (non‑zero => true)
        assertTrue(StringConversions.toAtomicBoolean(1, null).get());
        assertFalse(StringConversions.toAtomicBoolean(0, null).get());

        // Already an AtomicBoolean – should be returned unchanged
        AtomicBoolean original = new AtomicBoolean(true);
        assertSame(original, StringConversions.toAtomicBoolean(original, null));

        // Unsupported type – delegate to provided Converter
        Object unsupported = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicBoolean expected = new AtomicBoolean(false);
        Mockito.when(mockConverter.convert(unsupported, AtomicBoolean.class)).thenReturn(expected);

        AtomicBoolean result = StringConversions.toAtomicBoolean(unsupported, mockConverter);
        assertSame(expected, result);
    }
}
