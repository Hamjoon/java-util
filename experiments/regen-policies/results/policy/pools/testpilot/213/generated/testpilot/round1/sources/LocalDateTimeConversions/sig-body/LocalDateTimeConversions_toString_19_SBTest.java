package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Tests for {@link LocalDateTimeConversions#toString(Object, Converter)}.
 */
public class LocalDateTimeConversions_toString_19_SBTest {

    @Test
    public void testToString() {
        // Arrange: a known LocalDateTime instance
        LocalDateTime dateTime = LocalDateTime.of(2023, 5, 17, 12, 34, 56, 123_000_000);
        String expected = dateTime.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);

        // Act: convert using the method under test (converter is not used, so null is fine)
        String actual = LocalDateTimeConversions.toString(dateTime, null);

        // Assert: the formatted string matches the ISO_LOCAL_DATE_TIME format
        assertEquals("The formatted string should match ISO_LOCAL_DATE_TIME", expected, actual);

        // Additional check: passing a non‑LocalDateTime object should result in a ClassCastException
        Object notALocalDateTime = "2023-05-17T12:34:56";
        try {
            LocalDateTimeConversions.toString(notALocalDateTime, null);
            fail("Expected ClassCastException when passing a non‑LocalDateTime object");
        } catch (ClassCastException e) {
            // Expected path – optionally verify the message contains the offending class name
            assertThat(e.getMessage(), Matchers.containsString("java.time.LocalDateTime"));
        }
    }
}
