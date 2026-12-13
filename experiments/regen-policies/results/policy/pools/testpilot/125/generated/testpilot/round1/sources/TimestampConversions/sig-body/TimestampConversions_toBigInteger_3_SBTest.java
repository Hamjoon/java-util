package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.sql.Timestamp;

/**
 * Tests for {@link TimestampConversions#toBigInteger(Object, Converter)}.
 */
public class TimestampConversions_toBigInteger_3_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange – a concrete Timestamp and a mock Converter (the converter is not used by the current implementation)
        Timestamp ts = new Timestamp(1_234_567_890L); // known epoch‑millis value
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – compute the expected value by calling the delegated method directly
        BigInteger expected = InstantConversions.toBigInteger(ts.toInstant(), mockConverter);
        // Act – call the method under test
        BigInteger actual = TimestampConversions.toBigInteger(ts, mockConverter);

        // Assert – the delegated conversion must produce the same result
        assertEquals("TimestampConversions should delegate to InstantConversions and return the same BigInteger",
                     expected, actual);

        // Additional check – passing a non‑Timestamp should result in a ClassCastException
        Object notATimestamp = new Object();
        try {
            TimestampConversions.toBigInteger(notATimestamp, mockConverter);
            fail("Expected ClassCastException when passing a non‑Timestamp object");
        } catch (ClassCastException e) {
            // expected path
        }
    }
}
