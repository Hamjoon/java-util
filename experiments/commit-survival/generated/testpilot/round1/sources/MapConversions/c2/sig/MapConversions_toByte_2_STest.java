package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toByte(Object, Converter)}.
 */
public class MapConversions_toByte_2_STest {

    // Simple custom type used to verify that the supplied Converter is consulted.
    private static class MyObj {
        // no fields needed
    }

    @Test
    public void testToByte() {
        // 1. Null input should yield null (converter is irrelevant)
        assertNull("null source should return null", MapConversions.toByte(null, null));

        // 2. Numeric input (Integer) should be converted to Byte directly
        Byte fromInt = MapConversions.toByte(Integer.valueOf(10), null);
        assertEquals("Integer 10 should become Byte 10", Byte.valueOf((byte)10), fromInt);

        // 3. String that represents a number should be parsed to Byte
        Byte fromString = MapConversions.toByte("20", null);
        assertEquals("String \"20\" should become Byte 20", Byte.valueOf((byte)20), fromString);

        // 4. String that does NOT represent a number should throw NumberFormatException
        try {
            MapConversions.toByte("not-a-number", null);
            fail("Expected NumberFormatException for non‑numeric string");
        } catch (NumberFormatException expected) {
            // expected path
        }

        // 5. When a custom object is supplied, the Converter must be invoked.
        MyObj custom = new MyObj();
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(custom, Byte.class)).thenReturn(Byte.valueOf((byte)33));

        Byte fromCustom = MapConversions.toByte(custom, mockConverter);
        assertEquals("Custom object conversion should delegate to Converter", Byte.valueOf((byte)33), fromCustom);
        Mockito.verify(mockConverter).convert(custom, Byte.class);
    }
}
