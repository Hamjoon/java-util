package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * Tests for {@link ZonedDateTimeConversions#toString(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toString_15_SBTest {

    @Test
    public void testToString() {
        // Arrange: a known ZonedDateTime instance
        ZonedDateTime zdt = ZonedDateTime.of(
                2023, 5, 10,               // year, month, day
                15, 30, 45, 123_456_789,   // hour, minute, second, nanosecond
                ZoneId.of("UTC")           // zone
        );

        // Act: invoke the conversion method
        String result = ZonedDateTimeConversions.toString(zdt, null);

        // Assert: the result matches ISO_DATE_TIME formatting
        String expected = zdt.format(DateTimeFormatter.ISO_DATE_TIME);
        assertEquals("Formatted string should match ISO_DATE_TIME", expected, result);

        // Additional check: passing a non‑ZonedDateTime should throw ClassCastException
        try {
            ZonedDateTimeConversions.toString("not a ZonedDateTime", null);
            fail("Expected ClassCastException when input is not a ZonedDateTime");
        } catch (ClassCastException e) {
            // Expected path – test passes
        }
    }
}
