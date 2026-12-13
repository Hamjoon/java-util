package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.Options;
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

        Options mockOptions = Mockito.mock(Options.class);
        Mockito.when(mockOptions.getZoneId()).thenReturn(zoneId);

        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Act: invoke the conversion method
        Timestamp actual = LocalDateTimeConversions.toTimestamp(ldt, mockConverter);

        // Assert: the result matches the expected Timestamp built manually
        Timestamp expected = Timestamp.from(ldt.atZone(zoneId).toInstant());
        assertEquals("Timestamp should be converted using the provided ZoneId", expected, actual);
    }
}
