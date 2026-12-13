package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toFloatZero(Object, Converter)}.
 */
public class NumberConversions_toFloatZero_10_STest {

    @Test
    public void testToFloatZero() {
        // Create a mock Converter – it will only be used for a custom type at the end of the test.
        Converter converter = Mockito.mock(Converter.class);

        // 1. Null input should yield Float zero.
        assertEquals(0.0f, NumberConversions.toFloatZero(null, converter), 0.0f);

        // 2. Integer input should be converted to a Float with the same numeric value.
        assertEquals(5.0f, NumberConversions.toFloatZero(Integer.valueOf(5), converter), 0.0f);

        // 3. Double input should be converted to a Float (possible loss of precision is acceptable for the test).
        assertEquals(2.5f, NumberConversions.toFloatZero(Double.valueOf(2.5), converter), 0.0f);

        // 4. String that represents a valid floating‑point number should be parsed correctly.
        assertEquals(3.14f, NumberConversions.toFloatZero("3.14", converter), 0.001f);

        // 5. String that does NOT represent a number should result in Float zero.
        assertEquals(0.0f, NumberConversions.toFloatZero("abc", converter), 0.0f);

        // 6. For an arbitrary object the method should delegate to the supplied Converter.
        Object custom = new Object();
        // The Converter API in this version provides a three‑argument overload.
        Mockito.when(converter.convertIfNecessary(custom, Float.class, null)).thenReturn(9.9f);
        assertEquals(9.9f, NumberConversions.toFloatZero(custom, converter), 0.0f);
        Mockito.verify(converter).convertIfNecessary(custom, Float.class, null);
    }
}
