package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.sql.Date;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link ZonedDateTimeConversions#toSqlDate(Object, Converter)}.
 *
 * The original test passed a {@code String} as the source value, which caused a
 * {@code ClassCastException} because the conversion implementation expects a
 * {@code ZonedDateTime} (or a value that can be converted to one).  The test now
 * supplies a proper {@code ZonedDateTime} instance that represents the same
 * epoch‑millis value used for the expected {@code java.sql.Date}.
 */
public class ZonedDateTimeConversions_toSqlDate_11_SBTest {

    @Test
    public void testToSqlDate() {
        // Arrange – a known epoch‑millis value and a mock Converter (not used in this path)
        long epochMillis = 1622505600000L; // 2021‑06‑01T00:00:00Z
        ZonedDateTime zdt = Instant.ofEpochMilli(epochMillis).atZone(ZoneOffset.UTC);

        Converter converter = Mockito.mock(Converter.class);
        // The conversion method does not call the converter for a ZonedDateTime source,
        // but we keep the mock to match the original method signature.
        Mockito.when(converter.convert(Mockito.any(), Mockito.any()))
               .thenThrow(new AssertionError("Converter should not be invoked for ZonedDateTime input"));

        // Act – invoke the method under test
        Date result = ZonedDateTimeConversions.toSqlDate(zdt, converter);

        // Assert – the returned java.sql.Date must wrap the same epoch‑millis value
        assertEquals(new Date(epochMillis), result);
    }
}
