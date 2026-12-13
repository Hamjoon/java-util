package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.LocalTime;
import static org.junit.Assert.*;

public class LocalTimeConversions_toInteger_2_STest {

    @Test
    public void testToInteger() {
        // Arrange: a known LocalTime instance
        LocalTime time = LocalTime.of(12, 34, 56); // 12:34:56
        // Expected integer representation: seconds since midnight
        int expected = 12 * 3600 + 34 * 60 + 56; // 45296

        // Act: invoke the conversion (converter argument is not used for LocalTime → int)
        int result = LocalTimeConversions.toInteger(time, null);

        // Assert: the result matches the expected number of seconds
        assertEquals("LocalTime should be converted to seconds since midnight", expected, result);
    }
}
