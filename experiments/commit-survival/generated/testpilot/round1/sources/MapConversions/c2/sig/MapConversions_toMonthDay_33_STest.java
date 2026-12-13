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

        // Mock a Converter that simply returns the supplied value when asked
        // to convert to Integer (the MapConversions implementation expects this).
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Integer.class)))
               .thenAnswer(invocation -> invocation.getArgument(0));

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
    }
}
