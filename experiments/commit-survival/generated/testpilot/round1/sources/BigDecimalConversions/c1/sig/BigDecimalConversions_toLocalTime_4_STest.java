package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalTime;
import org.mockito.Mockito;

/**
 * Tests for {@link BigDecimalConversions#toLocalTime(Object, Converter)}.
 */
public class BigDecimalConversions_toLocalTime_4_STest {

    @Test
    public void testToLocalTime() {
        // Arrange – a mock Converter (the method under test does not use it for the cases we cover)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Null input should yield null
        assertNull("Null source must return null", BigDecimalConversions.toLocalTime(null, mockConverter));

        // 2. Passing a LocalTime should return the same instance (no conversion needed)
        LocalTime now = LocalTime.now().withNano(0); // strip nanos for deterministic equality
        assertSame("Passing a LocalTime should return the same instance",
                now, BigDecimalConversions.toLocalTime(now, mockConverter));

        // 3. A well‑formed time string should be parsed correctly
        String timeString = "12:34:56";
        LocalTime expected = LocalTime.of(12, 34, 56);
        LocalTime actual = BigDecimalConversions.toLocalTime(timeString, mockConverter);
        assertEquals("String '12:34:56' should be parsed to LocalTime.of(12,34,56)",
                expected, actual);
    }
}
