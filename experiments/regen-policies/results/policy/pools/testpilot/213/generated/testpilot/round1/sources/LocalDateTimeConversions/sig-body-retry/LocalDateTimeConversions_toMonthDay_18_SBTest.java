package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDateTime;
import java.time.MonthDay;

/**
 * Tests for {@link LocalDateTimeConversions#toMonthDay(Object, Converter)}.
 */
public class LocalDateTimeConversions_toMonthDay_18_SBTest {

    @Test
    public void testToMonthDay() {
        // Arrange: a known LocalDateTime and a real Converter instance
        LocalDateTime ldt = LocalDateTime.of(2022, 12, 31, 23, 45, 0);
        Converter converter = new Converter();   // use the default converter; no Options needed for this conversion

        // Act: invoke the conversion
        MonthDay result = LocalDateTimeConversions.toMonthDay(ldt, converter);

        // Assert: the MonthDay should correspond to the date part of the LocalDateTime
        MonthDay expected = MonthDay.of(12, 31);
        assertEquals("MonthDay conversion did not produce the expected value", expected, result);
    }
}
