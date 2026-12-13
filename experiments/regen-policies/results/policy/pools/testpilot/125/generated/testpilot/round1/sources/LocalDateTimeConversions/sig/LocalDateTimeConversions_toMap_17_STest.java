package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.CompactMap;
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
public class LocalDateTimeConversions_toMap_17_STest {

    @Test
    public void testToMap() {
        // Arrange – a known LocalDateTime instance
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 17, 13, 45, 30, 123_456_789);

        // The Converter argument is not used by the implementation, but we provide a mock
        // to satisfy the method signature and to guard against accidental usage.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the LocalDateTime to a map
        Map<?, ?> result = LocalDateTimeConversions.toMap(ldt, mockConverter);

        // Assert – the result is a non‑null map with the expected entries
        assertNotNull("Resulting map must not be null", result);
        assertTrue("Result should be a CompactMap", result instanceof CompactMap);
        assertEquals("Map should contain exactly 7 entries", 7, result.size());

        // Verify each component is present with the correct value
        assertThat(result, Matchers.hasEntry("year",   2023));
        assertThat(result, Matchers.hasEntry("month",  5));
        assertThat(result, Matchers.hasEntry("day",    17));
        assertThat(result, Matchers.hasEntry("hour",   13));
        assertThat(result, Matchers.hasEntry("minute", 45));
        assertThat(result, Matchers.hasEntry("second", 30));
        assertThat(result, Matchers.hasEntry("nano",   123_456_789));
    }
}
