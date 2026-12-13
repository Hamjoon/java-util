package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.LocalTime;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class LocalTimeConversions_toLong_3_SBTest {

    @Test
    public void testToLong() {
        // Arrange – a known LocalTime value
        LocalTime lt = LocalTime.of(13, 45, 30, 123_456_789); // 13:45:30.123456789
        long expectedMillis = lt.toNanoOfDay() / 1_000_000L;

        // A dummy Converter – the method does not use it, but the signature requires it
        Converter dummyConverter = Mockito.mock(Converter.class);

        // Act – correct conversion
        long actualMillis = LocalTimeConversions.toLong(lt, dummyConverter);

        // Assert – the conversion matches the expected milliseconds
        assertEquals("Conversion from LocalTime to milliseconds is incorrect", expectedMillis, actualMillis);

        // Act & Assert – passing an incompatible type should result in a ClassCastException
        try {
            LocalTimeConversions.toLong("not a LocalTime", dummyConverter);
            fail("Expected ClassCastException when passing a non‑LocalTime object");
        } catch (ClassCastException ignored) {
            // Expected path
        }
    }
}
