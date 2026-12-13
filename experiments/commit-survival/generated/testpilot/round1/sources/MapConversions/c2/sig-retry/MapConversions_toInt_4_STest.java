package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toInt(Object, Converter)}.
 */
public class MapConversions_toInt_4_STest {

    @Test
    public void testToInt() {
        // 1. Null input should return null (no conversion attempted)
        assertNull("null source should produce null", MapConversions.toInt(null, null));

        // 2. Direct Number input should be converted to its int value
        assertEquals(Integer.valueOf(7), MapConversions.toInt(7, null));
        assertEquals(Integer.valueOf(-3), MapConversions.toInt(-3L, null));
        assertEquals(Integer.valueOf(0), MapConversions.toInt(0.0f, null));

        // 3. String that represents a valid integer should be parsed
        assertEquals(Integer.valueOf(123), MapConversions.toInt("123", null));
        assertEquals(Integer.valueOf(-456), MapConversions.toInt("-456", null));

        // 4. String that does NOT represent a valid integer should return null
        assertNull("non‑numeric string should produce null", MapConversions.toInt("abc123", null));

        // 5. When a custom object is supplied, the provided Converter should be used.
        //    We mock a Converter that knows how to turn a specific object into an Integer.
        Converter mockConverter = Mockito.mock(Converter.class);
        Object customObj = new Object();

        // Note: Converter's method signature is <T> T convert(Object source, Class<T> targetClass)
        Mockito.when(mockConverter.convert(Mockito.eq(customObj), Mockito.eq(Integer.class)))
               .thenReturn(42);

        assertEquals(Integer.valueOf(42), MapConversions.toInt(customObj, mockConverter));

        // Verify that the mock was actually invoked exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(customObj), Mockito.eq(Integer.class));
    }
}
