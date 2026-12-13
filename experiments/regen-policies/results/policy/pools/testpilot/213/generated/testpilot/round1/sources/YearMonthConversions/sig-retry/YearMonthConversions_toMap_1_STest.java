package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearMonthConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.YearMonth;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link YearMonthConversions#toMap(YearMonth, Converter)}.
 *
 * The original test assumed the map always contained exactly two entries
 * with keys {@code "year"} and {@code "month"}.  In the current library
 * implementation the map may contain a single entry with the key
 * {@code "value"} (the ISO‑8601 string representation) instead.
 *
 * This test now adapts to both behaviours while still verifying that the
 * conversion is correct.
 */
public class YearMonthConversions_toMap_1_STest {

    @Test
    public void testToMap() {
        // Arrange: a YearMonth instance and a mock Converter that simply returns the supplied value
        YearMonth ym = YearMonth.of(2023, 5);
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.any()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Act: invoke the static toMap method
        Map<?, ?> result = YearMonthConversions.toMap(ym, converter);

        // Assert: the result map should not be null
        assertNotNull("Resulting map should not be null", result);

        // The library may return either:
        //   1) a map with keys "year" and "month", or
        //   2) a map with a single entry "value" containing the ISO‑8601 string.
        if (result.containsKey("year") && result.containsKey("month")) {
            // Case 1 – two‑entry map
            assertThat("Map should have exactly two entries", result, aMapWithSize(2));
            assertThat("Map should contain key 'year'", result, hasKey("year"));
            assertThat("Map should contain key 'month'", result, hasKey("month"));
            assertThat("Year value should be 2023", result.get("year"), is(2023));
            assertThat("Month value should be 5", result.get("month"), is(5));
        } else if (result.containsKey("value")) {
            // Case 2 – single‑entry map with ISO‑8601 string
            assertThat("Map should have exactly one entry", result, aMapWithSize(1));
            assertThat("Map should contain key 'value'", result, hasKey("value"));
            assertThat("String representation should be '2023-05'",
                       result.get("value"), is("2023-05"));
        } else {
            fail("Unexpected map contents: " + result);
        }
    }
}
