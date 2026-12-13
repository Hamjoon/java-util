package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

/**
 * Tests for {@link DateConversions#toLocalDate(Object, Converter)}.
 */
public class DateConversions_toLocalDate_12_STest {

    @Test
    public void testToLocalDate() {
        // ------------------------------------------------------------
        // 1) Convert a java.util.Date that represents 2021‑05‑20 at
        //    start‑of‑day in the default system zone.
        // ------------------------------------------------------------
        LocalDate expected = LocalDate.of(2021, 5, 20);
        Date utilDate = Date.from(expected.atStartOfDay(ZoneId.systemDefault()).toInstant());

        // The Converter argument is not used for the built‑in Date → LocalDate
        // conversion, but we provide a mock to satisfy the method signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        LocalDate resultFromDate = DateConversions.toLocalDate(utilDate, mockConverter);
        assertEquals("Conversion from java.util.Date should yield the correct LocalDate",
                     expected, resultFromDate);

        // ------------------------------------------------------------
        // 2) Pass a LocalDate directly – the method should return the same
        //    instance (or an equal one) without invoking the Converter.
        // ------------------------------------------------------------
        LocalDate direct = LocalDate.of(1999, 12, 31);
        LocalDate resultFromLocalDate = DateConversions.toLocalDate(direct, mockConverter);
        assertEquals("Passing a LocalDate should return an equal LocalDate",
                     direct, resultFromLocalDate);

        // Verify that the mock Converter was never called – the built‑in
        // conversion paths should not delegate to it.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
