package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.math.BigInteger;
import org.mockito.Mockito;

/**
 * Tests the {@code OffsetDateTimeConversions.toBigInteger(Object, Converter)} method.
 */
public class OffsetDateTimeConversions_toBigInteger_12_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange: a known instant and a mock Converter that returns an OffsetDateTime
        Instant instant = Instant.parse("2023-01-02T03:04:05.123456789Z");
        OffsetDateTime offsetDateTime = OffsetDateTime.ofInstant(instant, ZoneOffset.UTC);

        Converter mockConverter = Mockito.mock(Converter.class);
        // The OffsetDateTimeConversions implementation calls converter.convert(..., OffsetDateTime.class)
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(OffsetDateTime.class)))
               .thenReturn(offsetDateTime);

        // Act: invoke the method under test
        Object dummyInput = new Object(); // the actual value is irrelevant – the mock supplies the OffsetDateTime
        BigInteger actual = OffsetDateTimeConversions.toBigInteger(dummyInput, mockConverter);

        // Assert: the result should be the epoch‑seconds‑times‑1_000_000_000 plus nanos, as a BigInteger
        BigInteger expected = BigInteger.valueOf(instant.getEpochSecond())
                .multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(instant.getNano()));
        assertEquals("The converted BigInteger does not match the expected value.", expected, actual);
    }
}
