package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Options;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.MonthDay;
import java.time.ZoneId;
import java.time.Instant;
import java.util.Date;
import org.mockito.Mockito;

public class DateConversions_toMonthDay_18_SBTest {

    @Test
    public void testToMonthDay() {
        // Arrange: a UTC instant that will fall on the previous day in the target zone
        Instant instant = Instant.parse("2023-05-01T01:00:00Z");
        Date date = Date.from(instant);

        // Mock the Converter and its Options to supply the desired ZoneId
        Converter converter = Mockito.mock(Converter.class);
        Options options = Mockito.mock(Options.class);
        ZoneId zoneId = ZoneId.of("America/Los_Angeles"); // UTC‑7 in May

        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(zoneId);

        // Act: invoke the method under test
        MonthDay result = DateConversions.toMonthDay(date, converter);

        // Assert: the local date in Los_Angeles is 2023‑04‑30, so MonthDay should be April 30
        MonthDay expected = MonthDay.of(4, 30);
        assertEquals("MonthDay conversion did not produce the expected value", expected, result);
    }
}
