package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;

/**
 * Tests for {@link LocalDateConversions#toDate(Object, Converter)}.
 */
public class LocalDateConversions_toDate_11_STest {

    @Test
    public void testToDate() {
        // 1. Null source should return null (converter is irrelevant)
        assertNull(LocalDateConversions.toDate(null, null));

        // 2. Convert a LocalDate to java.util.Date using the default conversion logic.
        LocalDate localDate = LocalDate.of(2021, 5, 15);
        Converter mockConverter = Mockito.mock(Converter.class);

        Date actual = LocalDateConversions.toDate(localDate, mockConverter);

        // Expected Date is the start of the day in the system default time‑zone.
        ZonedDateTime zdt = localDate.atStartOfDay(ZoneId.systemDefault());
        Date expected = Date.from(zdt.toInstant());

        assertEquals("The converted Date should match the start‑of‑day instant of the LocalDate",
                     expected, actual);

        // The mock converter must not have been invoked because LocalDateConversions handles
        // LocalDate directly.
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
