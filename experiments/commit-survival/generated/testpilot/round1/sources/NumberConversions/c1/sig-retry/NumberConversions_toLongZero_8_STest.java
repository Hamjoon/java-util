package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class NumberConversions_toLongZero_8_STest {

    @Test
    public void testToLongZero() {
        // 1. null input should yield 0L (no converter needed)
        assertEquals(Long.valueOf(0L), NumberConversions.toLongZero(null, null));

        // 2. Create a mock Converter that can handle Numbers, Strings and a custom object
        @SuppressWarnings("unchecked")
        Converter mockConverter = mock(Converter.class);

        // Numbers: simply return the long value of the number
        when(mockConverter.convert(any(Number.class), eq(Long.class))).thenAnswer(
                (Answer<Long>) invocation -> {
                    Number n = invocation.getArgument(0);
                    return n.longValue();
                });

        // Numeric String: parse the string
        when(mockConverter.convert(eq("12345"), eq(Long.class))).thenReturn(12345L);

        // Non‑numeric String: fall back to zero
        when(mockConverter.convert(eq("not-a-number"), eq(Long.class))).thenReturn(0L);

        // Custom object conversion
        Object customObj = new Object();
        when(mockConverter.convert(eq(customObj), eq(Long.class))).thenReturn(999L);

        // 3. Direct Number instances are converted correctly via the mock converter
        assertEquals(Long.valueOf(42L), NumberConversions.toLongZero(Long.valueOf(42L), mockConverter));
        assertEquals(Long.valueOf(7L), NumberConversions.toLongZero(Integer.valueOf(7), mockConverter));
        assertEquals(Long.valueOf(3L), NumberConversions.toLongZero(Short.valueOf((short) 3), mockConverter));

        // 4. Numeric strings are parsed via the mock converter
        assertEquals(Long.valueOf(12345L), NumberConversions.toLongZero("12345", mockConverter));

        // 5. Non‑numeric strings fall back to zero via the mock converter
        assertEquals(Long.valueOf(0L), NumberConversions.toLongZero("not-a-number", mockConverter));

        // 6. Custom conversion via the supplied mock Converter
        assertEquals(Long.valueOf(999L), NumberConversions.toLongZero(customObj, mockConverter));

        // Verify that the mock was actually invoked the expected number of times
        verify(mockConverter, times(1)).convert(eq(Long.valueOf(42L)), eq(Long.class));
        verify(mockConverter, times(1)).convert(eq(Integer.valueOf(7)), eq(Long.class));
        verify(mockConverter, times(1)).convert(eq(Short.valueOf((short) 3)), eq(Long.class));
        verify(mockConverter, times(1)).convert(eq("12345"), eq(Long.class));
        verify(mockConverter, times(1)).convert(eq("not-a-number"), eq(Long.class));
        verify(mockConverter, times(1)).convert(eq(customObj), eq(Long.class));
    }
}
