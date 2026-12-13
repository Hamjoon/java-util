package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.Options;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.MonthDay;
import java.time.ZoneId;

/**
 * Tests for {@link LocalDateTimeConversions#toMonthDay(Object, Converter)}.
 */
public class LocalDateTimeConversions_toMonthDay_18_SBTest {

    @Test
    public void testToMonthDay() {
        // Arrange: a known LocalDateTime and a mocked Converter that supplies a ZoneId
        LocalDateTime ldt = LocalDateTime.of(2022, 12, 31, 23, 45, 0);
        Converter converter = Mockito.mock(Converter.class);
        Options options = Mockito.mock(Options.class);
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
        Mockito.when(converter.getOptions()).thenReturn(options);

        // Act: invoke the conversion
        MonthDay result = LocalDateTimeConversions.toMonthDay(ldt, converter);

        // Assert: the MonthDay should correspond to the date part of the LocalDateTime
        MonthDay expected = MonthDay.of(12, 31);
        assertEquals("MonthDay conversion did not produce the expected value", expected, result);
    }
}
