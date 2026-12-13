package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigInteger;
import java.sql.Timestamp;

/**
 * Tests the static {@code toBigInteger(Object, Converter)} method of {@link TimestampConversions}.
 *
 * The current implementation of {@code TimestampConversions.toBigInteger} does **not** delegate to the
 * supplied {@link Converter}; it directly converts the {@link Timestamp} to a {@link BigInteger}
 * representing the number of nanoseconds since the epoch. This test therefore verifies that direct
 * conversion and also confirms that the provided {@code Converter} is not invoked.
 */
public class TimestampConversions_toBigInteger_3_SBTest {

    @Test
    public void testToBigInteger_directConversion() {
        // Arrange: a known Timestamp.
        Timestamp ts = new Timestamp(12_345L); // 12,345 milliseconds after epoch

        // Expected result: nanoseconds since epoch = milliseconds * 1_000_000
        BigInteger expectedResult = BigInteger.valueOf(ts.getTime())
                                                .multiply(BigInteger.valueOf(1_000_000L));

        // A mock Converter – it should never be used by the method under test.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test.
        BigInteger actualResult = TimestampConversions.toBigInteger(ts, mockConverter);

        // Assert: the conversion result matches the expected nanoseconds value.
        assertEquals("Timestamp should be converted to nanoseconds as a BigInteger",
                     expectedResult, actualResult);

        // Verify that the mock Converter was never called.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
