package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

import static org.junit.Assert.*;

public class LocalDateTimeConversions_toTimestamp_10_STest {

    /**
     * Creates a mock {@link Converter} whose {@link Converter#getOptions()} method returns a
     * {@link ConverterOptions} mock that supplies a non‑null {@link ZoneId}. This satisfies the
     * internal implementation of {@link LocalDateTimeConversions#toTimestamp(Object, Converter)},
     * which expects {@code converter.getOptions().getZoneId()} to be non‑null.
     *
     * @return a fully stubbed {@link Converter} mock ready for use in the tests
     */
    private static Converter mockConverterWithZone() {
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.systemDefault());
        return converter;
    }

    @Test
    public void testToTimestamp() {
        Converter converter = mockConverterWithZone();

        // ----- LocalDateTime conversion -----
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 17, 12, 34, 56, 123_000_000); // 123 ms
        Timestamp expectedFromLdt = Timestamp.valueOf(ldt);
        Timestamp actualFromLdt = LocalDateTimeConversions.toTimestamp(ldt, converter);
        assertEquals("Timestamp from LocalDateTime should match Timestamp.valueOf()", expectedFromLdt, actualFromLdt);

        // ----- java.util.Date conversion -----
        long epochMillis = 1684320896123L; // arbitrary epoch milliseconds
        Date date = new Date(epochMillis);
        Timestamp expectedFromDate = new Timestamp(epochMillis);
        Timestamp actualFromDate = LocalDateTimeConversions.toTimestamp(date, converter);
        assertEquals("Timestamp from java.util.Date should reflect the same epoch milliseconds", expectedFromDate, actualFromDate);

        // ----- Null handling -----
        Timestamp nullResult = LocalDateTimeConversions.toTimestamp(null, converter);
        assertNull("Converting null should return null", nullResult);
    }
}
