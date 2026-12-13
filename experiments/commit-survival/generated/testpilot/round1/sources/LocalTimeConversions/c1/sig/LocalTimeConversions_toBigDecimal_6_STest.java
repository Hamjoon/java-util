package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.math.BigDecimal;
import java.time.LocalTime;
import static org.junit.Assert.*;

public class LocalTimeConversions_toBigDecimal_6_STest {

    @Test
    public void testToBigDecimal() {
        // --- Positive case: LocalTime should be converted to a BigDecimal representing seconds since midnight ---
        LocalTime time = LocalTime.of(12, 34, 56, 789_000_000); // 12:34:56.789
        // Expected seconds: 12*3600 + 34*60 + 56 = 45296, plus 0.789 seconds from nanoseconds
        BigDecimal expected = new BigDecimal("45296.789");
        BigDecimal actual = LocalTimeConversions.toBigDecimal(time, (Converter) null);
        // Use compareTo to avoid scale differences
        assertEquals("BigDecimal conversion from LocalTime is incorrect", 0, expected.compareTo(actual));

        // --- Negative case: non‑LocalTime input should result in null (no conversion possible) ---
        Object notATime = "2021-01-01T00:00:00";
        assertNull("Conversion of unsupported type should return null", LocalTimeConversions.toBigDecimal(notATime, (Converter) null));
    }
}
