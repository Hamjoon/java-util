package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Date;

/**
 * Tests for {@link DateConversions#toDouble(Object, Converter)}.
 */
public class DateConversions_toDouble_3_STest {

    @Test
    public void testToDouble() {
        // Arrange – a known epoch millisecond value
        long epochMillis = 123_456_789L;
        Date date = new Date(epochMillis);

        // Act – convert the Date to a double without a custom Converter
        double result = DateConversions.toDouble(date, null);

        // Assert – the double value should be the epoch seconds (millis divided by 1000)
        double expected = epochMillis / 1000.0;
        assertEquals("The double representation of the Date should equal its epoch seconds",
                     expected, result, 0.0);

        // Additional sanity checks for boundary values
        Date zeroDate = new Date(0L);
        assertEquals(0.0, DateConversions.toDouble(zeroDate, null), 0.0);

        Date maxDate = new Date(Long.MAX_VALUE);
        double maxExpected = Long.MAX_VALUE / 1000.0;
        assertEquals(maxExpected, DateConversions.toDouble(maxDate, null), 0.0);
    }
}
