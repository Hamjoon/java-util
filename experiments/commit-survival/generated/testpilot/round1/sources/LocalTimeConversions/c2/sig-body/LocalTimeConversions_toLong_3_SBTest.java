package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalTime;
import org.mockito.Mockito;

public class LocalTimeConversions_toLong_3_SBTest {

    @Test
    public void testToLong() {
        // Arrange: create a LocalTime instance and a mock Converter (not used by the method)
        LocalTime time = LocalTime.of(13, 45, 30, 123_456_789); // 13:45:30.123456789
        Converter mockConverter = Mockito.mock(Converter.class);

        // Expected value: nanoseconds of day divided by 1_000_000 (to get milliseconds)
        long expectedMillis = time.toNanoOfDay() / 1_000_000L;

        // Act: invoke the static conversion method
        long actualMillis = LocalTimeConversions.toLong(time, mockConverter);

        // Assert: the conversion result matches the expected milliseconds
        assertEquals("LocalTime should be converted to the correct number of milliseconds",
                     expectedMillis, actualMillis);
    }
}
