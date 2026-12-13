package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

import java.time.*;
import java.util.Date;
import java.util.TimeZone;

/**
 * Tests for {@link DoubleConversions#toLocalDateTime(Object, Converter)}.
 */
public class DoubleConversions_toLocalDateTime_7_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Force a deterministic default zone for the test
        TimeZone originalZone = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        try {
            // 1. Direct LocalDateTime – should be returned unchanged
            LocalDateTime ldt = LocalDateTime.of(2023, 5, 10, 12, 30, 45);
            assertEquals(ldt, DoubleConversions.toLocalDateTime(ldt, null));

            // 2. ZonedDateTime – should be stripped to its LocalDateTime part
            ZonedDateTime zdt = ZonedDateTime.of(ldt, ZoneId.of("America/New_York"));
            assertEquals(ldt, DoubleConversions.toLocalDateTime(zdt, null));

            // 3. java.util.Date – conversion uses the default zone (UTC in this test)
            Instant instant = Instant.parse("2023-05-10T12:30:45Z");
            Date date = Date.from(instant);
            LocalDateTime expectedFromDate = LocalDateTime.ofInstant(instant, ZoneId.of("UTC"));
            assertEquals(expectedFromDate, DoubleConversions.toLocalDateTime(date, null));

            // 4. ISO‑8601 String – should be parsed to a LocalDateTime
            String isoString = "2023-05-10T12:30:45";
            assertEquals(LocalDateTime.parse(isoString), DoubleConversions.toLocalDateTime(isoString, null));

            // 5. Custom object – the supplied Converter must be consulted
            Object custom = new Object();
            Converter mockConverter = mock(Converter.class);
            // The mock will return the same ZonedDateTime we used above
            when(mockConverter.convert(eq(custom), eq(ZonedDateTime.class))).thenReturn(zdt);
            // The method under test should delegate to the converter and then strip the zone
            assertEquals(ldt, DoubleConversions.toLocalDateTime(custom, mockConverter));
            // Verify that the converter was indeed called once with the expected arguments
            verify(mockConverter, times(1)).convert(eq(custom), eq(ZonedDateTime.class));
        } finally {
            // Restore original default zone
            TimeZone.setDefault(originalZone);
        }
    }
}
