package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalTime;
import org.mockito.Mockito;

public class LocalTimeConversions_toInteger_2_STest {

    @Test
    public void testToInteger() {
        // Arrange: a known LocalTime instance
        LocalTime time = LocalTime.of(13, 45, 30); // 13:45:30

        // Act: convert using the static method with a null converter
        int result = LocalTimeConversions.toInteger(time, null);

        // Assert: the integer should represent the number of **milliseconds** since midnight
        // (LocalTimeConversions.toInteger returns milliseconds, not seconds)
        int expected = (13 * 3600 + 45 * 60 + 30) * 1000;
        assertEquals(expected, result);

        // Act & Assert: the same conversion should succeed when a (unused) mock Converter is supplied
        Converter mockConverter = Mockito.mock(Converter.class);
        int resultWithMock = LocalTimeConversions.toInteger(time, mockConverter);
        assertEquals(expected, resultWithMock);
    }
}
