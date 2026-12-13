package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import java.time.MonthDay;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toMonthDay(Object, Converter)}.
 */
public class MapConversions_toMonthDay_33_STest {

    @Test
    public void testToMonthDay() {
        // ----- Arrange -------------------------------------------------------
        // Create a map that represents a month/day pair.
        Map<String, Object> monthDayMap = new CompactLinkedMap<>();
        monthDayMap.put("month", 12);
        monthDayMap.put("day",   25);

        // Mock a Converter that:
        //   * returns the supplied value when converting to Integer,
        //   * parses an ISO‑8601 month‑day string when converting to MonthDay,
        //   * otherwise returns null.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.any()))
               .thenAnswer(invocation -> {
                   Object source = invocation.getArgument(0);
                   Class<?> target = invocation.getArgument(1);
                   if (target == Integer.class) {
                       // For the map case the source is already an Integer.
                       return source;
                   }
                   if (target == MonthDay.class && source instanceof String) {
                       // For the string case we need to produce a MonthDay.
                       return MonthDay.parse((String) source);
                   }
                   // Any other conversion is not needed for this test.
                   return null;
               });

        // ----- Act -----------------------------------------------------------
        MonthDay resultFromMap = MapConversions.toMonthDay(monthDayMap, mockConverter);
        MonthDay resultFromString = MapConversions.toMonthDay("--02-14", mockConverter);

        // ----- Assert --------------------------------------------------------
        // Verify conversion from map works.
        assertThat(resultFromMap, is(MonthDay.of(12, 25)));

        // Verify conversion from ISO‑8601 month‑day string works.
        assertThat(resultFromString, is(MonthDay.of(2, 14)));

        // Verify the mock was used as expected (optional sanity check).
        Mockito.verify(mockConverter, Mockito.atLeastOnce())
               .convert(Mockito.any(), Mockito.eq(Integer.class));
        Mockito.verify(mockConverter, Mockito.atLeastOnce())
               .convert(Mockito.any(), Mockito.eq(MonthDay.class));
    }
}
