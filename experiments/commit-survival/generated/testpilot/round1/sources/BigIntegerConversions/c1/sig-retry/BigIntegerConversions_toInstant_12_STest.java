package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.time.Instant;

import static org.junit.Assert.*;

public class BigIntegerConversions_toInstant_12_STest {

    @Test
    public void testToInstant() {
        // Arrange – a BigInteger that represents nanoseconds since the epoch
        BigInteger nanos = BigInteger.valueOf(1_234_567_890L);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the BigInteger to an Instant
        Instant result = BigIntegerConversions.toInstant(nanos, mockConverter);

        // Assert – the conversion should treat the value as nanoseconds
        // 1_234_567_890 nanoseconds = 1 second + 234,567,890 nanoseconds
        Instant expected = Instant.ofEpochSecond(1, 234_567_890L);
        assertEquals(expected, result);

        // Additional edge‑case checks (still within the same test method)

        // Null source should yield null
        assertNull(BigIntegerConversions.toInstant(null, mockConverter));

        // A source that is not a BigInteger should also yield null
        assertNull(BigIntegerConversions.toInstant("12345", mockConverter));
    }
}
