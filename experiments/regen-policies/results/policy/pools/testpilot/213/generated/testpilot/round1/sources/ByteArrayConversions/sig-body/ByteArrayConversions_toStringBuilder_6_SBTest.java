package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code ByteArrayConversions.toStringBuilder(Object, Converter)} method.
 */
public class ByteArrayConversions_toStringBuilder_6_SBTest {

    @Test
    public void testToStringBuilder() {
        // -----------------------------------------------------------------
        // 1) When a null Converter is supplied the method should simply
        //    delegate to ByteArrayConversions.toString(Object, Converter)
        //    which for a plain String returns the string itself.
        // -----------------------------------------------------------------
        String plain = "plainString";
        StringBuilder sbPlain = ByteArrayConversions.toStringBuilder(plain, null);
        assertNotNull("StringBuilder must not be null", sbPlain);
        assertEquals("StringBuilder content must match the original string",
                     plain, sbPlain.toString());

        // -----------------------------------------------------------------
        // 2) When a Converter is supplied the method must use the Converter
        //    to obtain the string representation.  We mock a Converter that
        //    always returns the constant "mockedResult" for any input.
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(String.class)))
               .thenReturn("mockedResult");

        Object anyObject = new Object(); // the actual value is irrelevant
        StringBuilder sbMock = ByteArrayConversions.toStringBuilder(anyObject, mockConverter);
        assertNotNull("StringBuilder must not be null when a Converter is used", sbMock);
        assertEquals("StringBuilder must contain the value returned by the Converter",
                     "mockedResult", sbMock.toString());

        // Verify that the mock was indeed invoked.
        Mockito.verify(mockConverter).convert(anyObject, String.class);
    }
}
