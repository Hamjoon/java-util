package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toLongZero(Object, Converter)}.
 */
public class NumberConversions_toLongZero_8_STest {

    @Test
    public void testToLongZero() {
        // Arrange – a mock Converter that knows how to turn a numeric String into a Long
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert("42", Long.class)).thenReturn(42L);
        Mockito.when(converter.convert("abc", Long.class)).thenThrow(new IllegalArgumentException("Not a number"));

        // Act & Assert

        // 1. Null input should yield 0L
        assertEquals(Long.valueOf(0L), NumberConversions.toLongZero(null, converter));

        // 2. Direct Number input should be converted without using the Converter
        assertEquals(Long.valueOf(7L), NumberConversions.toLongZero(Integer.valueOf(7), converter));
        assertEquals(Long.valueOf(1234567890123L), NumberConversions.toLongZero(Long.valueOf(1234567890123L), converter));

        // 3. Numeric String – the mock Converter returns the expected Long
        assertEquals(Long.valueOf(42L), NumberConversions.toLongZero("42", converter));
        // Verify that the mock was indeed called for the numeric string
        Mockito.verify(converter).convert("42", Long.class);

        // 4. Non‑numeric String – the Converter throws, the method should fall back to 0L
        assertEquals(Long.valueOf(0L), NumberConversions.toLongZero("abc", converter));
        // Verify that the mock was called for the non‑numeric string as well
        Mockito.verify(converter).convert("abc", Long.class);
    }
}
