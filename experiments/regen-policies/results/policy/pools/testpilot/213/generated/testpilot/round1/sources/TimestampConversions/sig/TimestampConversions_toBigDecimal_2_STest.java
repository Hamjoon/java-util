package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Tests for {@link TimestampConversions#toBigDecimal(Object, Converter)}.
 */
public class TimestampConversions_toBigDecimal_2_STest {

    @Test
    public void testToBigDecimal() {
        // Arrange – a Date that should be converted to its epoch‑millis as a BigDecimal
        Date date = new Date(12_345L);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the Date
        BigDecimal fromDate = TimestampConversions.toBigDecimal(date, mockConverter);

        // Assert – the result is the epoch millis wrapped in a BigDecimal
        assertEquals(BigDecimal.valueOf(12_345L), fromDate);

        // Act – pass a BigDecimal directly (should be returned unchanged)
        BigDecimal original = new BigDecimal("987.65");
        BigDecimal fromBigDecimal = TimestampConversions.toBigDecimal(original, mockConverter);

        // Assert – the same instance is returned
        assertSame(original, fromBigDecimal);

        // Verify that the mock Converter was never invoked (the method should handle the
        // supported types itself without delegating to the Converter)
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
