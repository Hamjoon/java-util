package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.nio.charset.StandardCharsets;

/**
 * Tests the {@code ByteArrayConversions.toStringBuilder(Object, Converter)} method.
 */
public class ByteArrayConversions_toStringBuilder_6_SBTest {

    @Test
    public void testToStringBuilder() {
        // -----------------------------------------------------------------
        // 1) When a null Converter is supplied the method should simply
        //    delegate to ByteArrayConversions.toString(Object, Converter)
        //    which for a byte[] returns a String built from the bytes.
        // -----------------------------------------------------------------
        byte[] plainBytes = "plainString".getBytes(StandardCharsets.UTF_8);
        StringBuilder sbPlain = ByteArrayConversions.toStringBuilder(plainBytes, null);
        assertNotNull("StringBuilder must not be null", sbPlain);
        assertEquals("StringBuilder content must match the original string",
                     new String(plainBytes, StandardCharsets.UTF_8),
                     sbPlain.toString());

        // -----------------------------------------------------------------
        // 2) When a Converter is supplied the method must use the Converter
        //    to obtain the string representation.  We mock a Converter that
        //    always returns the constant \"mockedResult\" for any input.
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(String.class)))
               .thenReturn("mockedResult");

        byte[] anyBytes = new byte[]{0x01, 0x02, 0x03};
        StringBuilder sbMock = ByteArrayConversions.toStringBuilder(anyBytes, mockConverter);
        assertNotNull("StringBuilder must not be null when a Converter is used", sbMock);
        assertEquals("StringBuilder must contain the value returned by the Converter",
                     "mockedResult", sbMock.toString());

        // Verify that the mock was indeed invoked with the correct arguments.
        Mockito.verify(mockConverter).convert(anyBytes, String.class);
    }
}
