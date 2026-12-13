package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.Duration;

public class DurationConversions_toLong_2_SBTest {

    @Test
    public void testToLong() {
        // Normal conversion: Duration -> milliseconds
        Duration duration = Duration.ofSeconds(5).plusMillis(123); // 5,123 ms
        long expected = duration.toMillis();
        long actual = DurationConversions.toLong(duration, Mockito.mock(Converter.class));
        assertEquals("Duration should be converted to its millisecond value", expected, actual);

        // Null input should result in NullPointerException (cast on null)
        try {
            DurationConversions.toLong(null, Mockito.mock(Converter.class));
            fail("Expected NullPointerException when converting null");
        } catch (NullPointerException ignored) {
            // expected
        }

        // Non‑Duration input should result in ClassCastException
        try {
            DurationConversions.toLong("not a duration", Mockito.mock(Converter.class));
            fail("Expected ClassCastException when converting a non‑Duration object");
        } catch (ClassCastException ignored) {
            // expected
        }
    }
}
