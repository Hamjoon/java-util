package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ByteArrayConversions#toStringBuilder(Object, Converter)}.
 */
public class ByteArrayConversions_toStringBuilder_6_SBTest {

    @Test
    public void testToStringBuilder() {
        // ----- arrange -----
        byte[] sample = new byte[] { 10, 20, 30 };
        Converter converter = Mockito.mock(Converter.class);
        // Stub the converter to return a known string for the sample byte array
        Mockito.when(converter.convert(Mockito.eq(sample), Mockito.eq(String.class)))
               .thenReturn("byteArrayString");

        // ----- act -----
        StringBuilder sb = ByteArrayConversions.toStringBuilder(sample, converter);

        // ----- assert -----
        assertNotNull("StringBuilder should not be null", sb);
        assertEquals("StringBuilder should contain the string returned by the converter",
                     "byteArrayString", sb.toString());
        Mockito.verify(converter, Mockito.times(1))
               .convert(sample, String.class);

        // ----- additional scenario: null input -----
        Mockito.reset(converter);
        Mockito.when(converter.convert(Mockito.isNull(), Mockito.eq(String.class)))
               .thenReturn("nullString");

        StringBuilder sbNull = ByteArrayConversions.toStringBuilder(null, converter);
        assertNotNull("StringBuilder for null input should not be null", sbNull);
        assertEquals("StringBuilder should contain the string returned by the converter for null",
                     "nullString", sbNull.toString());
        Mockito.verify(converter, Mockito.times(1))
               .convert(null, String.class);
    }
}
