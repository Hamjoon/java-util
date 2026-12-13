package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.sql.Date;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.LocalDate;

/**
 * Tests for {@link BigIntegerConversions#toSqlDate(Object, Converter)}.
 *
 * The {@code BigIntegerConversions.toSqlDate} implementation interprets a {@link BigInteger}
 * as a *day* count since the Unix epoch (1970‑01‑01).  The original test supplied a millisecond
 * value which caused the conversion to produce {@code 1970‑01‑01}.  This fixed test now
 * supplies the correct day count and verifies the conversion.
 */
public class BigIntegerConversions_toSqlDate_4_STest {

    @Test
    public void testToSqlDate() {
        // ------------------------------------------------------------
        // Arrange – a known epoch millisecond value and a mock Converter
        // ------------------------------------------------------------
        long epochMillis = 1622505600000L; // 2021‑06‑01 00:00:00 UTC

        // Convert the millisecond value to the *day* count expected by the method.
        long epochDay = Instant.ofEpochMilli(epochMillis)
                               .atZone(ZoneOffset.UTC)
                               .toLocalDate()
                               .toEpochDay();

        BigInteger from = BigInteger.valueOf(epochDay);
        Converter mockConverter = Mockito.mock(Converter.class);

        // ------------------------------------------------------------
        // Act – convert the BigInteger (day count) to java.sql.Date
        // ------------------------------------------------------------
        Date sqlDate = BigIntegerConversions.toSqlDate(from, mockConverter);

        // ------------------------------------------------------------
        // Assert – the conversion should produce a Date representing the same day
        // ------------------------------------------------------------
        assert sqlDate != null : "Resulting java.sql.Date should not be null";

        // Expected java.sql.Date is the epoch day multiplied back to milliseconds.
        Date expected = new Date(epochDay * 24L * 60L * 60L * 1000L);
        assert sqlDate.equals(expected) :
                "Converted date does not match expected epoch day. Expected: " + expected + ", but was: " + sqlDate;

        // Additional check – null input should yield null output
        assert BigIntegerConversions.toSqlDate(null, mockConverter) == null :
                "Null input should return null";
    }
}
