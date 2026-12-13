package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.charset.Charset;

import static org.junit.Assert.*;

public class ByteArrayConversions_toString_1_SBUTest {

    @Test
    public void testToString() {
        // Mock a Converter and its Options to control the charset used by ByteArrayConversions.toString
        Converter converter = Mockito.mock(Converter.class);
        Converter.Options options = Mockito.mock(Converter.Options.class);
        Mockito.when(converter.getOptions()).thenReturn(options);

        // 1. Verify that a null byte[] returns the library's EMPTY string constant
        Charset utf8 = Charset.forName("UTF-8");
        Mockito.when(options.getCharset()).thenReturn(utf8);
        String nullResult = ByteArrayConversions.toString(null, converter);
        assertEquals(StringUtilities.EMPTY, nullResult);

        // 2. Verify conversion with UTF‑8 charset
        byte[] helloBytes = "hello".getBytes(utf8);
        String helloResult = ByteArrayConversions.toString(helloBytes, converter);
        assertEquals("hello", helloResult);

        // 3. Verify conversion with a different charset (ISO‑8859‑1) to ensure charset is respected
        Charset iso = Charset.forName("ISO-8859-1");
        Mockito.when(options.getCharset()).thenReturn(iso);
        byte[] cafeBytes = "café".getBytes(iso);
        String cafeResult = ByteArrayConversions.toString(cafeBytes, converter);
        assertEquals("café", cafeResult);
    }
}
