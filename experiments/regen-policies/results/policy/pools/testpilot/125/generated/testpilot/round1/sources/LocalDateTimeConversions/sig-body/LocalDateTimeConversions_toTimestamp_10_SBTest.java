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
        // Arrange – a known LocalDateTime and a mock Converter that supplies a known ZoneId
        LocalDateTime ldt = LocalDateTime.of(2023, 1, 2, 3, 4, 5);
        ZoneId zone = ZoneId.of("UTC");

        Converter converter = Mockito.mock(Converter.class);
        Options options = Mockito.mock(Options.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(zone);

        // Act – invoke the method under test
        Timestamp result = LocalDateTimeConversions.toTimestamp(ldt, converter);

        // Assert – the result must equal the Timestamp produced by the same conversion logic
        Timestamp expected = Timestamp.from(ldt.atZone(zone).toInstant());
        assertEquals("Timestamp conversion did not match expected value", expected, result);
    }
}
