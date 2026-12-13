package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.LocalTime;

/**
 * Tests for {@link LocalTimeConversions#toString(Object, Converter)}.
 */
public class LocalTimeConversions_toString_9_SBUTest {

    @Test
    public void testToString() {
        // Arrange – a mock Converter (the method does not use it, but the signature requires it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – full‑precision LocalTime
        LocalTime timeWithNanos = LocalTime.of(13, 45, 30, 123_456_789);
        String resultWithNanos = LocalTimeConversions.toString(timeWithNanos, mockConverter);
        assertEquals("13:45:30.123456789", resultWithNanos);

        // Act & Assert – LocalTime without seconds or nanos
        // LocalTimeConversions.toString formats missing seconds as ":00"
        LocalTime timeWithoutSeconds = LocalTime.of(9, 5);
        String resultWithoutSeconds = LocalTimeConversions.toString(timeWithoutSeconds, mockConverter);
        assertEquals("09:05:00", resultWithoutSeconds);

        // Act & Assert – passing an incompatible type should throw ClassCastException
        try {
            LocalTimeConversions.toString("not a LocalTime", mockConverter);
            fail("Expected ClassCastException when passing a non‑LocalTime object");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
