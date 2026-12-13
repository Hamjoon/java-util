package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import java.time.Duration;

/**
 * Tests for {@link BigIntegerConversions#toDuration(Object, Converter)}.
 */
public class BigIntegerConversions_toDuration_13_STest {

    @Test
    public void testToDuration() {
        // Arrange: create a BigInteger that will be used as the source value.
        BigInteger sourceBigInt = new BigInteger("12345");

        // Act: invoke the method under test. The converter is not needed for this
        // particular code path, but we still pass a mock to satisfy the method signature.
        Converter converter = null; // not used by the current implementation
        Duration actual = BigIntegerConversions.toDuration(sourceBigInt, converter);

        // Assert: the Duration should represent the same number of seconds as the BigInteger value.
        Duration expected = Duration.ofSeconds(sourceBigInt.longValue());
        assertEquals("Duration should be created from the BigInteger's long value (seconds).",
                     expected, actual);
    }
}
