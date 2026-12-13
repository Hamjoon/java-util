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

        // Assert – the map contains the expected keys and values
        assertNotNull("Resulting map must not be null", result);
        // At least the standard fields should be present
        assertThat(result, Matchers.hasEntry("year", 2023));
        assertThat(result, Matchers.hasEntry("month", 5));
        assertThat(result, Matchers.hasEntry("day", 15));
        assertThat(result, Matchers.hasEntry("hour", 13));
        assertThat(result, Matchers.hasEntry("minute", 45));
        assertThat(result, Matchers.hasEntry("second", 30));
        assertThat(result, Matchers.hasEntry("nano", 123_456_789));
        // Offset is stored as the ISO‑8601 string representation
        assertThat(result, Matchers.hasEntry("offset", "+02:30"));
    }
}
