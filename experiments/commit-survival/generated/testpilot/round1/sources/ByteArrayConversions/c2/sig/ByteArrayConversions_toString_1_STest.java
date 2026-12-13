package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import java.nio.charset.StandardCharsets;

public class ByteArrayConversions_toString_1_STest {

    @Test
    public void testToString() {
        // 1) Direct conversion of a byte[] to a String (no Converter needed)
        byte[] bytes = "hello world".getBytes(StandardCharsets.UTF_8);
        String fromBytes = ByteArrayConversions.toString(bytes, null);
        assertEquals("hello world", fromBytes);

        // 2) Non‑byte input should be delegated to the supplied Converter
        Integer nonByte = 123;
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(eq(nonByte), eq(String.class))).thenReturn("converted");

        String fromNonByte = ByteArrayConversions.toString(nonByte, mockConverter);
        assertEquals("converted", fromNonByte);
        verify(mockConverter, times(1)).convert(nonByte, String.class);
    }
}
