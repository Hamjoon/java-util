package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringConversions_toInt_4_STest {

    @Test
    public void testToInt() {
        // Direct conversion from an Integer instance
        assertEquals(Integer.valueOf(10), StringConversions.toInt(Integer.valueOf(10), null));

        // Conversion from a numeric String
        assertEquals(Integer.valueOf(123), StringConversions.toInt("123", null));

        // Conversion from a String that contains surrounding whitespace
        assertEquals(Integer.valueOf(7), StringConversions.toInt(" 7 ", null));

        // Conversion using a mock Converter for a custom type
        class Custom {}
        Custom custom = new Custom();
        Converter mockConverter = Mockito.mock(Converter.class);
        // Simulate the converter returning an Integer when asked to convert the custom object
        Mockito.when(mockConverter.convert(custom, Integer.class)).thenReturn(55);
        assertEquals(Integer.valueOf(55), StringConversions.toInt(custom, mockConverter));

        // Null input should result in a null return value
        assertNull(StringConversions.toInt(null, null));
    }
}
