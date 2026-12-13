package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.math.BigDecimal;
import java.lang.reflect.Field;
import org.mockito.Mockito;

public class CalendarConversions_toBigDecimal_12_SBTest {

    @Test
    public void testToBigDecimal() {
        // Prepare a mock Converter – the implementation is not used by the method under test.
        Converter mockConverter = Mockito.mock(Converter.class);

        // -----------------------------------------------------------------
        // Test case 1: epoch millis = 0 → expected result is BigDecimal.ZERO
        // -----------------------------------------------------------------
        Calendar calZero = new GregorianCalendar();
        calZero.setTimeInMillis(0L);
        BigDecimal resultZero = CalendarConversions.toBigDecimal(calZero, mockConverter);
        assertEquals("Result for epoch 0 should be ZERO", BigDecimal.ZERO, resultZero);

        // -----------------------------------------------------------------
        // Test case 2: non‑zero epoch millis → compare with manual calculation
        // -----------------------------------------------------------------
        long epochMillis = 123_456_789L;               // an arbitrary, non‑zero timestamp
        Calendar cal = new GregorianCalendar();
        cal.setTimeInMillis(epochMillis);

        // Retrieve the private static constant BigDecimalConversions.GRAND via reflection.
        BigDecimal grand;
        try {
            Class<?> bdClass = Class.forName("com.cedarsoftware.util.convert.BigDecimalConversions");
            Field grandField = bdClass.getDeclaredField("GRAND");
            grandField.setAccessible(true);
            grand = (BigDecimal) grandField.get(null);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access BigDecimalConversions.GRAND", e);
        }

        // Expected value: epochMillis / GRAND
        BigDecimal expected = new BigDecimal(epochMillis).divide(grand);

        // Actual value from the method under test
        BigDecimal actual = CalendarConversions.toBigDecimal(cal, mockConverter);

        // Use compareTo to avoid scale differences (e.g., 0.123 vs 0.1230)
        assertEquals("Calculated BigDecimal does not match expected value",
                0, expected.compareTo(actual));
    }
}
