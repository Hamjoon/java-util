package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Tests for {@link LocalDateTimeConversions#toMap(Object, Converter)}.
 */
public class LocalDateTimeConversions_toMap_20_STest {

    @Test
    public void testToMap() {
        // Arrange – a known LocalDateTime instance and a dummy Converter
        LocalDateTime dateTime = LocalDateTime.of(2023, 5, 17, 14, 30, 45, 123_456_789);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the LocalDateTime to a Map
        Map<?, ?> result = LocalDateTimeConversions.toMap(dateTime, mockConverter);

        // Assert – the map is not null and contains the expected entries
        assertNotNull("Resulting map should not be null", result);
        assertEquals("Map should contain exactly 7 entries", 7, result.size());

        assertThat(result, Matchers.hasEntry("year", 2023));
        assertThat(result, Matchers.hasEntry("month", 5));
        assertThat(result, Matchers.hasEntry("day", 17));
        assertThat(result, Matchers.hasEntry("hour", 14));
        assertThat(result, Matchers.hasEntry("minute", 30));
        assertThat(result, Matchers.hasEntry("second", 45));
        assertThat(result, Matchers.hasEntry("nano", 123_456_789));
    }
}
