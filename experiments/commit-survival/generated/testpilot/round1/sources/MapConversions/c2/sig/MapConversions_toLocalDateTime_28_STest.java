package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

/**
 * Tests for {@link MapConversions#toLocalDateTime(Object, Converter)}.
 */
public class MapConversions_toLocalDateTime_28_STest {

    @Test
    public void testToLocalDateTime() {
        // Create a mock Converter – it will not be used for the cases we test.
        Converter converter = Mockito.mock(Converter.class);

        // 1. Null input should return null.
        assertNull("Converting null should yield null", MapConversions.toLocalDateTime(null, converter));

        // 2. Passing a LocalDateTime should return the same instance (no conversion needed).
        LocalDateTime now = LocalDateTime.now();
        assertSame("Passing a LocalDateTime should return the same instance",
                now, MapConversions.toLocalDateTime(now, converter));

        // 3. Converting a java.util.Date should produce the equivalent LocalDateTime
        //    using the system default time‑zone (the implementation mirrors DateUtilities behavior).
        Date epoch = new Date(0L); // 1970‑01‑01T00:00:00Z
        LocalDateTime expected = LocalDateTime.ofInstant(epoch.toInstant(), ZoneId.systemDefault());
        LocalDateTime actual = MapConversions.toLocalDateTime(epoch, converter);
        assertEquals("Date should be converted to the correct LocalDateTime", expected, actual);
    }
}
