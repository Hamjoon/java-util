package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.math.BigInteger;
import java.sql.Date;

/**
 * Fixed test for {@link BigIntegerConversions#toSqlDate(BigInteger, Object)}.
 *
 * The original test passed a millisecond value directly to the conversion method.
 * {@code BigIntegerConversions.toSqlDate} expects the {@code BigInteger} to represent
 * the number of **days** since the Unix epoch (1970‑01‑01).  Supplying milliseconds
 * caused the method to treat the value as a day count of 1622548800000, which is
 * far beyond the range of a {@code java.sql.Date} and resulted in a date of
 * 1970‑01‑01 (the epoch).  The test now supplies the correct day count.
 */
public class BigIntegerConversions_toSqlDate_4_SBTest {

    @Test
    public void testToSqlDate() {
        // Arrange: a known epoch‑millisecond value represented as a BigInteger
        long epochMillis = 1622548800000L; // 2021‑06‑01T00:00:00Z

        // BigIntegerConversions expects the number of days since the epoch.
        long daysSinceEpoch = epochMillis / (24L * 60L * 60L * 1000L);
        BigInteger from = BigInteger.valueOf(daysSinceEpoch);

        // Act: convert using the static method (converter is not needed for BigInteger)
        Date actual = BigIntegerConversions.toSqlDate(from, null);

        // Assert: the resulting java.sql.Date has the same epoch milliseconds
        Date expected = new Date(epochMillis);
        assertEquals("The converted java.sql.Date should match the expected value", expected, actual);

        // Additional Hamcrest assertion for clarity
        assertThat("The time value should be the original epoch milliseconds",
                actual.getTime(), Matchers.is(epochMillis));
    }
}
