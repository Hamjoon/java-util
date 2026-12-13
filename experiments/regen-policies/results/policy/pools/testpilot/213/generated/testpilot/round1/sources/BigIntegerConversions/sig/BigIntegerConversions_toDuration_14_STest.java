package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.time.Duration;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link BigIntegerConversions#toDuration(Object, Converter)}.
 */
public class BigIntegerConversions_toDuration_14_STest {

    @Test
    public void testToDuration() {
        // Arrange: a BigInteger that we want to convert and a mock Converter.
        BigInteger source = new BigInteger("12345");
        Converter mockConverter = Mockito.mock(Converter.class);

        // The implementation of toDuration is expected to ask the Converter to turn the
        // supplied object into a Long (seconds) and then build a Duration from that.
        // We stub the mock to return a known value (10 seconds) regardless of the
        // actual BigInteger value.
        Mockito.when(mockConverter.convert(source, Long.class)).thenReturn(10L);

        // Act: invoke the method under test.
        Duration result = BigIntegerConversions.toDuration(source, mockConverter);

        // Assert: the result should be a Duration of the stubbed number of seconds.
        assertEquals(Duration.ofSeconds(10L), result);

        // Verify that the converter was called exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(source, Long.class);
    }
}
