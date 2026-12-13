package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import org.junit.Test;
import java.time.LocalTime;
import static org.junit.Assert.*;

public class LocalTimeConversions_toInteger_2_STest {

    @Test
    public void testToInteger() {
        // Arrange: a known LocalTime instance
        LocalTime time = LocalTime.of(12, 34, 56); // 12:34:56

        // Expected integer representation: **milliseconds** since midnight
        // LocalTimeConversions.toInteger returns milliseconds, not seconds.
        int expected = (12 * 3600 + 34 * 60 + 56) * 1000; // 45296 seconds → 45296000 ms

        // Act: invoke the conversion (converter argument is not used for LocalTime → int)
        int result = LocalTimeConversions.toInteger(time, null);

        // Assert: the result matches the expected number of milliseconds
        assertEquals("LocalTime should be converted to milliseconds since midnight", expected, result);
    }
}
