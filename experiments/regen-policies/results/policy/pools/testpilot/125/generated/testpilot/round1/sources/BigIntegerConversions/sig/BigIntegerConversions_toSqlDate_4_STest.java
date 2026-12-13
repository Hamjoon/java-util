package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import java.sql.Date;

/**
 * Tests for {@link BigIntegerConversions#toSqlDate(Object, Converter)}.
 */
public class BigIntegerConversions_toSqlDate_4_STest {

    @Test
    public void testToSqlDate() {
        // Arrange: a known epoch‑millisecond value wrapped in a BigInteger.
        // 2021‑06‑01T00:00:00Z = 1622505600000 ms since the Unix epoch.
        BigInteger epochMillis = BigInteger.valueOf(1622505600000L);
        Date expected = new Date(epochMillis.longValue());

        // Act: convert the BigInteger to java.sql.Date using the static method.
        Date actual = BigIntegerConversions.toSqlDate(epochMillis, null);

        // Assert: the conversion yields the exact same date.
        assertEquals("The converted java.sql.Date should match the expected value",
                     expected, actual);
    }
}
