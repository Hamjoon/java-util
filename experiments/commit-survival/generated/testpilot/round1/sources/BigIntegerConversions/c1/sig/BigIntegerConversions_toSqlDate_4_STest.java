package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.sql.Date;

/**
 * Tests for {@link BigIntegerConversions#toSqlDate(Object, Converter)}.
 */
public class BigIntegerConversions_toSqlDate_4_STest {

    @Test
    public void testToSqlDate() {
        // Arrange – a known epoch millisecond value and a mock Converter (not used by the method)
        long epochMillis = 1622505600000L; // 2021‑06‑01 00:00:00 UTC
        BigInteger from = BigInteger.valueOf(epochMillis);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the BigInteger to java.sql.Date
        Date sqlDate = BigIntegerConversions.toSqlDate(from, mockConverter);

        // Assert – the conversion should produce a Date with the same epoch milliseconds
        assertNotNull("Resulting java.sql.Date should not be null", sqlDate);
        assertEquals("Converted date does not match expected epoch milliseconds",
                new Date(epochMillis), sqlDate);

        // Additional check – null input should yield null output
        assertNull("Null input should return null", BigIntegerConversions.toSqlDate(null, mockConverter));
    }
}
