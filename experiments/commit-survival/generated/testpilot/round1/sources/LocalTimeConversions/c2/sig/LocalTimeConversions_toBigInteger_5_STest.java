package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import java.math.BigInteger;
import java.time.LocalTime;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class LocalTimeConversions_toBigInteger_5_STest {

    @Test
    public void testToBigInteger() {
        // Arrange – a LocalTime instance and a mock Converter (not used by the method)
        LocalTime time = LocalTime.of(12, 34, 56, 123_456_789);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the LocalTime to a BigInteger
        BigInteger result = LocalTimeConversions.toBigInteger(time, mockConverter);

        // Assert – the result should be the nanoseconds‑of‑day expressed as a BigInteger
        BigInteger expected = BigInteger.valueOf(time.toNanoOfDay());
        assertEquals("BigInteger conversion of LocalTime is incorrect", expected, result);

        // Additional check – passing an unsupported type should yield null
        Object unsupported = "not a LocalTime";
        assertNull("Conversion of unsupported type should return null",
                LocalTimeConversions.toBigInteger(unsupported, mockConverter));
    }
}
