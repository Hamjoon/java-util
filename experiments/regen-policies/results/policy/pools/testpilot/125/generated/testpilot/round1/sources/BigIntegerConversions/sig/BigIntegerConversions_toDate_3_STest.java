package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.math.BigInteger;
import java.util.Date;

/**
 * Tests for {@link BigIntegerConversions#toDate(Object, Converter)}.
 */
public class BigIntegerConversions_toDate_3_STest {

    @Test
    public void testToDate() {
        // Arrange – a known epoch millisecond value wrapped in a BigInteger
        BigInteger epochMillis = BigInteger.valueOf(1_622_548_800_000L); // 2021‑06‑01T00:00:00Z
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the BigInteger to a Date
        Date result = BigIntegerConversions.toDate(epochMillis, mockConverter);

        // Assert – the conversion should succeed and the time must match the original long value
        assertNotNull("Resulting Date should not be null", result);
        assertEquals("Date milliseconds should equal the BigInteger value",
                     epochMillis.longValue(), result.getTime());

        // Additional edge‑case checks in the same test method

        // Null source should yield null (no exception)
        assertNull("Null source should return null",
                   BigIntegerConversions.toDate(null, mockConverter));

        // Non‑BigInteger source – the method is expected to return null rather than throw
        Object notABigInteger = "12345";
        Date nonBigResult = BigIntegerConversions.toDate(notABigInteger, mockConverter);
        assertThat("Non‑BigInteger source should return null", nonBigResult, Matchers.nullValue());
    }
}
