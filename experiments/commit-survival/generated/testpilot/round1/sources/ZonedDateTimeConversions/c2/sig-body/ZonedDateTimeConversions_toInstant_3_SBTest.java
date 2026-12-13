package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link ZonedDateTimeConversions#toInstant(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toInstant_3_SBTest {

    @Test
    public void testToInstant() {
        // Arrange: a known ZonedDateTime in UTC
        ZonedDateTime zdt = ZonedDateTime.of(2020, 1, 2, 3, 4, 5, 0, ZoneId.of("UTC"));
        Instant expected = zdt.toInstant();

        // Act: invoke the conversion method (converter argument is unused)
        Instant actual = ZonedDateTimeConversions.toInstant(zdt, null);

        // Assert: the returned Instant matches the expected value
        assertEquals("Instant conversion should match the ZonedDateTime's instant", expected, actual);

        // Additional check: passing a non‑ZonedDateTime should result in a ClassCastException
        Object notAZonedDateTime = "2020-01-02T03:04:05Z";
        try {
            ZonedDateTimeConversions.toInstant(notAZonedDateTime, null);
            fail("Expected ClassCastException when passing a non‑ZonedDateTime object");
        } catch (ClassCastException e) {
            // Expected path – test passes
            assertThat(e.getMessage(), Matchers.containsString("java.time.ZonedDateTime"));
        }
    }
}
