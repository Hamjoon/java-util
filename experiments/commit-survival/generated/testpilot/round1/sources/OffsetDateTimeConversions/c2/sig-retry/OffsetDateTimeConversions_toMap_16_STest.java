package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Map;

/**
 * Tests for {@link OffsetDateTimeConversions#toMap(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toMap_16_STest {

    @Test
    public void testToMap() {
        // Arrange – a concrete OffsetDateTime instance and a mock Converter (with options stubbed)
        OffsetDateTime odt = OffsetDateTime.of(
                2021, 12, 31,          // year, month, day
                23, 59, 59, 999_000_000, // hour, minute, second, nanosecond
                ZoneOffset.ofHours(-5)   // offset -05:00
        );

        // Create a mock Converter and stub its getOptions() call so that the method under test
        // does not encounter a NullPointerException.
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        // The implementation of OffsetDateTimeConversions only needs a non‑null ZoneId; any value works.
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.systemDefault());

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
