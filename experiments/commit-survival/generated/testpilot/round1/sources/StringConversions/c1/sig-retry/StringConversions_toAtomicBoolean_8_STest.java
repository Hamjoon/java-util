package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class StringConversions_toAtomicBoolean_8_STest {

    @Test
    public void testToAtomicBoolean() {
        // null input should return an AtomicBoolean with false value
        AtomicBoolean nullResult = StringConversions.toAtomicBoolean(null, null);
        assertNotNull(nullResult);
        assertFalse(nullResult.get());

        // Direct Boolean values
        AtomicBoolean abTrue = StringConversions.toAtomicBoolean(Boolean.TRUE, null);
        assertNotNull(abTrue);
        assertTrue(abTrue.get());

        AtomicBoolean abFalse = StringConversions.toAtomicBoolean(Boolean.FALSE, null);
        assertNotNull(abFalse);
        assertFalse(abFalse.get());

        // String values (case‑insensitive)
        AtomicBoolean fromStringTrue = StringConversions.toAtomicBoolean("true", null);
        assertNotNull(fromStringTrue);
        assertTrue(fromStringTrue.get());

        AtomicBoolean fromStringFalse = StringConversions.toAtomicBoolean("false", null);
        assertNotNull(fromStringFalse);
        assertFalse(fromStringFalse.get());

        // Verify that a custom Converter is consulted for an otherwise
        // non‑convertible type.
        class Dummy {}

        Dummy dummy = new Dummy();
        @SuppressWarnings("unchecked")
        Converter mockConverter = mock(Converter.class);
        AtomicBoolean expected = new AtomicBoolean(true);
        when(mockConverter.convert(eq(dummy), eq(AtomicBoolean.class))).thenReturn(expected);

        AtomicBoolean fromDummy = StringConversions.toAtomicBoolean(dummy, mockConverter);
        assertSame("Converter should supply the result", expected, fromDummy);
        verify(mockConverter, times(1)).convert(eq(dummy), eq(AtomicBoolean.class));
    }
}
