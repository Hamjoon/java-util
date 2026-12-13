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
 *
 * The {@code BigIntegerConversions.toDate} implementation interprets a {@link BigInteger}
 * as a number of **nanoseconds** since the epoch.  Therefore the test must supply a value
 * expressed in nanoseconds and verify that the resulting {@link Date} contains the
 * correct millisecond value.
 */
public class BigIntegerConversions_toDate_3_STest {

    @Test
    public void testToDate() {
        // ------------------------------------------------------------
        // Arrange – a known epoch millisecond value expressed in nanoseconds
        // ------------------------------------------------------------
        // 2021‑06‑01T00:00:00Z = 1_622_548_800_000 milliseconds since epoch
        // Convert to nanoseconds for the conversion method.
        BigInteger epochNanos = new BigInteger("1622548800000000000"); // 1_622_548_800_000 * 1_000_000
        Converter mockConverter = Mockito.mock(Converter.class);

        // ------------------------------------------------------------
        // Act – convert the BigInteger (nanoseconds) to a Date
        // ------------------------------------------------------------
        Date result = BigIntegerConversions.toDate(epochNanos, mockConverter);

        // ------------------------------------------------------------
        // Assert – the conversion should succeed and the time must match the original milliseconds
        // ------------------------------------------------------------
        assertNotNull("Resulting Date should not be null", result);
        assertEquals("Date milliseconds should equal the original epoch milliseconds",
                     1_622_548_800_000L, result.getTime());

        // ------------------------------------------------------------
        // Additional edge‑case checks in the same test method
        // ------------------------------------------------------------

        // Null source should yield null (no exception)
        assertNull("Null source should return null",
                   BigIntegerConversions.toDate(null, mockConverter));

        // Non‑BigInteger source – the method is expected to return null rather than throw
        Object notABigInteger = "12345";
        Date nonBigResult = BigIntegerConversions.toDate(notABigInteger, mockConverter);
        assertThat("Non‑BigInteger source should return null", nonBigResult, Matchers.nullValue());
    }
}
