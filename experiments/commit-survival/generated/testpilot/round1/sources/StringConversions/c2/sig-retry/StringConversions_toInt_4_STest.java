package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toInt(Object, Converter)}.
 */
public class StringConversions_toInt_4_STest {

    @Test
    public void testToInt_NumericString() {
        // Create a mock Converter that should never be consulted for a valid numeric string.
        Converter converter = Mockito.mock(Converter.class);

        Integer result = StringConversions.toInt("456", converter);
        assertEquals(Integer.valueOf(456), result);
        Mockito.verify(converter, Mockito.never())
               .convert(Mockito.any(), Mockito.eq(Integer.class));
    }

    @Test
    public void testToInt_NonNumericString_Throws() {
        // The implementation throws an IllegalArgumentException when a String cannot be parsed.
        Converter converter = Mockito.mock(Converter.class);
        // Even if the converter is stubbed, it will not be called because the method fails first.
        Mockito.when(converter.convert("abc", Integer.class)).thenReturn(99);

        try {
            StringConversions.toInt("abc", converter);
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException e) {
            // expected – verify the message contains the offending value
            assertTrue(e.getMessage().contains("abc"));
        }

        // Ensure the converter was never invoked for the non‑numeric string case.
        Mockito.verify(converter, Mockito.never())
               .convert(Mockito.any(), Mockito.eq(Integer.class));
    }

    @Test
    public void testToInt_ArbitraryObject_UsesConverter() {
        // For non‑String, non‑Number objects the method should delegate to the supplied Converter.
        Converter converter = Mockito.mock(Converter.class);
        Object customObj = new Object();

        Mockito.when(converter.convert(customObj, Integer.class)).thenReturn(7);

        Integer result = StringConversions.toInt(customObj, converter);
        assertEquals(Integer.valueOf(7), result);
        Mockito.verify(converter, Mockito.times(1))
               .convert(customObj, Integer.class);
    }
}
