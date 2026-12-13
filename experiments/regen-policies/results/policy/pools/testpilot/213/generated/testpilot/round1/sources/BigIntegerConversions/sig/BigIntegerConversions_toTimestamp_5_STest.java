package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.sql.Timestamp;

import static org.junit.Assert.*;

public class BigIntegerConversions_toTimestamp_5_STest {

    @Test
    public void testToTimestamp() {
        // Create a mock Converter – the method under test may delegate to it for non‑BigInteger inputs.
        Converter mockConverter = Mockito.mock(Converter.class);

        // -----------------------------------------------------------------
        // 1) Direct conversion from a BigInteger representing epoch milliseconds.
        // -----------------------------------------------------------------
        long epochMillis = 1_622_548_800_123L;               // 2021‑06‑01 12:00:00.123 UTC
        BigInteger bigInt = BigInteger.valueOf(epochMillis);
        Timestamp ts = BigIntegerConversions.toTimestamp(bigInt, mockConverter);
        assertNotNull("Timestamp should not be null for a valid BigInteger", ts);
        assertEquals("Timestamp milliseconds must match the BigInteger value", epochMillis, ts.getTime());

        // -----------------------------------------------------------------
        // 2) Null source should yield a null result (no conversion attempted).
        // -----------------------------------------------------------------
        assertNull("Null source must produce null Timestamp",
                BigIntegerConversions.toTimestamp(null, mockConverter));

        // -----------------------------------------------------------------
        // 3) Conversion when the source is not a BigInteger.
        //    The method is expected to ask the Converter to turn the source into a BigInteger.
        // -----------------------------------------------------------------
        String sourceString = "1234567890"; // represents 1970‑01‑15 06:56:07.890 UTC
        BigInteger expectedBigInt = new BigInteger(sourceString);
        // Configure the mock to return the expected BigInteger when asked.
        Mockito.when(mockConverter.convert(BigInteger.class, sourceString)).thenReturn(expectedBigInt);

        Timestamp tsFromString = BigIntegerConversions.toTimestamp(sourceString, mockConverter);
        assertNotNull("Timestamp should be produced when source is convertible via Converter", tsFromString);
        assertEquals("Timestamp milliseconds must match the converted BigInteger value",
                expectedBigInt.longValue(), tsFromString.getTime());

        // Verify that the mock was invoked exactly once for the non‑BigInteger case.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(BigInteger.class, sourceString);
    }
}
