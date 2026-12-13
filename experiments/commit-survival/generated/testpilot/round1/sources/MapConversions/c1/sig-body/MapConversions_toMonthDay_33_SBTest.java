package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import java.time.MonthDay;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toMonthDay(Object, Converter)}.
 */
public class MapConversions_toMonthDay_33_SBTest {

    @Test
    public void testToMonthDay() {
        // ----- arrange -------------------------------------------------------
        // Build a map that contains the expected keys.
        CompactLinkedMap map = new CompactLinkedMap();
        // The actual values can be any objects; the Converter will turn them into ints.
        map.put("month", "5");
        map.put("day",   "12");

        // Mock a Converter that knows how to turn the above values into ints.
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert("5", int.class)).thenReturn(5);
        Mockito.when(converter.convert("12", int.class)).thenReturn(12);

        // ----- act -----------------------------------------------------------
        MonthDay result = MapConversions.toMonthDay(map, converter);

        // ----- assert --------------------------------------------------------
        assertEquals("MonthDay should be constructed from the converted month and day",
                     MonthDay.of(5, 12), result);
    }
}
