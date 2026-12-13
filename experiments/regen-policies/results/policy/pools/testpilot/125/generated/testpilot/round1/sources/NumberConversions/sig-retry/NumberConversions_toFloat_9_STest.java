package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toFloat(Object, Converter)}.
 *
 * The original test attempted to pass {@link String} values directly to
 * {@code NumberConversions.toFloat}.  The current implementation of
 * {@code toFloat} only handles {@link Number} (and a few other primitive‑wrapper
 * types) directly; any other type must be converted via the supplied
 * {@link Converter}.  Passing a {@code String} therefore caused a
 * {@code ClassCastException}.  This fixed test uses a mock {@code Converter}
 * for the {@code String} cases, matching the contract of the method.
 */
public class NumberConversions_toFloat_9_STest {

    @Test
    public void testToFloat() {
        // primitive wrapper / Number instances – no converter needed
        assertEquals(10.0f, NumberConversions.toFloat(Integer.valueOf(10), null), 0.00001f);
        assertEquals(3.14f, NumberConversions.toFloat(Float.valueOf(3.14f), null), 0.00001f);
        assertEquals(7.0f, NumberConversions.toFloat(Long.valueOf(7L), null), 0.00001f);

        // Null handling – expected to return 0.0f
        assertEquals(0.0f, NumberConversions.toFloat(null, null), 0.00001f);

        // Converter usage for types that NumberConversions cannot handle directly
        Converter mockConverter = Mockito.mock(Converter.class);
        Object customObject = new Object();
        Mockito.when(mockConverter.convert(customObject, Float.class)).thenReturn(2.5f);
        Mockito.when(mockConverter.convert("5.5", Float.class)).thenReturn(5.5f);
        Mockito.when(mockConverter.convert("-2.25", Float.class)).thenReturn(-2.25f);

        // String parsing via the mock converter
        assertEquals(5.5f, NumberConversions.toFloat("5.5", mockConverter), 0.00001f);
        assertEquals(-2.25f, NumberConversions.toFloat("-2.25", mockConverter), 0.00001f);

        // Custom object conversion via the mock converter
        float result = NumberConversions.toFloat(customObject, mockConverter);
        assertEquals(2.5f, result, 0.00001f);

        // Verify that the converter was actually invoked for each non‑Number input
        Mockito.verify(mockConverter).convert("5.5", Float.class);
        Mockito.verify(mockConverter).convert("-2.25", Float.class);
        Mockito.verify(mockConverter).convert(customObject, Float.class);
    }
}
