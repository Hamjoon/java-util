package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.time.MonthDay;
import java.time.LocalDate;

/**
 * Tests for {@link LocalDateConversions#toMonthDay(Object, Converter)}.
 */
public class LocalDateConversions_toMonthDay_16_STest {

    @Test
    public void testToMonthDay() {
        // --------------------------------------------------------------------
        // Arrange – a mock Converter that can turn a String into a MonthDay.
        // --------------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.anyString(), Mockito.eq(MonthDay.class)))
               .thenAnswer(invocation -> MonthDay.parse(invocation.getArgument(0)));

        // --------------------------------------------------------------------
        // 1. Direct MonthDay input – should be returned unchanged (or equal).
        // --------------------------------------------------------------------
        MonthDay mdOriginal = MonthDay.of(5, 15);
        MonthDay mdResult = LocalDateConversions.toMonthDay(mdOriginal, mockConverter);
        assertSame("When a MonthDay is supplied it should be returned as‑is", mdOriginal, mdResult);
        assertEquals("MonthDay values must match", mdOriginal, mdResult);

        // --------------------------------------------------------------------
        // 2. LocalDate input – should be converted to the corresponding MonthDay.
        // --------------------------------------------------------------------
        LocalDate ld = LocalDate.of(2023, 5, 15);
        MonthDay mdFromDate = LocalDateConversions.toMonthDay(ld, mockConverter);
        assertEquals("LocalDate should be converted to its MonthDay representation",
                     MonthDay.of(5, 15), mdFromDate);

        // --------------------------------------------------------------------
        // 3. String input – the mock converter will parse the ISO‑8601 month‑day string.
        // --------------------------------------------------------------------
        String mdString = "--12-25";
        MonthDay mdFromString = LocalDateConversions.toMonthDay(mdString, mockConverter);
        assertEquals("String '--12-25' should be parsed to MonthDay of Dec 25",
                     MonthDay.of(12, 25), mdFromString);

        // --------------------------------------------------------------------
        // 4. Null input – the method should gracefully return null.
        // --------------------------------------------------------------------
        assertNull("Null input should result in null output",
                   LocalDateConversions.toMonthDay(null, mockConverter));
    }
}
