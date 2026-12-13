package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;

/**
 * Tests for {@link DoubleConversions#toZonedDateTime(Object, Converter)}.
 */
public class DoubleConversions_toZonedDateTime_8_SBTest {

    @Test
    public void testToZonedDateTime() {
        // Arrange – create a mock Converter that returns a known ZoneId
        Converter mockConverter = Mockito.mock(Converter.class);
        Converter.Options mockOptions = Mockito.mock(Converter.Options.class);
        ZoneId testZone = ZoneId.of("America/New_York");
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getZoneId()).thenReturn(testZone);

        // 1) Pass an Instant directly
        Instant instant = Instant.ofEpochSecond(1_600_000_000L); // a fixed epoch second
        ZonedDateTime expectedFromInstant = instant.atZone(testZone);
        ZonedDateTime actualFromInstant = DoubleConversions.toZonedDateTime(instant, mockConverter);
        assertThat("ZonedDateTime from Instant should match expected", actualFromInstant, is(expectedFromInstant));

        // 2) Pass a java.util.Date (which should be converted to an Instant internally)
        Date date = new Date(1_600_000_000_000L); // same moment as above, expressed in milliseconds
        ZonedDateTime expectedFromDate = date.toInstant().atZone(testZone);
        ZonedDateTime actualFromDate = DoubleConversions.toZonedDateTime(date, mockConverter);
        assertThat("ZonedDateTime from Date should match expected", actualFromDate, is(expectedFromDate));

        // 3) Pass a String representation of an ISO‑8601 instant
        String isoString = "2020-09-13T12:26:40Z"; // corresponds to 1_600_000_000 seconds
        ZonedDateTime expectedFromString = Instant.parse(isoString).atZone(testZone);
        ZonedDateTime actualFromString = DoubleConversions.toZonedDateTime(isoString, mockConverter);
        assertThat("ZonedDateTime from ISO‑8601 String should match expected", actualFromString, is(expectedFromString));
    }
}
