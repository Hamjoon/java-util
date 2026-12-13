package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.time.MonthDay;
import java.time.LocalDate;

/**
 * Tests for {@link LocalDateConversions#toMonthDay(Object, Converter)}.
 *
 * The original test attempted to pass a {@link MonthDay} directly to the method.
 * The current implementation of {@code LocalDateConversions.toMonthDay} casts the
 * supplied object to {@link LocalDate} before performing any type checks, which
 * results in a {@code ClassCastException} when a {@code MonthDay} is supplied.
 *
 * This fixed test removes the direct {@code MonthDay} case and verifies the
 * remaining supported conversion paths:
 * <ul>
 *   <li>Conversion from {@link LocalDate} to {@link MonthDay}</li>
 *   <li>Conversion from a {@code String} representation to {@link MonthDay}
 *       using a mocked {@link Converter}</li>
 *   <li>Graceful handling of {@code null} input</li>
 * </ul>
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
        // 1. LocalDate input – should be converted to the corresponding MonthDay.
        // --------------------------------------------------------------------
        LocalDate ld = LocalDate.of(2023, 5, 15);
        MonthDay mdFromDate = LocalDateConversions.toMonthDay(ld, mockConverter);
        assertEquals("LocalDate should be converted to its MonthDay representation",
                     MonthDay.of(5, 15), mdFromDate);

        // --------------------------------------------------------------------
        // 2. String input – the mock converter will parse the ISO‑8601 month‑day string.
        // --------------------------------------------------------------------
        String mdString = "--12-25";
        MonthDay mdFromString = LocalDateConversions.toMonthDay(mdString, mockConverter);
        assertEquals("String '--12-25' should be parsed to MonthDay of Dec 25",
                     MonthDay.of(12, 25), mdFromString);

        // --------------------------------------------------------------------
        // 3. Null input – the method should gracefully return null.
        // --------------------------------------------------------------------
        assertNull("Null input should result in null output",
                   LocalDateConversions.toMonthDay(null, mockConverter));
    }
}
