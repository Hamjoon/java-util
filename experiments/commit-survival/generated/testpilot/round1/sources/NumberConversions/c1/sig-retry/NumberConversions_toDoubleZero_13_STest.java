package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toDoubleZero(Object, Converter)}.
 */
public class NumberConversions_toDoubleZero_13_STest {

    @Test
    public void testToDoubleZero() {
        // 1. Null input should yield 0.0 regardless of converter.
        Double nullResult = NumberConversions.toDoubleZero(null, null);
        assertEquals(Double.valueOf(0.0), nullResult);

        // 2. Conversion of non‑Double numeric types requires a Converter.
        Converter mockConverter = Mockito.mock(Converter.class);
        // Stub conversion for Integer → Double.
        Mockito.when(mockConverter.convert(Integer.valueOf(7), Double.class)).thenReturn(7.0);
        // Stub conversion for String → Double (used later).
        Mockito.when(mockConverter.convert("2.5", Double.class)).thenReturn(2.5);

        Double intResult = NumberConversions.toDoubleZero(Integer.valueOf(7), mockConverter);
        assertEquals(Double.valueOf(7.0), intResult);
        Mockito.verify(mockConverter).convert(Integer.valueOf(7), Double.class);

        // 3. String conversion via the mocked Converter.
        Double stringResult = NumberConversions.toDoubleZero("2.5", mockConverter);
        assertEquals(Double.valueOf(2.5), stringResult);
        Mockito.verify(mockConverter).convert("2.5", Double.class);
    }
}
