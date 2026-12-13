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
        // Arrange – a known LocalDateTime and a mock Converter that supplies a known ZoneId
        LocalDateTime ldt = LocalDateTime.of(2023, 1, 2, 3, 4, 5);
        ZoneId zone = ZoneId.of("UTC");

        // Use a deep‑stubbed mock so we can stub getOptions().getZoneId() without needing the Options class
        Converter converter = Mockito.mock(Converter.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(converter.getOptions().getZoneId()).thenReturn(zone);

        // Act – invoke the method under test
        Timestamp result = LocalDateTimeConversions.toTimestamp(ldt, converter);

        // Assert – the result must equal the Timestamp produced by the same conversion logic
        Timestamp expected = Timestamp.from(ldt.atZone(zone).toInstant());
        assertEquals("Timestamp conversion did not match expected value", expected, result);
    }
}
