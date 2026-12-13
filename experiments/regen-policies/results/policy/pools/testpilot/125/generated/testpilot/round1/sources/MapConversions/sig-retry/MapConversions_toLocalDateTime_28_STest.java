package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

import static org.junit.Assert.*;

public class MapConversions_toLocalDateTime_28_STest {

    @Test
    public void testToLocalDateTime() {
        // Create a mock Converter – it will only be used for the String case.
        Converter converter = Mockito.mock(Converter.class);

        // -----------------------------------------------------------------
        // 1. When the source object is already a LocalDateTime it should be
        //    returned unchanged (same reference).
        // -----------------------------------------------------------------
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime fromLdt = MapConversions.toLocalDateTime(now, converter);
        assertSame("LocalDateTime should be returned unchanged", now, fromLdt);

        // -----------------------------------------------------------------
        // 2. When the source object is a java.util.Date it should be converted
        //    to a LocalDateTime that matches the standard Date‑>LocalDateTime
        //    conversion (using the system default zone).
        // -----------------------------------------------------------------
        Date epoch = new Date(0L); // 1970‑01‑01T00:00:00Z
        LocalDateTime expectedFromDate = epoch.toInstant()
                                               .atZone(ZoneId.systemDefault())
                                               .toLocalDateTime();
        LocalDateTime fromDate = MapConversions.toLocalDateTime(epoch, converter);
        assertEquals("Date should be converted to the correct LocalDateTime", expectedFromDate, fromDate);

        // -----------------------------------------------------------------
        // 3. When the source object is a String the method delegates to the
        //    supplied Converter.  We stub the mock to return the expected value.
        // -----------------------------------------------------------------
        String isoString = "2023-01-02T03:04:05";
        LocalDateTime expectedFromString = LocalDateTime.parse(isoString);
        Mockito.when(converter.convert(isoString, LocalDateTime.class)).thenReturn(expectedFromString);

        LocalDateTime fromString = MapConversions.toLocalDateTime(isoString, converter);
        assertEquals("String should be converted via the Converter", expectedFromString, fromString);
        Mockito.verify(converter).convert(isoString, LocalDateTime.class);
    }
}
