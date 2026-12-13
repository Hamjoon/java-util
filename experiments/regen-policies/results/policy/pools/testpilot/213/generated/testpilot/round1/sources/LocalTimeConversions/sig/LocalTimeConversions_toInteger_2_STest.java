package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.LocalTime;

/**
 * Tests for {@link LocalTimeConversions#toInteger(Object, Converter)}.
 */
public class LocalTimeConversions_toInteger_2_STest {

    @Test
    public void testToInteger() {
        // Arrange: a mock Converter (not used by the method under test) and a known LocalTime.
        Converter converter = Mockito.mock(Converter.class);
        LocalTime time = LocalTime.of(1, 2, 3); // 01:02:03 -> 1*3600 + 2*60 + 3 = 3723 seconds

        // Act: invoke the conversion.
        int result = LocalTimeConversions.toInteger(time, converter);

        // Assert: the integer representation should be the number of seconds since midnight.
        assertEquals("LocalTime should be converted to seconds of day", 3723, result);
    }
}
