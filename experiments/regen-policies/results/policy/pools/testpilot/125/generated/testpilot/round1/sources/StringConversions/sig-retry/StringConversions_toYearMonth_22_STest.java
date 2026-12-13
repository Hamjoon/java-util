package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.YearMonth;
import java.util.Date;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toYearMonth(Object, Converter)}.
 */
public class StringConversions_toYearMonth_22_STest {

    @Test
    public void testToYearMonth() {
        // Create a mock Converter that will be used for all calls.
        // It will only be exercised for the Date → YearMonth conversion.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. null input should return null (no conversion attempted)
        assertNull("null source should return null", StringConversions.toYearMonth(null, mockConverter));

        // 2. Passing a YearMonth should return the same instance (no conversion)
        YearMonth original = YearMonth.of(2021, 5);
        assertSame("YearMonth instance should be returned unchanged", original,
                StringConversions.toYearMonth(original, mockConverter));

        // 3. Simple ISO‑8601 string should be parsed correctly
        YearMonth fromString = StringConversions.toYearMonth("2022-11", mockConverter);
        assertEquals("String '2022-11' should be parsed to YearMonth 2022‑11",
                YearMonth.of(2022, 11), fromString);

        // 4. String with surrounding whitespace should be trimmed before parsing
        YearMonth fromStringWithSpace = StringConversions.toYearMonth(" 2023-01 ", mockConverter);
        assertEquals("String with whitespace should be trimmed and parsed",
                YearMonth.of(2023, 1), fromStringWithSpace);

        // 5. When the source type is not directly handled (e.g., java.util.Date),
        //    the provided Converter must be invoked.
        Date epoch = new Date(0L); // 1970‑01‑01T00:00:00Z
        YearMonth expectedFromDate = YearMonth.of(1970, 1);
        Mockito.when(mockConverter.convert(Mockito.eq(epoch), Mockito.eq(YearMonth.class)))
               .thenReturn(expectedFromDate);

        YearMonth fromDate = StringConversions.toYearMonth(epoch, mockConverter);
        assertEquals("Converter should be used for Date → YearMonth conversion",
                expectedFromDate, fromDate);
        Mockito.verify(mockConverter).convert(epoch, YearMonth.class);
    }
}
