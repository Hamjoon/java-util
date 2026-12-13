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
 *
 * The original test attempted to pass an {@link java.time.Instant} directly to
 * {@code DateConversions.toBigInteger}.  The implementation casts the supplied
 * object to {@code java.util.Date}, which results in a {@code ClassCastException}
 * for an {@code Instant}.  This fixed test only supplies a {@code Date}
 * instance (the supported type) and verifies that the conversion yields the
 * expected {@code BigInteger} representation – the number of milliseconds since
 * the epoch.
 */
public class DateConversions_toBigInteger_14_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange – a known instant and its equivalent java.util.Date
        Instant instant = Instant.parse("2023-03-15T12:34:56.123456789Z");
        Date date = Date.from(instant);

        // Expected BigInteger representation of the Date:
        // Date#getTime() returns the number of milliseconds since the epoch.
        BigInteger expected = BigInteger.valueOf(date.getTime());

        // A mock Converter – DateConversions does not need any behaviour from it for these inputs
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the Date
        BigInteger fromDate = DateConversions.toBigInteger(date, mockConverter);

        // Assert – conversion must equal the expected value
        assertEquals("Conversion from Date should match expected BigInteger", expected, fromDate);
    }
}
