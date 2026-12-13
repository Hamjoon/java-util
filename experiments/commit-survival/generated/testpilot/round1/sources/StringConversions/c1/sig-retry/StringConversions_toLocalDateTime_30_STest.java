package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

/**
 * Tests for {@link StringConversions#toLocalDateTime(Object, Converter)}.
 */
public class StringConversions_toLocalDateTime_30_STest {

    /**
     * Helper method that creates a minimal {@link Converter} instance.
     * The real {@code Converter} class has a no‑arg constructor that
     * provides a default {@code Options} object, which is sufficient for
     * the {@code toLocalDateTime} conversion logic.
     *
     * @return a usable {@code Converter} instance
     */
    private static Converter createConverter() {
        return new Converter();
    }

    @Test
    public void testToLocalDateTime() {
        Converter converter = createConverter();

        // 1. Convert a well‑formatted ISO‑8601 string.
        String isoString = "2023-08-15T13:45:30";
        LocalDateTime expectedFromString = LocalDateTime.of(2023, 8, 15, 13, 45, 30);
        LocalDateTime actualFromString = StringConversions.toLocalDateTime(isoString, converter);
        assertEquals("ISO‑8601 string should be parsed correctly", expectedFromString, actualFromString);

        // 2. Convert a java.util.Date (using the system default zone).
        Date date = Date.from(expectedFromString.atZone(ZoneId.systemDefault()).toInstant());
        LocalDateTime actualFromDate = StringConversions.toLocalDateTime(date, converter);
        assertEquals("java.util.Date should be converted to the same LocalDateTime", expectedFromString, actualFromDate);

        // 3. Pass an existing LocalDateTime – the method should return it unchanged.
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime actualFromLdt = StringConversions.toLocalDateTime(now, converter);
        assertSame("Passing a LocalDateTime should return the same instance", now, actualFromLdt);

        // 4. Verify that a null input yields null (no exception should be thrown).
        assertNull("Null input should result in null output", StringConversions.toLocalDateTime(null, converter));
    }
}
