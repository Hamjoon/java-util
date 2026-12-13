package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.MonthDay;

import static org.junit.Assert.*;

public class DateConversions_toMonthDay_18_STest {

    @Test
    public void testToMonthDay() {
        // Arrange – a mock Converter that will be used for unsupported types
        @SuppressWarnings("unchecked")
        Converter<MonthDay> mockConverter = (Converter<MonthDay>) Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(MonthDay.class)))
               .thenReturn(MonthDay.of(1, 1));

        // 1. Direct MonthDay – should be returned unchanged (no conversion)
        MonthDay original = MonthDay.of(3, 15);
        MonthDay fromMonthDay = DateConversions.toMonthDay(original, mockConverter);
        assertSame("MonthDay instance should be returned unchanged", original, fromMonthDay);

        // 2. String in ISO‑8601 format – should be parsed correctly
        String isoString = "--12-25";
        MonthDay fromString = DateConversions.toMonthDay(isoString, mockConverter);
        assertEquals("String '--12-25' should be converted to MonthDay.of(12,25)",
                     MonthDay.of(12, 25), fromString);

        // 3. LocalDate – month and day should be extracted
        LocalDate localDate = LocalDate.of(2020, 2, 29);
        MonthDay fromLocalDate = DateConversions.toMonthDay(localDate, mockConverter);
        assertEquals("LocalDate 2020-02-29 should be converted to MonthDay.of(2,29)",
                     MonthDay.of(2, 29), fromLocalDate);

        // 4. Unsupported type (e.g., Integer) – should delegate to the Converter
        Integer unsupported = 42;
        MonthDay fromUnsupported = DateConversions.toMonthDay(unsupported, mockConverter);
        assertEquals("Unsupported type should be delegated to the mock Converter",
                     MonthDay.of(1, 1), fromUnsupported);
        Mockito.verify(mockConverter).convert(unsupported, MonthDay.class);
    }
}
