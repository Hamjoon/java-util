package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.LocalTime;
import static org.junit.Assert.*;

public class LocalTimeConversions_toDouble_4_STest {

    @Test
    public void testToDouble() {
        // Arrange: a known LocalTime (01:02:03.400)
        LocalTime time = LocalTime.of(1, 2, 3, 400_000_000); // 400 ms = 0.4 seconds
        // Expected double: total seconds since midnight (including fractional part)
        double expected = 1 * 3600 + 2 * 60 + 3 + 0.4; // 3723.4

        // Act: invoke the conversion (converter is not used for LocalTime → double)
        double result = LocalTimeConversions.toDouble(time, null);

        // Assert: the result matches the expected value within a tiny tolerance
        assertEquals("LocalTime should be converted to total seconds as double", expected, result, 1e-9);
    }
}
