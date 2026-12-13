package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Calendar;
import java.util.TimeZone;

/**
 * Tests for {@link CalendarConversions#toOffsetDateTime(Object, Converter)}.
 */
public class CalendarConversions_toOffsetDateTime_17_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange: create a Calendar in a known time‑zone with a known instant.
        TimeZone tz = TimeZone.getTimeZone("America/New_York"); // DST in effect on 2023‑03‑15
        Calendar cal = Calendar.getInstance(tz);
        Instant instant = Instant.parse("2023-03-15T12:30:45Z");
        cal.setTimeInMillis(instant.toEpochMilli());

        // The method does not use the Converter, but we provide a mock to satisfy the signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the conversion.
        OffsetDateTime result = CalendarConversions.toOffsetDateTime(cal, mockConverter);

        // Assert: the OffsetDateTime should have the same instant and the correct offset for the zone.
        // On 2023‑03‑15 New York is UTC‑04:00 (DST).
        ZoneOffset expectedOffset = ZoneOffset.ofHours(-4);
        OffsetDateTime expected = OffsetDateTime.ofInstant(instant, expectedOffset);

        assertEquals("OffsetDateTime instant should match the original instant", expected.toInstant(), result.toInstant());
        assertEquals("Offset should reflect New York DST offset on the given date", expectedOffset, result.getOffset());

        // Additional expressive assertion using Hamcrest (optional but demonstrates usage).
        assertThat("Resulting OffsetDateTime matches expected", result,
                Matchers.allOf(
                        Matchers.hasProperty("offset", Matchers.equalTo(expectedOffset)),
                        Matchers.hasProperty("toInstant", Matchers.equalTo(expected.toInstant()))
                ));
    }
}
