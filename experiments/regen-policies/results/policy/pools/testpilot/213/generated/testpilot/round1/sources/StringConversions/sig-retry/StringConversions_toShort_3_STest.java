package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toShort(Object, Converter)}.
 */
public class StringConversions_toShort_3_STest {

    @Test
    public void testToShort() {
        // null input should return 0 (the method defaults to zero for null values)
        assertEquals(Short.valueOf((short) 0), StringConversions.toShort(null, null));

        // Direct Number conversion – the shortValue() of the Number is used
        assertEquals(Short.valueOf((short) 123), StringConversions.toShort(Integer.valueOf(123), null));
        assertEquals(Short.valueOf((short) -32768), StringConversions.toShort(Short.MIN_VALUE, null));

        // String parsing – standard decimal parsing
        assertEquals(Short.valueOf((short) 42), StringConversions.toShort("42", null));
        assertEquals(Short.valueOf((short) -7), StringConversions.toShort("-7", null));

        // Boolean conversion – true => 1, false => 0
        assertEquals(Short.valueOf((short) 1), StringConversions.toShort(Boolean.TRUE, null));
        assertEquals(Short.valueOf((short) 0), StringConversions.toShort(Boolean.FALSE, null));

        // Character conversion – numeric value of the character
        assertEquals(Short.valueOf((short) 'A'), StringConversions.toShort('A', null));

        // Custom conversion via a supplied Converter.
        // When the source object type is not handled directly, the method should delegate to the Converter.
        Object customObj = new Object();
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(customObj, Short.class)).thenReturn(Short.valueOf((short) 99));

        Short result = StringConversions.toShort(customObj, mockConverter);
        assertEquals(Short.valueOf((short) 99), result);
        // Verify that the converter was actually invoked.
        Mockito.verify(mockConverter).convert(customObj, Short.class);
    }
}
