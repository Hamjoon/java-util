package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toShort(Object, Converter)}.
 */
public class NumberConversions_toShort_3_STest {

    @Test
    public void testToShort() {
        // 1. Direct conversion from primitive wrapper types
        assertEquals((short) 10, NumberConversions.toShort((byte) 10, null));
        assertEquals((short) 20, NumberConversions.toShort((short) 20, null));
        assertEquals((short) 30, NumberConversions.toShort(30, null));          // Integer
        assertEquals((short) 40, NumberConversions.toShort(40L, null));        // Long
        assertEquals((short) 50, NumberConversions.toShort(50.0f, null));      // Float
        assertEquals((short) 60, NumberConversions.toShort(60.0d, null));      // Double

        // 2. Conversion from a numeric String using a supplied Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        // stub for string values
        Mockito.when(mockConverter.convert("123", Short.class)).thenReturn(Short.valueOf((short) 123));
        Mockito.when(mockConverter.convert("-321", Short.class)).thenReturn(Short.valueOf((short) -321));
        // stub for an unknown object (used later)
        Object unknown = new Object();
        Mockito.when(mockConverter.convert(unknown, Short.class)).thenReturn(Short.valueOf((short) 777));

        // verify string conversion via the mock converter
        assertEquals((short) 123, NumberConversions.toShort("123", mockConverter));
        assertEquals((short) -321, NumberConversions.toShort("-321", mockConverter));

        // 3. Null input should yield the default short value (0)
        assertEquals((short) 0, NumberConversions.toShort(null, null));

        // 4. When the object cannot be directly converted, the supplied Converter should be used.
        short result = NumberConversions.toShort(unknown, mockConverter);
        assertEquals((short) 777, result);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(unknown, Short.class);
        // also verify that the string conversions were delegated to the mock
        Mockito.verify(mockConverter, Mockito.times(1)).convert("123", Short.class);
        Mockito.verify(mockConverter, Mockito.times(1)).convert("-321", Short.class);
    }
}
