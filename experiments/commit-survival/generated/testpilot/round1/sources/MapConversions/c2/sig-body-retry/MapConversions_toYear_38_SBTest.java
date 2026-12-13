package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import java.time.Year;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toYear(Object, Converter)}.
 */
public class MapConversions_toYear_38_SBTest {

    @Test
    public void testToYearFromInteger() {
        // -------------------------------------------------
        // Scenario 1: map contains an Integer year value
        // -------------------------------------------------
        CompactLinkedMap mapInt = new CompactLinkedMap();
        mapInt.put("year", 2021);

        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(2021, Year.class)).thenReturn(Year.of(2021));

        Year resultInt = MapConversions.toYear(mapInt, mockConverter);
        assertEquals("Year should be converted from Integer", Year.of(2021), resultInt);
    }

    @Test
    public void testToYearFromString() {
        // -------------------------------------------------
        // Scenario 2: map contains a String year value
        // -------------------------------------------------
        CompactLinkedMap mapStr = new CompactLinkedMap();
        mapStr.put("year", "2022");

        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("2022", Year.class)).thenReturn(Year.of(2022));

        Year resultStr = MapConversions.toYear(mapStr, mockConverter);
        assertEquals("Year should be converted from String", Year.of(2022), resultStr);
    }

    @Test(expected = NullPointerException.class)
    public void testToYearNullSourceThrowsException() {
        // -------------------------------------------------
        // Scenario 3: null source should throw NullPointerException
        // -------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        // The method is expected to throw NPE when the source map is null.
        MapConversions.toYear(null, mockConverter);
    }
}
