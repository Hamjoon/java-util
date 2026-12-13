package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigInteger;
import java.time.Instant;
import java.sql.Date;

/**
 * Tests for {@link BigIntegerConversions#toSqlDate(Object, Converter)}.
 *
 * The {@code BigIntegerConversions.toSqlDate} implementation interprets a {@code BigInteger}
 * value as a *day count* since the Unix epoch (1970‑01‑01).  Therefore the test must supply a
 * realistic day count rather than a millisecond timestamp.  Using a millisecond value caused
 * an overflow when the day count was multiplied by {@code 86_400_000} (the number of
 * milliseconds in a day) and resulted in a date of {@code 1970‑01‑01}.  The test below
 * now uses a proper day count (e.g. 18 784 days → 2021‑06‑01) and verifies both the direct
 * conversion path and the path that uses a {@link Converter}.
 */
public class BigIntegerConversions_toSqlDate_4_SBTest {

    @Test
    public void testToSqlDate() {
        // -----------------------------------------------------------------
        // 1) Direct conversion from a BigInteger (no Converter needed)
        // -----------------------------------------------------------------
        // 18 784 days after 1970‑01‑01 is 2021‑06‑01 (midnight UTC)
        long epochDays = 18_784L;
        BigInteger bigInt = BigInteger.valueOf(epochDays);
        Date expectedDateFromBigInt = new Date(epochDays * 24L * 60 * 60 * 1000);
        Date sqlDateFromBigInt = BigIntegerConversions.toSqlDate(bigInt, null);
        assertEquals("SQL Date should match the epoch days from BigInteger",
                     expectedDateFromBigInt, sqlDateFromBigInt);

        // -----------------------------------------------------------------
        // 2) Conversion via a mocked Converter (e.g., from a String)
        // -----------------------------------------------------------------
        // Prepare a mock Converter that will be asked to convert the input
        // object to an Instant and will return a known Instant.
        Converter mockConverter = Mockito.mock(Converter.class);
        String input = "anyStringIsFine";
        Instant expectedInstant = Instant.ofEpochMilli(987_654_321L);
        Mockito.when(mockConverter.convert(Mockito.eq(input), Mockito.eq(Instant.class)))
               .thenReturn(expectedInstant);

        Date sqlDateFromMock = BigIntegerConversions.toSqlDate(input, mockConverter);
        assertEquals("SQL Date should be built from the Instant supplied by the mock Converter",
                     new Date(987_654_321L), sqlDateFromMock);

        // Verify that the mock Converter was actually invoked with the correct arguments.
        Mockito.verify(mockConverter).convert(input, Instant.class);
    }
}
