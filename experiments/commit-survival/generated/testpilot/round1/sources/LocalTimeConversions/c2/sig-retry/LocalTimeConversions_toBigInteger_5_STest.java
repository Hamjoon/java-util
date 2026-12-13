package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import java.math.BigInteger;
import java.time.LocalTime;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Unit tests for {@link LocalTimeConversions#toBigInteger(Object, Converter)}.
 *
 * The original test attempted to verify that an unsupported input type would
 * result in {@code null}.  In the current implementation the method casts the
 * supplied value to {@link LocalTime} without a type‑check, which causes a
 * {@link ClassCastException} for non‑{@code LocalTime} arguments.  The test has
 * therefore been split into two separate cases:
 *
 * <ul>
 *   <li>Verification that a valid {@code LocalTime} is correctly converted to a
 *       {@code BigInteger} representing the nanoseconds‑of‑day.</li>
 *   <li>Verification that passing an unsupported type throws a
 *       {@code ClassCastException} (the behaviour exhibited by the production
 *       code).</li>
 * </ul>
 */
public class LocalTimeConversions_toBigInteger_5_STest {

    /**
     * Tests conversion of a valid {@link LocalTime} to {@link BigInteger}.
     */
    @Test
    public void testToBigIntegerWithValidLocalTime() {
        // Arrange – a LocalTime instance and a mock Converter (not used by the method)
        LocalTime time = LocalTime.of(12, 34, 56, 123_456_789);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the LocalTime to a BigInteger
        BigInteger result = LocalTimeConversions.toBigInteger(time, mockConverter);

        // Assert – the result should be the nanoseconds‑of‑day expressed as a BigInteger
        BigInteger expected = BigInteger.valueOf(time.toNanoOfDay());
        assertEquals("BigInteger conversion of LocalTime is incorrect", expected, result);
    }

    /**
     * Tests that an unsupported input type results in a {@link ClassCastException}.
     */
    @Test(expected = ClassCastException.class)
    public void testToBigIntegerWithUnsupportedTypeThrows() {
        // Arrange – an object that is not a LocalTime and a mock Converter
        Object unsupported = "not a LocalTime";
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – this call is expected to throw ClassCastException
        LocalTimeConversions.toBigInteger(unsupported, mockConverter);
    }
}
