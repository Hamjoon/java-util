package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.util.Date;
import java.math.BigInteger;
import org.mockito.Mockito;

/**
 * Tests for {@link DateConversions#toBigInteger(Object, Converter)}.
 */
public class DateConversions_toBigInteger_14_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange – a known instant and its equivalent java.util.Date
        Instant instant = Instant.parse("2023-03-15T12:34:56.123456789Z");
        Date date = Date.from(instant);

        // Expected BigInteger representation of the instant:
        // epoch seconds * 1_000_000_000 + nanos
        BigInteger expected = BigInteger.valueOf(instant.getEpochSecond())
                .multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(instant.getNano()));

        // A mock Converter – DateConversions does not need any behaviour from it for these inputs
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert both the Instant and the Date
        BigInteger fromInstant = DateConversions.toBigInteger(instant, mockConverter);
        BigInteger fromDate    = DateConversions.toBigInteger(date,    mockConverter);

        // Assert – both conversions must equal the expected value
        assertEquals("Conversion from Instant should match expected BigInteger", expected, fromInstant);
        assertEquals("Conversion from Date should match expected BigInteger", expected, fromDate);
    }
}
