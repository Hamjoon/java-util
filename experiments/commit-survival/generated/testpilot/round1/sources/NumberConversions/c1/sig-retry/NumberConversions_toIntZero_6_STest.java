package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class NumberConversions_toIntZero_6_STest {

    @Test
    public void testToIntZero() {
        // 1. null input should yield 0
        assertEquals(Integer.valueOf(0), NumberConversions.toIntZero(null, null));

        // 2. Direct Number (Integer) should be returned unchanged
        assertEquals(Integer.valueOf(123), NumberConversions.toIntZero(123, null));

        // 3. Numeric String should be parsed to int
        assertEquals(Integer.valueOf(45), NumberConversions.toIntZero("45", null));

        // 4. Non‑numeric String should fall back to 0
        assertEquals(Integer.valueOf(0), NumberConversions.toIntZero("abc", null));

        // 5. When the source object is not directly convertible, the supplied Converter should be used
        Object custom = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        // The Converter class in this library provides a `convert` method (not `convertIfNecessary`)
        Mockito.when(mockConverter.convert(custom, Integer.class)).thenReturn(99);

        Integer result = NumberConversions.toIntZero(custom, mockConverter);
        assertEquals(Integer.valueOf(99), result);
        Mockito.verify(mockConverter).convert(custom, Integer.class);
    }
}
