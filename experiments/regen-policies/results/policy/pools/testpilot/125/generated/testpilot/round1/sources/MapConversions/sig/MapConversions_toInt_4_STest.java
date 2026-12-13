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
        // 1. null input should return null (converter is irrelevant)
        assertNull("null source should produce null", MapConversions.toInt(null, null));

        // 2. Integer input should be returned unchanged (no conversion)
        Integer intValue = 7;
        assertEquals("Integer source should be returned as‑is", intValue, MapConversions.toInt(intValue, null));

        // 3. Numeric String should be parsed to Integer
        assertEquals("String \"123\" should be parsed to 123", Integer.valueOf(123), MapConversions.toInt("123", null));

        // 4. Non‑numeric String should be delegated to the supplied Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        String nonNumeric = "abc";
        Mockito.when(mockConverter.convert(nonNumeric, Integer.class)).thenReturn(42);

        Integer result = MapConversions.toInt(nonNumeric, mockConverter);
        assertEquals("Converter should supply the Integer value for non‑numeric input", Integer.valueOf(42), result);
        Mockito.verify(mockConverter).convert(nonNumeric, Integer.class);
    }
}
