package com.cedarsoftware.util.convert;

import org.junit.Test;

import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class AtomicLongConversions_toLocalTime_2_STest {

    @Test
    public void testToLocalTime() {
        // Arrange: an AtomicLong whose value represents seconds-of‑day.
        // For this test we use 3661 seconds which corresponds to 01:01:01.
        AtomicLong source = new AtomicLong(3661L);
        LocalTime expected = LocalTime.ofSecondOfDay(3661L);

        // Act: invoke the conversion method.
        LocalTime result = AtomicLongConversions.toLocalTime(source, null);

        // Assert: the result should match the expected LocalTime.
        assertEquals("AtomicLong should be converted to LocalTime based on seconds‑of‑day",
                     expected, result);
    }
}
