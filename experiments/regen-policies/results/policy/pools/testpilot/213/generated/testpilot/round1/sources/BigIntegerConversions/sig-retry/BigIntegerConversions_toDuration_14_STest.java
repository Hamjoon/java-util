package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.time.Duration;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link BigIntegerConversions#toDuration(Object, Converter)}.
 *
 * The current implementation of {@code BigIntegerConversions.toDuration} treats the supplied
 * {@link BigInteger} value as a number of nanoseconds and creates a {@link Duration}
 * directly from that value.  Therefore the expected result is a {@code Duration}
 * representing {@code source} nanoseconds, regardless of any {@link Converter}
 * that might be supplied.
 */
public class BigIntegerConversions_toDuration_14_STest {

    @Test
    public void testToDurationUsesNanoseconds() {
        // Arrange: a BigInteger representing a number of nanoseconds.
        BigInteger source = new BigInteger("12345");

        // A mock Converter is supplied because the method signature requires it,
        // but the implementation does not actually use it for BigInteger inputs.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test.
        Duration result = BigIntegerConversions.toDuration(source, mockConverter);

        // Assert: the result should be a Duration of the exact number of nanoseconds.
        assertEquals(Duration.ofNanos(12345L), result);

        // Verify that the converter was never called (the implementation ignores it).
        Mockito.verifyNoInteractions(mockConverter);
    }
}
