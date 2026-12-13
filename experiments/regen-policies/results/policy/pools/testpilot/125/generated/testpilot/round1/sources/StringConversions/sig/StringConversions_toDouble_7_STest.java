package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringConversions_toDouble_7_STest {

    @Test
    public void testToDouble() {
        // 1. Convert a numeric String
        Double fromString = StringConversions.toDouble("123.45", null);
        assertEquals(Double.valueOf(123.45), fromString);

        // 2. Convert an Integer (Number subclass)
        Double fromInteger = StringConversions.toDouble(Integer.valueOf(10), null);
        assertEquals(Double.valueOf(10.0), fromInteger);

        // 3. Convert a null reference – should return null
        Double fromNull = StringConversions.toDouble(null, null);
        assertNull(fromNull);

        // 4. Convert a custom object via a supplied Converter
        Object customObj = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(customObj, Double.class)).thenReturn(99.99);
        Double fromCustom = StringConversions.toDouble(customObj, mockConverter);
        assertEquals(Double.valueOf(99.99), fromCustom);
    }
}
