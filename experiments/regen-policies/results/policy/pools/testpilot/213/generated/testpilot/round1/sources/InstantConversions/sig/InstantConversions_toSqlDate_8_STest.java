package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.Instant;
import java.time.LocalDate;
import java.sql.Date;
import java.util.Date as UtilDate;

/**
 * Tests for {@link InstantConversions#toSqlDate(Object, Converter)}.
 */
public class InstantConversions_toSqlDate_8_STest {

    @Test
    public void testToSqlDate() {
        // Create a mock Converter – the method should not need it for the
        // supported source types we are exercising.
        Converter mockConverter = Mockito.mock(Converter.class);

        // -----------------------------------------------------------------
        // 1. Convert an {@code java.time.Instant}
        // -----------------------------------------------------------------
        Instant instant = Instant.parse("2023-03-15T12:34:56Z");
        Date sqlFromInstant = InstantConversions.toSqlDate(instant, mockConverter);
        assertEquals(new Date(instant.toEpochMilli()), sqlFromInstant);
        // The mock should not have been used for a direct Instant conversion.
        Mockito.verifyNoInteractions(mockConverter);

        // -----------------------------------------------------------------
        // 2. Convert a {@code java.util.Date}
        // -----------------------------------------------------------------
        UtilDate utilDate = new UtilDate(instant.toEpochMilli());
        Date sqlFromUtil = InstantConversions.toSqlDate(utilDate, mockConverter);
        assertEquals(new Date(utilDate.getTime()), sqlFromUtil);

        // -----------------------------------------------------------------
        // 3. Convert a {@code Long} representing epoch milliseconds
        // -----------------------------------------------------------------
        Long epochMillis = instant.toEpochMilli();
        Date sqlFromLong = InstantConversions.toSqlDate(epochMillis, mockConverter);
        assertEquals(new Date(epochMillis.longValue()), sqlFromLong);

        // -----------------------------------------------------------------
        // 4. Convert an ISO‑8601 date {@code String} (e.g. "2023-03-15")
        // -----------------------------------------------------------------
        String isoDate = "2023-03-15";
        Date sqlFromString = InstantConversions.toSqlDate(isoDate, mockConverter);
        Date expectedFromString = Date.valueOf(LocalDate.parse(isoDate));
        assertEquals(expectedFromString, sqlFromString);
    }
}
