package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class NumberConversions_toIntZero_6_STest {

    @Test
    public void testToIntZero() {
        // 1. Null input should return 0 (no converter supplied)
        assertEquals(Integer.valueOf(0), NumberConversions.toIntZero(null, null));

        // -----------------------------------------------------------------
        // 2‑5. Use a mock Converter that can handle Numbers and numeric Strings.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<Integer> mockConverter = mock(Converter.class);

        // Default behaviour: convert Numbers and numeric Strings, otherwise 0.
        when(mockConverter.convert(any(), eq(Integer.class))).thenAnswer(invocation -> {
            Object src = invocation.getArgument(0);
            if (src instanceof Number) {
                return ((Number) src).intValue();
            }
            if (src instanceof String) {
                try {
                    return Integer.parseInt((String) src);
                } catch (NumberFormatException e) {
                    return 0;
                }
            }
            return 0;
        });

        // 2. Direct Number instances are converted correctly
        assertEquals(Integer.valueOf(123), NumberConversions.toIntZero(123, mockConverter));
        assertEquals(Integer.valueOf(-45), NumberConversions.toIntZero(-45L, mockConverter));
        assertEquals(Integer.valueOf(0), NumberConversions.toIntZero(0.0f, mockConverter));

        // 3. String representations of numbers are parsed
        assertEquals(Integer.valueOf(77), NumberConversions.toIntZero("77", mockConverter));
        assertEquals(Integer.valueOf(-12), NumberConversions.toIntZero("-12", mockConverter));

        // 4. Non‑numeric strings return the default 0
        assertEquals(Integer.valueOf(0), NumberConversions.toIntZero("not a number", mockConverter));

        // 5. When a Converter is supplied it should be used for unknown types
        when(mockConverter.convert("custom", Integer.class)).thenReturn(42);
        assertEquals(Integer.valueOf(42), NumberConversions.toIntZero("custom", mockConverter));
        verify(mockConverter, times(1)).convert("custom", Integer.class);

        // 6. If the Converter throws an exception the method should fall back to 0
        when(mockConverter.convert("bad", Integer.class)).thenThrow(new RuntimeException("conversion error"));
        assertEquals(Integer.valueOf(0), NumberConversions.toIntZero("bad", mockConverter));
        verify(mockConverter, times(1)).convert("bad", Integer.class);
    }
}
