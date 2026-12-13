package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toLongZero(Object, Converter)}.
 */
public class NumberConversions_toLongZero_8_STest {

    @Test
    public void testToLongZero() {
        // Arrange – a mock Converter that knows how to handle a few String cases
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("123", Long.class)).thenReturn(123L);
        Mockito.when(mockConverter.convert("456", Long.class)).thenReturn(456L);
        Mockito.when(mockConverter.convert("bad", Long.class)).thenThrow(new RuntimeException("cannot convert"));

        // Act & Assert

        // 1. Null input should yield zero
        assertEquals(Long.valueOf(0L), NumberConversions.toLongZero(null, mockConverter));

        // 2. Direct Number instances are converted without using the Converter
        assertEquals(Long.valueOf(42L), NumberConversions.toLongZero(42, mockConverter));
        assertEquals(Long.valueOf(99L), NumberConversions.toLongZero(99L, mockConverter));
        assertEquals(Long.valueOf(7L), NumberConversions.toLongZero(7.89, mockConverter)); // double truncated

        // 3. String that the mock Converter can handle returns the converted value
        assertEquals(Long.valueOf(123L), NumberConversions.toLongZero("123", mockConverter));
        assertEquals(Long.valueOf(456L), NumberConversions.toLongZero("456", mockConverter));

        // 4. String that the Converter cannot convert results in the default zero
        assertEquals(Long.valueOf(0L), NumberConversions.toLongZero("bad", mockConverter));

        // 5. An object of an unsupported type (e.g., Boolean) also yields zero
        assertEquals(Long.valueOf(0L), NumberConversions.toLongZero(Boolean.TRUE, mockConverter));
    }
}
