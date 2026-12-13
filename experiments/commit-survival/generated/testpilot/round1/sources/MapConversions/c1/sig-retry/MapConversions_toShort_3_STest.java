package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toShort(Object, Converter)}.
 */
public class MapConversions_toShort_3_STest {

    /** Simple POJO used to verify that a custom {@link Converter} is consulted. */
    private static final class MyObj { }

    @Test
    public void testToShort() {
        // --------------------------------------------------------------------
        // 1. Null input should yield null (no conversion performed)
        // --------------------------------------------------------------------
        assertNull("Converting null should return null", MapConversions.toShort(null, null));

        // --------------------------------------------------------------------
        // 2. Direct conversion from a numeric String
        // --------------------------------------------------------------------
        Short fromString = MapConversions.toShort("123", null);
        assertEquals("String \"123\" should convert to Short 123", Short.valueOf((short) 123), fromString);

        // --------------------------------------------------------------------
        // 3. Direct conversion from a Number (Integer)
        // --------------------------------------------------------------------
        Short fromInteger = MapConversions.toShort(Integer.valueOf(45), null);
        assertEquals("Integer 45 should convert to Short 45", Short.valueOf((short) 45), fromInteger);

        // --------------------------------------------------------------------
        // 4. Conversion using a custom Converter for an otherwise unknown type
        // --------------------------------------------------------------------
        MyObj custom = new MyObj();
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        // When the converter is asked to convert MyObj to Short, return 7
        Mockito.when(mockConverter.convert(Mockito.eq(custom), Mockito.eq(Short.class)))
               .thenReturn(Short.valueOf((short) 7));

        Short fromCustom = MapConversions.toShort(custom, mockConverter);
        assertEquals("Custom Converter should produce Short 7 for MyObj", Short.valueOf((short) 7), fromCustom);
        // Verify that the converter was actually invoked
        Mockito.verify(mockConverter).convert(custom, Short.class);
    }
}
