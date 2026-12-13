package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.math.BigDecimal;

/**
 * Tests for {@link NumberConversions#floatingPointToBigDecimal(Object, Converter)}.
 */
public class NumberConversions_floatingPointToBigDecimal_20_STest {

    @Test
    public void testFloatingPointToBigDecimal() {
        // Arrange – a mock Converter that should never be invoked for proper floating‑point inputs
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1) Double conversion
        Double doubleValue = 123.456789d;
        BigDecimal expectedFromDouble = BigDecimal.valueOf(doubleValue);
        BigDecimal resultFromDouble = NumberConversions.floatingPointToBigDecimal(doubleValue, mockConverter);
        assertNotNull("Result for Double should not be null", resultFromDouble);
        assertEquals("BigDecimal from Double does not match expected", expectedFromDouble, resultFromDouble);

        // 2) Float conversion
        Float floatValue = 12.34f;
        BigDecimal expectedFromFloat = BigDecimal.valueOf(floatValue.doubleValue());
        BigDecimal resultFromFloat = NumberConversions.floatingPointToBigDecimal(floatValue, mockConverter);
        assertNotNull("Result for Float should not be null", resultFromFloat);
        assertEquals("BigDecimal from Float does not match expected", expectedFromFloat, resultFromFloat);

        // 3) Null input – the method is expected to throw a NullPointerException
        assertThrows("Calling with null should throw NPE",
                NullPointerException.class,
                () -> NumberConversions.floatingPointToBigDecimal(null, mockConverter));

        // Verify that the mock Converter was never used – the method should handle floating‑point types itself
        Mockito.verifyNoInteractions(mockConverter);
    }
}
