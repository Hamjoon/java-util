package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import java.math.BigInteger;
import java.time.LocalTime;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class LocalTimeConversions_toBigInteger_5_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange: a specific LocalTime instance
        LocalTime lt = LocalTime.of(12, 34, 56, 789_123_456);
        BigInteger expected = BigInteger.valueOf(lt.toNanoOfDay());

        // Act & Assert: with a mocked Converter (not used by the method)
        Converter mockConverter = Mockito.mock(Converter.class);
        BigInteger resultWithMock = LocalTimeConversions.toBigInteger(lt, mockConverter);
        assertEquals("BigInteger conversion should match nanoseconds of day (mock)", expected, resultWithMock);

        // Act & Assert: with a null Converter (also not used)
        BigInteger resultWithNull = LocalTimeConversions.toBigInteger(lt, null);
        assertEquals("BigInteger conversion should match nanoseconds of day (null)", expected, resultWithNull);

        // Verify that passing a non‑LocalTime object results in a ClassCastException
        try {
            LocalTimeConversions.toBigInteger("not a LocalTime", null);
            fail("Expected ClassCastException when input is not a LocalTime");
        } catch (ClassCastException e) {
            // Expected exception – test passes
        }
    }
}
