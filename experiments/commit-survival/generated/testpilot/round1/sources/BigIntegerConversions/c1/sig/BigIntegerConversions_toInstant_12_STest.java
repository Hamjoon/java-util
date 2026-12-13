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
        // Arrange – a BigInteger that represents epoch‑millis
        BigInteger epochMillis = BigInteger.valueOf(1_234_567_890L);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the BigInteger to an Instant
        Instant result = BigIntegerConversions.toInstant(epochMillis, mockConverter);

        // Assert – the conversion should treat the value as epoch‑millis
        assertEquals(Instant.ofEpochMilli(1_234_567_890L), result);

        // Additional edge‑case checks (still within the same test method)

        // Null source should yield null
        assertNull(BigIntegerConversions.toInstant(null, mockConverter));

        // A source that is not a BigInteger should also yield null
        assertNull(BigIntegerConversions.toInstant("12345", mockConverter));
    }
}
