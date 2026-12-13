package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigInteger;
import java.time.Duration;

/**
 * Tests for {@link BigIntegerConversions#toDuration(Object, Converter)}.
 */
public class BigIntegerConversions_toDuration_13_STest {

    @Test
    public void testToDuration() {
        // Arrange: mock a Converter that will return a specific BigInteger when asked to convert.
        Converter converter = Mockito.mock(Converter.class);
        BigInteger expectedBigInt = new BigInteger("12345");
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(BigInteger.class)))
               .thenReturn(expectedBigInt);

        // Act: invoke the method under test.
        Duration actual = BigIntegerConversions.toDuration("does-not-matter", converter);

        // Assert: the Duration should represent the same number of seconds as the BigInteger value.
        Duration expected = Duration.ofSeconds(expectedBigInt.longValue());
        assertEquals("Duration should be created from the BigInteger's long value (seconds).",
                     expected, actual);
    }
}
