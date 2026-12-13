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
        // Arrange – a mock Converter (the implementation does not use it for the current logic)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – conversion of zero (epoch start)
        Date epochDate = BigIntegerConversions.toSqlDate(BigInteger.ZERO, mockConverter);
        assertEquals(new Date(0L), epochDate);

        // Act & Assert – conversion of a known timestamp (2021‑06‑01 00:00:00 UTC)
        long millis = 1622505600000L; // 2021‑06‑01
        Date expected = new Date(millis);
        Date actual = BigIntegerConversions.toSqlDate(BigInteger.valueOf(millis), mockConverter);
        assertEquals(expected, actual);

        // Act & Assert – null input should yield null (no exception)
        assertNull(BigIntegerConversions.toSqlDate(null, mockConverter));
    }
}
