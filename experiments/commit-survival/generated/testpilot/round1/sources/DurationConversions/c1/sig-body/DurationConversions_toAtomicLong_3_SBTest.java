package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicLong;
import org.mockito.Mockito;

public class DurationConversions_toAtomicLong_3_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange: a valid Duration and a mock Converter (not used by the method)
        Duration duration = Duration.ofSeconds(5); // 5,000 ms
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the Duration to AtomicLong
        AtomicLong atomicLong = DurationConversions.toAtomicLong(duration, mockConverter);

        // Assert: the result is not null and contains the correct millisecond value
        assertNotNull("Resulting AtomicLong should not be null", atomicLong);
        assertEquals("AtomicLong should contain the duration in milliseconds",
                duration.toMillis(), atomicLong.get());

        // Additional check: passing an incompatible type should throw ClassCastException
        try {
            DurationConversions.toAtomicLong("not a Duration", mockConverter);
            fail("Expected ClassCastException when converting a non‑Duration object");
        } catch (ClassCastException expected) {
            // Expected path – test passes
        }
    }
}
