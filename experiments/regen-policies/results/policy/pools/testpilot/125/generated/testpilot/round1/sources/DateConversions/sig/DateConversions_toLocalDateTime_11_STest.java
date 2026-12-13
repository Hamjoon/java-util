package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

/**
 * Tests for {@link DateConversions#toLocalDateTime(Object, Converter)}.
 */
public class DateConversions_toLocalDateTime_11_STest {

    @Test
    public void testToLocalDateTime() {
        // Arrange – a mock Converter (not used for the built‑in types we test)
        Converter converter = Mockito.mock(Converter.class);

        // 1. Convert a java.util.Date (epoch) to LocalDateTime
        Date epochDate = new Date(0L); // 1970‑01‑01T00:00:00Z
        LocalDateTime expectedFromDate = LocalDateTime.ofInstant(epochDate.toInstant(), ZoneId.systemDefault());
        LocalDateTime actualFromDate = DateConversions.toLocalDateTime(epochDate, converter);
        assertEquals("Conversion from java.util.Date failed", expectedFromDate, actualFromDate);

        // 2. Pass‑through of an already‑LocalDateTime instance
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime actualNow = DateConversions.toLocalDateTime(now, converter);
        assertSame("LocalDateTime instance should be returned unchanged", now, actualNow);

        // 3. Null input should yield null output
        assertNull("Null input must return null", DateConversions.toLocalDateTime(null, converter));
    }
}
