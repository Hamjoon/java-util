package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.util.Calendar;
import java.util.TimeZone;
import org.mockito.Mockito;

/**
 * Tests for {@link BigDecimalConversions#toCalendar(Object, Converter)}.
 */
public class BigDecimalConversions_toCalendar_1_STest {

    @Test
    public void testToCalendar() {
        // Arrange: a known epoch millisecond value (2021‑01‑01T00:00:00Z)
        BigDecimal epochMillis = new BigDecimal("1609459200000");
        // A mock Converter – the method under test does not need any interaction with it,
        // but the signature requires a non‑null argument.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the BigDecimal to a Calendar
        Calendar result = BigDecimalConversions.toCalendar(epochMillis, mockConverter);

        // Assert: the Calendar represents the same instant in time
        assertNotNull("Resulting Calendar should not be null", result);
        assertEquals("Calendar time (ms) should match the input value",
                epochMillis.longValue(), result.getTimeInMillis());

        // Additionally verify that the Calendar is in the default time‑zone (no conversion performed)
        // This is a sanity check – the exact zone is environment dependent, so we only ensure
        // that the zone is not null.
        assertNotNull("Calendar time zone should not be null", result.getTimeZone());

        // Verify that the mock Converter was never used (the conversion is pure arithmetic)
        Mockito.verifyNoInteractions(mockConverter);
    }
}
