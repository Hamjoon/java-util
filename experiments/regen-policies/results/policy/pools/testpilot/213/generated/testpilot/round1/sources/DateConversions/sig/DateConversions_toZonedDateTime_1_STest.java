package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;

/**
 * Tests for {@link DateConversions#toZonedDateTime(Object, Converter)}.
 */
public class DateConversions_toZonedDateTime_1_STest {

    @Test
    public void testToZonedDateTime() {
        // 1️⃣  When the source object is already a ZonedDateTime it should be returned unchanged.
        ZonedDateTime originalZdt = ZonedDateTime.of(2023, 5, 10, 12, 30, 0, 0, ZoneId.of("UTC"));
        ZonedDateTime resultFromZdt = DateConversions.toZonedDateTime(originalZdt, null);
        assertSame("ZonedDateTime should be returned as‑is when already a ZonedDateTime", originalZdt, resultFromZdt);

        // 2️⃣  When the source object is a java.util.Date it should be converted to a ZonedDateTime
        //     using the system default time‑zone.
        Date javaUtilDate = Date.from(originalZdt.toInstant());
        ZonedDateTime expectedFromDate = originalZdt.withZoneSameInstant(ZoneId.systemDefault());
        ZonedDateTime resultFromDate = DateConversions.toZonedDateTime(javaUtilDate, null);
        assertEquals("Date should be converted to ZonedDateTime with system default zone",
                expectedFromDate, resultFromDate);

        // 3️⃣  When the source object is a String the method should delegate to the supplied Converter.
        String isoString = "2023-05-10T12:30:00Z";
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(isoString, ZonedDateTime.class)).thenReturn(originalZdt);

        ZonedDateTime resultFromString = DateConversions.toZonedDateTime(isoString, mockConverter);
        assertEquals("String conversion should be delegated to the Converter", originalZdt, resultFromString);
        Mockito.verify(mockConverter, Mockito.times(1))
                .convert(isoString, ZonedDateTime.class);
    }
}
