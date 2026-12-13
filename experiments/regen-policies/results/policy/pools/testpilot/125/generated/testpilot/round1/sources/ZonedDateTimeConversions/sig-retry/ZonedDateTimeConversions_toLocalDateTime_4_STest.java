package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;

/**
 * Tests for {@link ZonedDateTimeConversions#toLocalDateTime(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toLocalDateTime_4_STest {

    @Test
    public void testToLocalDateTime() {
        // -----------------------------------------------------------------
        // 1. Direct conversion from a ZonedDateTime instance.
        // -----------------------------------------------------------------
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneId.of("UTC"));
        LocalDateTime fromZdt = ZonedDateTimeConversions.toLocalDateTime(zdt, null);
        assertEquals("ZonedDateTime should be converted to its LocalDateTime part",
                zdt.toLocalDateTime(), fromZdt);

        // -----------------------------------------------------------------
        // 2. Conversion from an ISO‑8601 string that includes a zone/offset.
        // -----------------------------------------------------------------
        String isoString = "2023-05-10T15:30:45-04:00[America/New_York]";
        LocalDateTime fromString = ZonedDateTimeConversions.toLocalDateTime(isoString, null);
        ZonedDateTime parsed = ZonedDateTime.parse(isoString);
        assertEquals("ISO‑8601 string should be parsed to the same LocalDateTime as ZonedDateTime.parse",
                parsed.toLocalDateTime(), fromString);

        // -----------------------------------------------------------------
        // 3. Conversion from a java.util.Date (treated as an instant in the
        //    default system zone).
        // -----------------------------------------------------------------
        Date date = Date.from(zdt.toInstant());
        LocalDateTime fromDate = ZonedDateTimeConversions.toLocalDateTime(date, null);
        assertEquals("Date should be converted to the same LocalDateTime as the original ZonedDateTime",
                zdt.toLocalDateTime(), fromDate);

        // -----------------------------------------------------------------
        // 4. Delegation to a supplied Converter when the source type is not
        //    directly handled by ZonedDateTimeConversions.
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        Integer unsupportedSource = 12345;
        LocalDateTime delegatedResult = LocalDateTime.of(2000, 1, 1, 0, 0);

        // Stub the mock: when asked to convert the Integer to LocalDateTime, return the prepared value.
        Mockito.when(mockConverter.convert(Mockito.eq(unsupportedSource), Mockito.eq(LocalDateTime.class)))
               .thenReturn(delegatedResult);

        LocalDateTime fromUnsupported = ZonedDateTimeConversions.toLocalDateTime(unsupportedSource, mockConverter);
        assertEquals("When the source type is unsupported, the method should delegate to the provided Converter",
                delegatedResult, fromUnsupported);

        // Verify that the mock was indeed invoked with the correct arguments.
        Mockito.verify(mockConverter).convert(unsupportedSource, LocalDateTime.class);
    }
}
