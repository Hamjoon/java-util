package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class AtomicBooleanConversions_toAtomicBoolean_8_STest {

    @Test
    public void testToAtomicBoolean() {
        // Boolean values
        AtomicBoolean fromTrue = AtomicBooleanConversions.toAtomicBoolean(Boolean.TRUE, null);
        assertNotNull(fromTrue);
        assertTrue(fromTrue.get());

        AtomicBoolean fromFalse = AtomicBooleanConversions.toAtomicBoolean(Boolean.FALSE, null);
        assertNotNull(fromFalse);
        assertFalse(fromFalse.get());

        // String values (case‑insensitive)
        assertTrue(AtomicBooleanConversions.toAtomicBoolean("true", null).get());
        assertFalse(AtomicBooleanConversions.toAtomicBoolean("false", null).get());

        // Numeric values (zero = false, non‑zero = true)
        assertTrue(AtomicBooleanConversions.toAtomicBoolean(Integer.valueOf(7), null).get());
        assertFalse(AtomicBooleanConversions.toAtomicBoolean(Integer.valueOf(0), null).get());

        // Already an AtomicBoolean – should be returned unchanged
        AtomicBoolean original = new AtomicBoolean(true);
        AtomicBoolean same = AtomicBooleanConversions.toAtomicBoolean(original, null);
        assertSame(original, same);

        // Null input – should return null
        assertNull(AtomicBooleanConversions.toAtomicBoolean(null, null));

        // Unsupported type – conversion should be delegated to the provided Converter
        Object custom = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicBoolean expected = new AtomicBoolean(true);
        Mockito.when(mockConverter.convert(custom, AtomicBoolean.class)).thenReturn(expected);

        AtomicBoolean delegated = AtomicBooleanConversions.toAtomicBoolean(custom, mockConverter);
        assertSame(expected, delegated);
        Mockito.verify(mockConverter).convert(custom, AtomicBoolean.class);
    }
}
