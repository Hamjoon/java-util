package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigInteger;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;

public class BigIntegerConversions_toDuration_14_SBTest {

    @Test
    public void testToDuration() {
        // Arrange: create a dummy Converter (not used by the method but required by signature)
        Converter dummyConverter = Mockito.mock(Converter.class);

        // Define test cases: each entry is {nanoseconds, expected seconds, expected nanos}
        List<Object[]> cases = Arrays.asList(
                new Object[]{BigInteger.ZERO, 0L, 0},
                new Object[]{BigInteger.valueOf(5_000_000_001L), 5L, 1},
                new Object[]{BigInteger.valueOf(-3_000_000_500L), -3L, -500},
                new Object[]{new BigInteger("1234567890123456789"), // large positive value
                        new BigInteger("1234567890123456789").divide(BigInteger.valueOf(1_000_000_000L)).longValue(),
                        new BigInteger("1234567890123456789").remainder(BigInteger.valueOf(1_000_000_000L)).intValue()},
                new Object[]{new BigInteger("-9876543210987654321"), // large negative value
                        new BigInteger("-9876543210987654321").divide(BigInteger.valueOf(1_000_000_000L)).longValue(),
                        new BigInteger("-9876543210987654321").remainder(BigInteger.valueOf(1_000_000_000L)).intValue()}
        );

        // Act & Assert
        for (Object[] c : cases) {
            BigInteger nanoseconds = (BigInteger) c[0];
            long expectedSeconds = (Long) c[1];
            int expectedNanos = (Integer) c[2];

            Duration result = BigIntegerConversions.toDuration(nanoseconds, dummyConverter);
            Duration expected = Duration.ofSeconds(expectedSeconds, expectedNanos);

            assertEquals("Failed for input: " + nanoseconds, expected, result);
        }
    }
}
