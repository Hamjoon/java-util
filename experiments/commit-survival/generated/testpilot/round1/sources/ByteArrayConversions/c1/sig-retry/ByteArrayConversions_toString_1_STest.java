package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

import java.nio.charset.StandardCharsets;

/**
 * Fixed test for {@link ByteArrayConversions#toString(Object, Converter)}.
 * Replaces the missing {@code StringUtilities.UTF8} constant with
 * {@link StandardCharsets#UTF_8}.
 */
public class ByteArrayConversions_toString_1_STest {

    @Test
    public void testToString() {
        // ----- 1. byte[] -> String conversion (UTF‑8) -----
        byte[] helloBytes = "hello".getBytes(StandardCharsets.UTF_8);
        // No converter needed for a plain byte[]; pass null.
        String fromBytes = ByteArrayConversions.toString(helloBytes, null);
        assertEquals("hello", fromBytes);

        // ----- 2. Non‑byte input should delegate to the supplied Converter -----
        // Create a mock Converter that will be called for a non‑byte value.
        Converter mockConverter = Mockito.mock(Converter.class);
        // Define the expected behaviour: converting Integer 123 to its String representation.
        when(mockConverter.convert(eq(123), eq(String.class))).thenReturn("123");

        // Invoke the method with a non‑byte object.
        String fromObject = ByteArrayConversions.toString(Integer.valueOf(123), mockConverter);
        assertEquals("123", fromObject);

        // Verify that the mock Converter was indeed used exactly once with the correct arguments.
        verify(mockConverter, times(1)).convert(eq(123), eq(String.class));
        // No further interactions should have occurred.
        verifyNoMoreInteractions(mockConverter);
    }
}
