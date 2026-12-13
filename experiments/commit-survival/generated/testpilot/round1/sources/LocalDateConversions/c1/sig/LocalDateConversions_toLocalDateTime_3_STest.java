package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

public class LocalDateConversions_toLocalDateTime_3_STest {

    @Test
    public void testToLocalDateTime() {
        /* -------------------------------------------------
         *  1) Convert a java.util.Date to LocalDateTime.
         *    The method should use the system default zone
         *    and must NOT invoke the supplied Converter.
         * ------------------------------------------------- */
        Instant instant = Instant.parse("2023-08-15T12:34:56Z");
        Date date = Date.from(instant);

        Converter dateConverter = mock(Converter.class); // no stubbing – should stay unused
        LocalDateTime fromDate = LocalDateConversions.toLocalDateTime(date, dateConverter);
        LocalDateTime expectedFromDate = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());

        assertEquals("Date should be converted to LocalDateTime using system default zone",
                expectedFromDate, fromDate);
        // Verify that the converter was never called for a Date input
        verifyZeroInteractions(dateConverter);

        /* -------------------------------------------------
         *  2) Convert a String that the method does NOT handle
         *    directly. In this case it must delegate to the
         *    provided Converter.
         * ------------------------------------------------- */
        String customString = "some‑custom‑format";
        LocalDateTime expectedFromString = LocalDateTime.of(2000, 1, 1, 0, 0);

        Converter stringConverter = mock(Converter.class);
        when(stringConverter.convert(customString, LocalDateTime.class))
                .thenReturn(expectedFromString);

        LocalDateTime fromString = LocalDateConversions.toLocalDateTime(customString, stringConverter);

        assertEquals("String conversion should be delegated to the Converter",
                expectedFromString, fromString);
        // Verify that the converter was called exactly once with the expected arguments
        verify(stringConverter, times(1)).convert(customString, LocalDateTime.class);
        verifyNoMoreInteractions(stringConverter);
    }
}
