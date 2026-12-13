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
public class OffsetDateTimeConversions_toMap_16_STest {

    @Test
    public void testToMap() {
        // Arrange – a concrete OffsetDateTime instance and a mock Converter (not used by the method)
        OffsetDateTime odt = OffsetDateTime.of(
                2021, 12, 31,          // year, month, day
                23, 59, 59, 999_000_000, // hour, minute, second, nanosecond
                ZoneOffset.ofHours(-5)   // offset -05:00
        );
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the OffsetDateTime to a Map
        Map<String, Object> result = OffsetDateTimeConversions.toMap(odt, mockConverter);

        // Assert – the map contains the expected keys and values
        assertNotNull("Resulting map should not be null", result);
        assertEquals("Map should contain exactly three entries", 3, result.size());

        assertThat("Map should contain the correct date entry",
                result, Matchers.hasEntry("date", odt.toLocalDate()));
        assertThat("Map should contain the correct time entry",
                result, Matchers.hasEntry("time", odt.toLocalTime()));
        assertThat("Map should contain the correct offset entry",
                result, Matchers.hasEntry("offset", odt.getOffset()));

        // Additional sanity check – passing a null source should return null
        assertNull("Converting a null source must return null",
                OffsetDateTimeConversions.toMap(null, mockConverter));
    }
}
