package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.math.BigInteger;
import java.sql.Date;

public class BigIntegerConversions_toSqlDate_4_SBTest {

    @Test
    public void testToSqlDate() {
        // Arrange: a known epoch‑millisecond value represented as a BigInteger
        long epochMillis = 1622548800000L; // 2021‑06‑01T00:00:00Z
        BigInteger from = BigInteger.valueOf(epochMillis);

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
