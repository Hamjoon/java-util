package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.util.Date;

/**
 * Tests for {@link BigIntegerConversions#toDate(Object, Converter)}.
 */
public class BigIntegerConversions_toDate_3_STest {

    @Test
    public void testToDate() {
        // 1. Direct conversion from a BigInteger representing epoch nanoseconds.
        // BigIntegerConversions treats the incoming value as nanoseconds and converts it to milliseconds.
        long epochMillis = 1622548800000L; // 2021‑06‑01T12:00:00Z
        long epochNanos = epochMillis * 1_000_000L; // convert milliseconds to nanoseconds
        BigInteger bigInt = BigInteger.valueOf(epochNanos);
        Date fromBigInt = BigIntegerConversions.toDate(bigInt, null);
        assertEquals(new Date(epochMillis), fromBigInt);

        // 2. Null source should yield null (no conversion attempted).
        assertNull(BigIntegerConversions.toDate(null, null));

        // 3. Non‑BigInteger source should be delegated to the supplied Converter.
        Object nonBigInt = "2021-06-01T12:00:00Z";
        Converter mockConverter = Mockito.mock(Converter.class);
        Date expectedDate = new Date(epochMillis);
        Mockito.when(mockConverter.convert(nonBigInt, Date.class)).thenReturn(expectedDate);

        Date delegatedResult = BigIntegerConversions.toDate(nonBigInt, mockConverter);
        assertSame(expectedDate, delegatedResult);
        Mockito.verify(mockConverter).convert(nonBigInt, Date.class);
    }
}
