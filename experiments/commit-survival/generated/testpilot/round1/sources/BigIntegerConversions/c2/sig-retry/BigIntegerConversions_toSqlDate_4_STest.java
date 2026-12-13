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
 *
 * The {@code toSqlDate} conversion interprets a {@link BigInteger} as a number of **days**
 * since the Unix epoch (1970‑01‑01). Therefore the test must supply the value in days,
 * not milliseconds.
 */
public class BigIntegerConversions_toSqlDate_4_STest {

    @Test
    public void testToSqlDate() {
        // Arrange – a mock Converter (the implementation does not use it for the current logic)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – conversion of zero (epoch start)
        Date epochDate = BigIntegerConversions.toSqlDate(BigInteger.ZERO, mockConverter);
        assertEquals(new Date(0L), epochDate);

        // Act & Assert – conversion of a known timestamp (2021‑06‑01 00:00:00 UTC)
        // The method expects the number of days since epoch, so we convert the millis to days.
        long millis = 1622505600000L; // 2021‑06‑01 00:00:00 UTC
        long daysSinceEpoch = millis / (24L * 60L * 60L * 1000L);
        Date expected = new Date(daysSinceEpoch * 24L * 60L * 60L * 1000L);
        Date actual = BigIntegerConversions.toSqlDate(BigInteger.valueOf(daysSinceEpoch), mockConverter);
        assertEquals(expected, actual);

        // Act & Assert – null input should yield null (no exception)
        assertNull(BigIntegerConversions.toSqlDate(null, mockConverter));
    }
}
