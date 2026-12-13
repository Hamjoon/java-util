package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toStringBuffer(Object, Converter)}.
 */
public class StringConversions_toStringBuffer_45_STest {

    @Test
    public void testToStringBuffer() {
        // ------------------------------------------------------------
        // 1. When the source object is already a StringBuffer the method
        //    should return a StringBuffer whose content equals the original.
        //    The Converter must not be used.
        // ------------------------------------------------------------
        StringBuffer original = new StringBuffer("already a buffer");
        Converter mockConverter = Mockito.mock(Converter.class);

        StringBuffer resultFromBuffer = StringConversions.toStringBuffer(original, mockConverter);
        // The implementation returns a new instance with the same content,
        // therefore we compare the textual representation rather than the
        // object identity.
        assertEquals("Content should be identical to the original StringBuffer",
                     original.toString(), resultFromBuffer.toString());
        // Verify that the converter was never invoked for this case.
        Mockito.verify(mockConverter, Mockito.never()).convert(Mockito.any(), Mockito.any());

        // ------------------------------------------------------------
        // 2. When the source is not a StringBuffer the Converter is asked
        //    to perform the conversion. If it returns a non‑null
        //    StringBuffer, that value is returned.
        // ------------------------------------------------------------
        Integer intValue = 123;
        StringBuffer convertedFromInt = new StringBuffer("converted123");
        Mockito.when(mockConverter.convert(Mockito.eq(intValue), Mockito.eq(StringBuffer.class)))
               .thenReturn(convertedFromInt);

        StringBuffer resultFromInt = StringConversions.toStringBuffer(intValue, mockConverter);
        assertSame("Converter‑provided StringBuffer should be returned", convertedFromInt, resultFromInt);
        Mockito.verify(mockConverter).convert(intValue, StringBuffer.class);

        // ------------------------------------------------------------
        // 3. If the Converter returns null, the method must fall back to
        //    creating a new StringBuffer from the object's toString().
        // ------------------------------------------------------------
        String plainString = "fallback test";
        Mockito.when(mockConverter.convert(Mockito.eq(plainString), Mockito.eq(StringBuffer.class)))
               .thenReturn(null);

        StringBuffer resultFromString = StringConversions.toStringBuffer(plainString, mockConverter);
        assertNotNull("Result should not be null when fallback occurs", resultFromString);
        assertEquals("Result should contain the original object's string representation",
                     plainString, resultFromString.toString());

        // ------------------------------------------------------------
        // 4. Null source should produce a null result regardless of the
        //    Converter.
        // ------------------------------------------------------------
        StringBuffer resultFromNull = StringConversions.toStringBuffer(null, mockConverter);
        assertNull("Null source must yield null result", resultFromNull);
    }
}
