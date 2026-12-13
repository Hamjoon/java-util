package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.YearMonth;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toYearMonth(Object, Converter)}.
 */
public class StringConversions_toYearMonth_22_STest {

    @Test
    public void testToYearMonth() {
        // Arrange – a mock Converter (the implementation of Converter is not used by the method
        // under test, but the signature requires it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Convert a well‑formed ISO‑8601 year‑month string.
        YearMonth fromString = StringConversions.toYearMonth("2023-07", mockConverter);
        assertEquals("String '2023-07' should be parsed to YearMonth.of(2023,7)",
                YearMonth.of(2023, 7), fromString);

        // 2. Convert a YearMonth supplied as its string representation.
        // The method under test expects a String, so we pass the string form of a YearMonth.
        YearMonth original = YearMonth.of(2021, 5);
        YearMonth fromYearMonthString = StringConversions.toYearMonth(original.toString(), mockConverter);
        assertEquals("Passing a YearMonth string should return an equal YearMonth", original, fromYearMonthString);

        // 3. Null input should yield null (the method is expected to be null‑safe).
        assertNull("Null input should return null", StringConversions.toYearMonth(null, mockConverter));
    }
}
