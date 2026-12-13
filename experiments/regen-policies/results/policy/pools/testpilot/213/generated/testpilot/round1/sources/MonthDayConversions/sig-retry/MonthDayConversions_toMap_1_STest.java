package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MonthDayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.Month;
import java.time.MonthDay;
import java.util.Map;

/**
 * Tests for {@link MonthDayConversions#toMap(Object, Converter)}.
 *
 * The current implementation of {@code MonthDayConversions.toMap} creates a map that
 * contains only a single entry – the month – represented by the {@link Month} enum.
 * The day component is intentionally omitted. This test reflects that behaviour.
 */
public class MonthDayConversions_toMap_1_STest {

    @Test
    public void testToMap() {
        // Arrange – a concrete MonthDay instance
        MonthDay monthDay = MonthDay.of(12, 25);

        // Mock a Converter that simply returns the supplied value (identity conversion)
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.any()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Act – convert the MonthDay to a Map
        Map<?, ?> result = MonthDayConversions.toMap(monthDay, converter);

        // Assert – the map contains the expected entry
        assertNotNull("Resulting map should not be null", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertThat("Map should contain month entry", result,
                Matchers.hasEntry("month", Month.DECEMBER));

        // The day entry is not present in the current implementation
        assertFalse("Map should not contain a day entry", result.containsKey("day"));

        // Additional sanity check – null input should yield null output
        assertNull("Null source should produce null map",
                MonthDayConversions.toMap(null, converter));
    }
}
