package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharArrayConversions#toString(Object, Converter)}.
 */
public class CharArrayConversions_toString_2_STest {

    @Test
    public void testToString() {
        // -----------------------------------------------------------------
        // 1) When the source object is a char[] the method should return a
        //    new String containing the same characters and must NOT invoke the
        //    supplied Converter (null is acceptable here).
        // -----------------------------------------------------------------
        char[] source = new char[] { 'J', 'U', 'N', 'I', 'T' };
        String fromCharArray = CharArrayConversions.toString(source, null);
        assertEquals("JUNIT", fromCharArray);

        // -----------------------------------------------------------------
        // 2) When the source object is NOT a char[] the method should delegate
        //    to the provided Converter.  We verify both the returned value and
        //    that the Converter was called with the expected arguments.
        // -----------------------------------------------------------------
        Object nonCharArray = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(nonCharArray, String.class))
               .thenReturn("converted-by-mock");

        String fromConverter = CharArrayConversions.toString(nonCharArray, mockConverter);
        assertEquals("converted-by-mock", fromConverter);
        Mockito.verify(mockConverter).convert(nonCharArray, String.class);
    }
}
