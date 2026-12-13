package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.math.BigDecimal;

/**
 * Fixed test for {@link NumberConversions#integerTypeToBigDecimal(Object, Converter)}.
 *
 * The original test passed a non‑numeric {@code Object} which caused a
 * {@code ClassCastException} because the implementation casts the input to
 * {@code Number} before checking the {@code Converter}.  The test now uses a
 * {@code null} value to trigger the converter path – the implementation checks
 * for {@code null} before attempting the cast – and verifies that the converter
 * is invoked exactly once.
 */
public class NumberConversions_integerTypeToBigDecimal_15_SBTest {

    @Test
    public void testIntegerTypeToBigDecimal() {
        // 1. Direct integer value – no converter needed
        Integer intValue = 123;
        BigDecimal resultFromInt = NumberConversions.integerTypeToBigDecimal(intValue, null);
        assertEquals("BigDecimal from Integer should match its long value",
                     BigDecimal.valueOf(123L), resultFromInt);

        // 2. Non‑numeric (null) value – conversion delegated to Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        // Stub the converter to return a specific long when asked to convert the null value
        Mockito.when(mockConverter.convert(null, Long.class)).thenReturn(987L);

        BigDecimal resultFromConverter = NumberConversions.integerTypeToBigDecimal(null, mockConverter);
        assertEquals("BigDecimal from Converter should reflect the stubbed long value",
                     BigDecimal.valueOf(987L), resultFromConverter);

        // Verify that the converter was invoked exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(null, Long.class);
    }
}
