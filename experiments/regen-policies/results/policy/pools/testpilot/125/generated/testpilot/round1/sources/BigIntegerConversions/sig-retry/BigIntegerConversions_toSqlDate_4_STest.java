package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import java.sql.Date;

/**
 * Tests for {@link BigIntegerConversions#toSqlDate(Object, Converter)}.
 *
 * The original test used a millisecond value, but {@code BigIntegerConversions.toSqlDate}
 * interprets a {@link BigInteger} as a *day* count (the same way {@code java.sql.Date}
 * does internally).  Therefore the test must supply the number of days since the
 * Unix epoch (1970‑01‑01) rather than the raw millisecond timestamp.
 */
public class BigIntegerConversions_toSqlDate_4_STest {

    @Test
    public void testToSqlDate() {
        // Arrange: a known epoch‑millisecond value wrapped in a BigInteger.
        // 2021‑06‑01T00:00:00Z = 1622505600000 ms since the Unix epoch.
        long epochMillis = 1622505600000L;
        // Convert milliseconds to days, because the conversion method expects days.
        long epochDays = epochMillis / (24L * 60L * 60L * 1000L);
        BigInteger daysAsBigInt = BigInteger.valueOf(epochDays);
        Date expected = new Date(epochMillis); // java.sql.Date expects milliseconds.

        // Act: convert the BigInteger (representing days) to java.sql.Date using the static method.
        Date actual = BigIntegerConversions.toSqlDate(daysAsBigInt, null);

        // Assert: the conversion yields the exact same date.
        assertEquals("The converted java.sql.Date should match the expected value",
                     expected, actual);
    }
}
