package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.Date;

public class DateConversions_toYearMonth_17_STest {

    @Test
    public void testToYearMonth() {
        // 1. Direct conversion from a java.util.Date (derived from a LocalDate)
        LocalDate localDate = LocalDate.of(2022, 3, 15);
        Date date = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        YearMonth fromDate = DateConversions.toYearMonth(date, null);
        assertEquals(YearMonth.of(2022, 3), fromDate);

        // 2. Conversion from a String in ISO‑8601 year‑month format
        YearMonth fromString = DateConversions.toYearMonth("2021-12", null);
        assertEquals(YearMonth.of(2021, 12), fromString);

        // 3. Conversion of an arbitrary object using a supplied Converter
        Object customObject = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        YearMonth expected = YearMonth.of(1999, 1);
        Mockito.when(mockConverter.convert(customObject, YearMonth.class)).thenReturn(expected);

        YearMonth fromCustom = DateConversions.toYearMonth(customObject, mockConverter);
        assertEquals(expected, fromCustom);
        Mockito.verify(mockConverter).convert(customObject, YearMonth.class);
    }
}
