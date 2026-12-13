package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import org.mockito.Mockito;

/**
 * Tests for {@link LocalDateConversions#toZonedDateTime(Object, Converter)}.
 */
public class LocalDateConversions_toZonedDateTime_4_STest {

    @Test
    public void testToZonedDateTime() {
        // --------------------------------------------------------------------
        // 1. When the source object is already a ZonedDateTime it should be
        //    returned unchanged (identity semantics).
        // --------------------------------------------------------------------
        ZonedDateTime now = ZonedDateTime.now();
        ZonedDateTime resultFromZdt = LocalDateConversions.toZonedDateTime(now, null);
        assertSame("ZonedDateTime should be returned unchanged", now, resultFromZdt);

        // --------------------------------------------------------------------
        // 2. When the source object is a LocalDate it should be converted to a
        //    ZonedDateTime at the start of the day in the system default zone.
        // --------------------------------------------------------------------
        LocalDate localDate = LocalDate.of(2021, 5, 15);
        ZonedDateTime expectedFromLocalDate = localDate.atStartOfDay(ZoneId.systemDefault());

        // Use a mock Converter – the conversion logic for LocalDate does not
        // require any interaction with the Converter, but we provide one to
        // satisfy the method signature.
        Converter mockConverter = Mockito.mock(Converter.class);
        ZonedDateTime resultFromLocalDate = LocalDateConversions.toZonedDateTime(localDate, mockConverter);

        assertEquals("LocalDate should be converted to start‑of‑day ZonedDateTime",
                     expectedFromLocalDate, resultFromLocalDate);
    }
}
