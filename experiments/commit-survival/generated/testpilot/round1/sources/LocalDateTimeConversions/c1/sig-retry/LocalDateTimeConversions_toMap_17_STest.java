package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Tests for {@link LocalDateTimeConversions#toMap(Object, Converter)}.
 */
public class LocalDateTimeConversions_toMap_17_STest {

    @Test
    public void testToMap() {
        // Arrange – a known LocalDateTime instance
        LocalDateTime ldt = LocalDateTime.of(2021, 12, 31, 23, 59, 58, 999_999_999);
        // Use a real Converter instance instead of a mock – the mock does not perform any
        // actual conversion and therefore the resulting map is incomplete.
        Converter realConverter = new Converter();

        // Act – convert the LocalDateTime to a map representation
        Map<?, ?> result = LocalDateTimeConversions.toMap(ldt, realConverter);

        // Assert – the map is not null and contains the expected entries
        assertNotNull("Resulting map should not be null", result);
        assertEquals("Map should contain exactly 7 entries", 7, result.size());

        assertThat(result, Matchers.hasEntry("year",   2021));
        assertThat(result, Matchers.hasEntry("month",  12));
        assertThat(result, Matchers.hasEntry("day",    31));
        assertThat(result, Matchers.hasEntry("hour",   23));
        assertThat(result, Matchers.hasEntry("minute", 59));
        assertThat(result, Matchers.hasEntry("second", 58));
        assertThat(result, Matchers.hasEntry("nano",   999_999_999));
    }
}
