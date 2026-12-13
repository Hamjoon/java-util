package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.Map;

public class MapConversions_toYearMonth_36_SBTest {

    @Test
    public void testToYearMonth() {
        // 1. Direct YearMonth instance should be returned unchanged
        YearMonth original = YearMonth.of(2020, 7);
        YearMonth resultFromYearMonth = MapConversions.toYearMonth(original, null);
        assertEquals("Direct YearMonth should be returned unchanged", original, resultFromYearMonth);

        // 2. String in ISO-8601 format should be parsed correctly
        String isoString = "2021-12";
        YearMonth resultFromString = MapConversions.toYearMonth(isoString, null);
        assertEquals("String '2021-12' should be parsed to YearMonth.of(2021,12)",
                YearMonth.of(2021, 12), resultFromString);

        // 3. Map with year and month keys (both Integer) should be converted
        Map<String, Object> mapInt = new HashMap<>();
        mapInt.put("year", 2022);
        mapInt.put("month", 3);
        YearMonth resultFromMapInt = MapConversions.toYearMonth(mapInt, null);
        assertEquals("Map with integer year/month should be converted",
                YearMonth.of(2022, 3), resultFromMapInt);

        // 4. Map with year and month keys (both String) should be converted
        Map<String, Object> mapString = new HashMap<>();
        mapString.put("year", "2023");
        mapString.put("month", "04");
        YearMonth resultFromMapString = MapConversions.toYearMonth(mapString, null);
        assertEquals("Map with string year/month should be converted",
                YearMonth.of(2023, 4), resultFromMapString);
    }
}
