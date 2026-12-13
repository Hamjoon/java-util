package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.Year;
import java.time.LocalDate;
import java.util.Date;
import java.time.ZoneId;
import java.time.Instant;

/**
 * Tests for {@link MapConversions#toYear(Object, Converter)}.
 */
public class MapConversions_toYear_38_STest {

    @Test
    public void testToYear() {
        // 1. Direct Year instance should be returned unchanged.
        Year year2020 = Year.of(2020);
        assertSame("Year instance should be returned as‑is", year2020,
                MapConversions.toYear(year2020, null));

        // 2. Integer should be converted to Year.
        Integer int2021 = 2021;
        Year resultInt = MapConversions.toYear(int2021, null);
        assertEquals("Integer 2021 should become Year 2021", Year.of(2021), resultInt);

        // 3. String representing a year should be parsed.
        String str2022 = "2022";
        Year resultStr = MapConversions.toYear(str2022, null);
        assertEquals("String \"2022\" should become Year 2022", Year.of(2022), resultStr);

        // 4. java.util.Date should be converted based on its calendar year.
        // Use java.time to create a known date: 2023‑05‑01.
        Date date2023 = Date.from(
                LocalDate.of(2023, 5, 1)
                        .atStartOfDay(ZoneId.systemDefault())
                        .toInstant()
        );
        Year resultDate = MapConversions.toYear(date2023, null);
        assertEquals("Date in 2023 should become Year 2023", Year.of(2023), resultDate);

        // 5. LocalDate should be converted using its year field.
        LocalDate localDate2024 = LocalDate.of(2024, 6, 15);
        Year resultLocalDate = MapConversions.toYear(localDate2024, null);
        assertEquals("LocalDate 2024‑06‑15 should become Year 2024", Year.of(2024), resultLocalDate);

        // 6. Null input should yield null result.
        assertNull("Null input should return null", MapConversions.toYear(null, null));

        // 7. Unknown type should be delegated to the supplied Converter.
        Converter mockConverter = Mockito.mock(Converter.class);
        Year fallbackYear = Year.of(1999);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Year.class)))
               .thenReturn(fallbackYear);

        // Pass a type that MapConversions does not handle directly (e.g., Boolean).
        Boolean unknown = Boolean.TRUE;
        Year resultFromConverter = MapConversions.toYear(unknown, mockConverter);
        assertEquals("Converter should supply Year 1999 for unknown type", fallbackYear, resultFromConverter);
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(unknown), Mockito.eq(Year.class));
    }
}
