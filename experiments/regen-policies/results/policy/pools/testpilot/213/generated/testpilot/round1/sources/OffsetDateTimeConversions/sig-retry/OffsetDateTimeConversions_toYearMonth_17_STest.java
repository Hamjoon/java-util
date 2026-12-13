package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.YearMonth;

import static org.junit.Assert.*;

public class OffsetDateTimeConversions_toYearMonth_17_STest {

    /**
     * Verify that a valid {@link OffsetDateTime} is correctly converted to a {@link YearMonth}.
     */
    @Test
    public void testToYearMonthFromOffsetDateTime() {
        OffsetDateTime odt = OffsetDateTime.of(2021, 3, 15, 10, 20, 30, 0, ZoneOffset.UTC);
        YearMonth expected = YearMonth.of(2021, 3);
        YearMonth actual = OffsetDateTimeConversions.toYearMonth(odt, null);
        assertEquals("YearMonth extracted from OffsetDateTime is incorrect", expected, actual);
    }

    /**
     * Verify that when the source object is not an {@link OffsetDateTime},
     * the supplied {@link Converter} is used as a fallback.
     */
    @Test
    public void testToYearMonthFallbackToConverter() {
        // an object that OffsetDateTimeConversions does not know how to handle directly
        Object unknown = new Object();

        // mock a Converter that knows how to turn the unknown object into a YearMonth
        Converter mockConverter = Mockito.mock(Converter.class);
        YearMonth fallbackResult = YearMonth.of(1999, 12);
        Mockito.when(mockConverter.convert(unknown, YearMonth.class)).thenReturn(fallbackResult);

        YearMonth actual = OffsetDateTimeConversions.toYearMonth(unknown, mockConverter);
        assertEquals("Converter fallback did not return the expected YearMonth", fallbackResult, actual);

        // ensure the mock was really called
        Mockito.verify(mockConverter).convert(unknown, YearMonth.class);
    }
}
