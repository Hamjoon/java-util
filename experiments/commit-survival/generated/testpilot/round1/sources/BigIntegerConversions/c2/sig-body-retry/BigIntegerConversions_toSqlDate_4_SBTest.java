package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import java.sql.Date;

/**
 * Tests for {@link BigIntegerConversions#toSqlDate(Object, Converter)}.
 */
public class BigIntegerConversions_toSqlDate_4_SBTest {

    @Test
    public void testToSqlDate() {
        // 2021-06-01 00:00:00 UTC in epoch milliseconds
        long epochMillis = 1622505600000L;
        BigInteger bigInt = BigInteger.valueOf(epochMillis);

        // The method under test does not require a real Converter for a BigInteger input
        Date sqlDate = BigIntegerConversions.toSqlDate(bigInt, null);

        assertNotNull("Resulting java.sql.Date should not be null", sqlDate);
        // java.sql.Date normalises the time component to midnight in the JVM's default time‑zone,
        // therefore we only assert the date string representation.
        assertEquals("The string representation should be the expected date",
                     "2021-06-01", sqlDate.toString());
    }
}
