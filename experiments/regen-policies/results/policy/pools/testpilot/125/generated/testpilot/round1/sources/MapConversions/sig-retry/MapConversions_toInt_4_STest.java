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
        // Create a mock Converter that can handle the few cases we need.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Integer values – the method should return the value unchanged,
        // but we still provide a fallback conversion just in case.
        Mockito.when(mockConverter.convert(Mockito.anyInt(), Mockito.eq(Integer.class)))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Numeric String – should be parsed to Integer.
        Mockito.when(mockConverter.convert("123", Integer.class))
               .thenReturn(123);

        // Non‑numeric String – we force the mock to return a specific value.
        Mockito.when(mockConverter.convert("abc", Integer.class))
               .thenReturn(42);

        // 1. null input should return null (converter is irrelevant, but we still pass the mock)
        assertNull("null source should produce null", MapConversions.toInt(null, mockConverter));

        // 2. Integer input should be returned unchanged (no conversion)
        Integer intValue = 7;
        assertEquals("Integer source should be returned as‑is",
                     intValue,
                     MapConversions.toInt(intValue, mockConverter));

        // 3. Numeric String should be parsed to Integer
        assertEquals("String \"123\" should be parsed to 123",
                     Integer.valueOf(123),
                     MapConversions.toInt("123", mockConverter));

        // 4. Non‑numeric String should be delegated to the supplied Converter
        String nonNumeric = "abc";
        Integer result = MapConversions.toInt(nonNumeric, mockConverter);
        assertEquals("Converter should supply the Integer value for non‑numeric input",
                     Integer.valueOf(42),
                     result);
        Mockito.verify(mockConverter).convert(nonNumeric, Integer.class);
    }
}
