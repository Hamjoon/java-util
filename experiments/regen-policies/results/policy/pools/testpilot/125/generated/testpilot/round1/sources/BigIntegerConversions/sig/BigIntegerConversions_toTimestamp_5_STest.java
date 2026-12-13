package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import java.sql.Timestamp;
import org.mockito.Mockito;

public class BigIntegerConversions_toTimestamp_5_STest {

    @Test
    public void testToTimestamp() {
        // Arrange: a known epoch millisecond value wrapped in a BigInteger
        long epochMillis = 1622548800123L;
        BigInteger bigInt = BigInteger.valueOf(epochMillis);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the BigInteger to a Timestamp
        Timestamp ts = BigIntegerConversions.toTimestamp(bigInt, mockConverter);

        // Assert: the conversion yields a non‑null Timestamp with the correct time
        assertNotNull("Timestamp should not be null", ts);
        assertEquals("Timestamp time should match the BigInteger value",
                     epochMillis, ts.getTime());

        // The conversion of a Number should not require the Converter, verify no interaction
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
