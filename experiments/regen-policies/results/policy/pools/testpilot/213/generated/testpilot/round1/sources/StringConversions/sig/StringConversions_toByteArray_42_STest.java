package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.nio.charset.StandardCharsets;

public class StringConversions_toByteArray_42_STest {

    @Test
    public void testToByteArray() {
        // 1. Convert a plain String – should use UTF‑8 encoding
        String text = "hello world";
        byte[] expectedFromString = text.getBytes(StandardCharsets.UTF_8);
        assertArrayEquals("String should be converted to UTF‑8 byte array",
                expectedFromString,
                StringConversions.toByteArray(text, null));

        // 2. Pass a byte[] directly – should be returned unchanged (or an equal copy)
        byte[] rawBytes = new byte[] { 10, 20, 30, 40 };
        assertArrayEquals("Existing byte[] should be returned as‑is",
                rawBytes,
                StringConversions.toByteArray(rawBytes, null));

        // 3. Use a mocked Converter – the method must delegate to the converter when supplied
        Converter mockConverter = Mockito.mock(Converter.class);
        byte[] convertedBytes = new byte[] { 99, 88 };
        // The real Converter API in Cedar is: <T> T convert(Object from, Class<T> to);
        Mockito.when(mockConverter.convert(Mockito.eq("useConverter"), Mockito.eq(byte[].class)))
               .thenReturn(convertedBytes);

        assertArrayEquals("When a Converter is supplied, its result should be used",
                convertedBytes,
                StringConversions.toByteArray("useConverter", mockConverter));

        // Verify that the mock was actually invoked
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq("useConverter"), Mockito.eq(byte[].class));
    }
}
