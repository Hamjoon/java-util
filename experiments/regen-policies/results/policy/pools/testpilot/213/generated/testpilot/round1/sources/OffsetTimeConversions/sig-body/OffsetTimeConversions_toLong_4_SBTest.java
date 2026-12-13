package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.time.LocalDate;

/**
 * Tests for {@link OffsetTimeConversions#toLong(Object, Converter)}.
 */
public class OffsetTimeConversions_toLong_4_SBTest {

    @Test
    public void testToLong() {
        // Arrange: create an OffsetTime with a non‑UTC offset
        OffsetTime offsetTime = OffsetTime.of(12, 34, 56, 789_000_000, ZoneOffset.ofHours(2));

        // The Converter argument is not used by the method, but we must supply one.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        long actual = OffsetTimeConversions.toLong(offsetTime, mockConverter);

        // Assert: the result must equal the epoch‑millis computed by the JDK logic
        long expected = offsetTime.atDate(LocalDate.of(1970, 1, 1))
                                 .toInstant()
                                 .toEpochMilli();

        assertEquals("Epoch milliseconds should match the JDK calculation", expected, actual);
    }
}
