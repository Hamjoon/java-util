package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class NumberConversions_toByteZero_2_STest {

    @Test
    public void testToByteZero() {
        // 1. Null source should yield zero
        Byte resultNull = NumberConversions.toByteZero(null, null);
        assertEquals(Byte.valueOf((byte) 0), resultNull);

        // 2. Numeric source (Integer) should be converted correctly
        Byte resultInt = NumberConversions.toByteZero(123, null);
        assertEquals(Byte.valueOf((byte) 123), resultInt);

        // 3. Numeric source (String) should be parsed correctly
        Byte resultString = NumberConversions.toByteZero("45", null);
        assertEquals(Byte.valueOf((byte) 45), resultString);

        // 4. Non‑numeric String should fall back to zero
        Byte resultBadString = NumberConversions.toByteZero("abc", null);
        assertEquals(Byte.valueOf((byte) 0), resultBadString);

        // 5. When a Converter is supplied, it should be used for conversion
        Object customObj = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(customObj, Byte.class)).thenReturn((byte) 9);

        Byte resultWithConverter = NumberConversions.toByteZero(customObj, mockConverter);
        assertEquals(Byte.valueOf((byte) 9), resultWithConverter);
        // Verify that the mock was actually invoked
        Mockito.verify(mockConverter).convert(customObj, Byte.class);
    }
}
