package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ByteArrayConversions_toString_1_STest {

    @Test
    public void testToString() {
        // -----------------------------------------------------------------
        // 1) Direct conversion of a byte[] to a String.
        //    The method under test expects a non‑null Converter, even though
        //    it will not be used for a byte[] input.  We therefore provide a
        //    mock that safely handles any internal calls (e.g. getOptions()).
        // -----------------------------------------------------------------
        byte[] bytes = "hello world".getBytes(StandardCharsets.UTF_8);

        // Create a mock Converter that safely returns an empty options map.
        Converter mockConverterForBytes = mock(Converter.class);
        when(mockConverterForBytes.getOptions()).thenReturn(Collections.emptyMap());

        String fromBytes = ByteArrayConversions.toString(bytes, mockConverterForBytes);
        assertEquals("hello world", fromBytes);

        // Verify that the mock Converter was *not* used for the byte[] case.
        verify(mockConverterForBytes, never()).convert(any(), any());

        // -----------------------------------------------------------------
        // 2) Non‑byte input should be delegated to the supplied Converter.
        // -----------------------------------------------------------------
        Integer nonByte = 123;
        Converter mockConverter = mock(Converter.class);
        // Stub getOptions() to avoid NPE inside the implementation.
        when(mockConverter.getOptions()).thenReturn(Collections.emptyMap());
        // Stub the conversion of the Integer to a String.
        when(mockConverter.convert(eq(nonByte), eq(String.class))).thenReturn("converted");

        String fromNonByte = ByteArrayConversions.toString(nonByte, mockConverter);
        assertEquals("converted", fromNonByte);

        // Verify that the conversion was delegated exactly once.
        verify(mockConverter, times(1)).convert(nonByte, String.class);
    }
}
