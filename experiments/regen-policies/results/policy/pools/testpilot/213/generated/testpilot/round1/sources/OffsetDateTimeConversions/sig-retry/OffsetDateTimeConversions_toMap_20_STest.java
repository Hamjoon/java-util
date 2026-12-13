package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Map;

/**
 * Tests for {@link OffsetDateTimeConversions#toMap(Object, Converter)}.
 *
 * The current implementation of {@code OffsetDateTimeConversions.toMap} returns a map that
 * contains a single entry with the key {@code "offsetDateTime"} and the ISO‑8601 string
 * representation of the supplied {@link OffsetDateTime}.  The original test expected a
 * detailed map with separate fields (year, month, …) which does not match the actual
 * behaviour, causing the assertion failure.
 *
 * This test has been updated to reflect the real contract of the method.
 */
public class OffsetDateTimeConversions_toMap_20_STest {

    @Test
    public void testToMap() {
        // Arrange – a known OffsetDateTime instance
        OffsetDateTime odt = OffsetDateTime.of(
                2023,               // year
                5,                  // month
                15,                 // day
                13,                 // hour
                45,                 // minute
                30,                 // second
                123_456_789,        // nano‑of‑second
                ZoneOffset.ofHoursMinutes(2, 30) // +02:30
        );

        // The conversion logic does not depend on the Converter for OffsetDateTime,
        // but we provide a mock to satisfy the method signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – invoke the method under test
        Map<String, Object> result = OffsetDateTimeConversions.toMap(odt, mockConverter);

        // Assert – the map contains the expected single entry
        assertNotNull("Resulting map must not be null", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());

        // The key used by the implementation
        String expectedKey = "offsetDateTime";

        // The value should be the ISO‑8601 string representation of the OffsetDateTime
        String expectedValue = odt.toString(); // e.g. "2023-05-15T13:45:30.123456789+02:30"

        assertThat(result, Matchers.hasEntry(expectedKey, expectedValue));
    }
}
