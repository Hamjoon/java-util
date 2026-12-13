package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class DurationConversions_toAtomicLong_3_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        Duration duration = Duration.ofSeconds(5).plusMillis(250); // 5,250 ms

        // Act – valid conversion
        AtomicLong atomicLong = DurationConversions.toAtomicLong(duration, mockConverter);

        // Assert – correct value
        assertNotNull("Resulting AtomicLong should not be null", atomicLong);
        assertEquals("AtomicLong should contain the duration in milliseconds", 5250L, atomicLong.get());

        // Act & Assert – invalid type should throw ClassCastException
        try {
            DurationConversions.toAtomicLong("not a duration", mockConverter);
            fail("Expected ClassCastException when passing a non‑Duration object");
        } catch (ClassCastException expected) {
            // expected exception
        }

        // Act & Assert – null should throw NullPointerException
        try {
            DurationConversions.toAtomicLong(null, mockConverter);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
