package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Tests for {@link LocalDateTimeConversions#toTimestamp(Object, Converter)}.
 */
public class LocalDateTimeConversions_toTimestamp_10_SBTest {

    @Test
    public void testToTimestamp() {
        // Arrange: a known LocalDateTime and a mock Converter that supplies a known ZoneId
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 15, 12, 30, 45, 123_456_789);
        ZoneId zoneId = ZoneId.of("UTC");

        // Simple Options implementation that just returns the supplied ZoneId
        Options options = new Options(zoneId);

        // Mock the Converter to return our Options instance
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(options);

        // Act: invoke the conversion method
        Timestamp actual = LocalDateTimeConversions.toTimestamp(ldt, mockConverter);

        // Assert: the result matches the expected Timestamp built manually
        Timestamp expected = Timestamp.from(ldt.atZone(zoneId).toInstant());
        assertEquals("Timestamp should be converted using the provided ZoneId", expected, actual);
    }
}

/**
 * Minimal stub of the {@code Options} class required for the test.
 * It provides only the {@code getZoneId()} method used by the conversion logic.
 */
class Options {
    private final ZoneId zoneId;

    Options(ZoneId zoneId) {
        this.zoneId = zoneId;
    }

    public ZoneId getZoneId() {
        return zoneId;
    }
}
