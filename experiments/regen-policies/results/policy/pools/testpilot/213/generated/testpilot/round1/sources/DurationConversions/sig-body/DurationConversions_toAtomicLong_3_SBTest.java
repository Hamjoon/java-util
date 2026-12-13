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
        // Arrange
        Converter converter = Mockito.mock(Converter.class);
        Duration duration = Duration.ofSeconds(2).plusMillis(500); // 2500 ms

        // Act
        AtomicLong result = DurationConversions.toAtomicLong(duration, converter);

        // Assert – correct conversion
        assertEquals(2500L, result.get());

        // Assert – passing a non‑Duration should throw ClassCastException
        try {
            DurationConversions.toAtomicLong("not a duration", converter);
            fail("Expected ClassCastException when converting a non‑Duration object");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
