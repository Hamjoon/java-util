package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Tests for {@code LocalDateTimeConversions#toLong(Object, Converter)}.
 */
public class LocalDateTimeConversions_toLong_4_STest {

    @Test
    public void testToLong() {
        // Arrange – a known LocalDateTime and a Converter that forces UTC
        LocalDateTime ldt = LocalDateTime.of(2021, 1, 1, 0, 0, 0, 0);
        Converter utcConverter = new Converter() {
            @Override
            @SuppressWarnings("unchecked")
            public <T> T convert(Object from, Class<T> to) {
                if (to == ZoneId.class) {
                    return (T) ZoneId.of("UTC");
                }
                return null;
            }
        };

        // Act – convert the LocalDateTime to a long (epoch milliseconds)
        long actual = LocalDateTimeConversions.toLong(ldt, utcConverter);

        // Assert – the result must match the epoch‑millis calculated with UTC
        long expected = ldt.atZone(ZoneId.of("UTC")).toInstant().toEpochMilli();
        assertEquals(expected, actual);
    }
}
