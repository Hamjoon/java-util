package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toByteZero(Object, Converter)}.
 */
public class NumberConversions_toByteZero_2_STest {

    // a simple custom type to verify that the supplied Converter is consulted
    private static class MyCustomType { }

    @Test
    public void testToByteZero() {
        // --------------------------------------------------------------------
        // 1. Null input should yield a Byte with value 0
        // --------------------------------------------------------------------
        Byte resultNull = NumberConversions.toByteZero(null, null);
        assertEquals(Byte.valueOf((byte)0), resultNull);

        // --------------------------------------------------------------------
        // 2. Numeric input (Integer) should be converted to Byte preserving the value
        //    when a Converter is supplied.
        // --------------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        Integer intValue = Integer.valueOf(12);
        Mockito.when(mockConverter.convert(intValue, Byte.class))
               .thenReturn(Byte.valueOf((byte)12));

        Byte resultInt = NumberConversions.toByteZero(intValue, mockConverter);
        assertEquals(Byte.valueOf((byte)12), resultInt);
        // verify that the converter was used for the Integer case
        Mockito.verify(mockConverter, Mockito.times(1)).convert(intValue, Byte.class);

        // --------------------------------------------------------------------
        // 3. String that represents a number should be parsed to Byte
        // --------------------------------------------------------------------
        Byte resultString = NumberConversions.toByteZero("34", null);
        assertEquals(Byte.valueOf((byte)34), resultString);

        // --------------------------------------------------------------------
        // 4. String that cannot be parsed should return zero
        // --------------------------------------------------------------------
        Byte resultBadString = NumberConversions.toByteZero("not-a-number", null);
        assertEquals(Byte.valueOf((byte)0), resultBadString);

        // --------------------------------------------------------------------
        // 5. When a Converter is supplied, it should be used for unknown types
        // --------------------------------------------------------------------
        MyCustomType custom = new MyCustomType();
        // configure the mock: when asked to convert MyCustomType to Byte, return 9
        Mockito.when(mockConverter.convert(custom, Byte.class))
               .thenReturn(Byte.valueOf((byte)9));

        Byte resultCustom = NumberConversions.toByteZero(custom, mockConverter);
        assertEquals(Byte.valueOf((byte)9), resultCustom);

        // --------------------------------------------------------------------
        // 6. Verify that the mock converter was actually invoked for the custom type
        // --------------------------------------------------------------------
        Mockito.verify(mockConverter, Mockito.times(1)).convert(custom, Byte.class);
    }
}
