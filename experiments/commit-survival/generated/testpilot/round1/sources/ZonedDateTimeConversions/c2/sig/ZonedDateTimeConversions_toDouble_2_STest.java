package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import static org.mockito.Mockito.*;

public class ZonedDateTimeConversions_toDouble_2_STest {

    @Test
    public void testToDouble() {
        // Arrange – a mock Converter (the implementation does not use it)
        Converter mockConverter = mock(Converter.class);

        // 1) Epoch start – should be 0.0
        ZonedDateTime epochStart = ZonedDateTime.ofInstant(Instant.ofEpochSecond(0, 0), ZoneOffset.UTC);
        double resultStart = ZonedDateTimeConversions.toDouble(epochStart, mockConverter);
        assertEquals("Epoch start should convert to 0.0", 0.0, resultStart, 0.0);

        // 2) A whole‑second value – 12345 seconds after epoch
        ZonedDateTime wholeSeconds = ZonedDateTime.ofInstant(Instant.ofEpochSecond(12_345, 0), ZoneOffset.UTC);
        double resultWhole = ZonedDateTimeConversions.toDouble(wholeSeconds, mockConverter);
        assertEquals("Whole‑second value should convert to its epoch seconds", 12_345.0, resultWhole, 0.0);

        // 3) A value with nanosecond fraction – 1.75 seconds after epoch
        ZonedDateTime withNanos = ZonedDateTime.ofInstant(Instant.ofEpochSecond(1, 750_000_000), ZoneOffset.UTC);
        double resultNanos = ZonedDateTimeConversions.toDouble(withNanos, mockConverter);
        assertEquals("Value with nanoseconds should be represented as fractional seconds",
                     1.75, resultNanos, 1e-12);
    }
}
