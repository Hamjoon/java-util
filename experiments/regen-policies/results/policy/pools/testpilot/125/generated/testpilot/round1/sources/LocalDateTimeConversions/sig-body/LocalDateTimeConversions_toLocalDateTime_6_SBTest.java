package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link LocalDateTimeConversions#toLocalDateTime(Object, Converter)}.
 */
public class LocalDateTimeConversions_toLocalDateTime_6_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Arrange – a known ZonedDateTime that the mock Converter will return
        ZonedDateTime zonedDateTime = ZonedDateTime.of(
                2023, 5, 10, 15, 30, 45, 0, ZoneId.of("UTC"));
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(ZonedDateTime.class)))
               .thenReturn(zonedDateTime);

        // Act – convert a non‑null source object
        LocalDateTime result = LocalDateTimeConversions.toLocalDateTime("any source", converter);

        // Assert – the LocalDateTime part of the ZonedDateTime is returned
        assertEquals(zonedDateTime.toLocalDateTime(), result);
        // Verify that the converter was invoked with the original argument and the target type
        Mockito.verify(converter).convert("any source", ZonedDateTime.class);

        // Act & Assert – a null source should yield null without invoking the converter
        assertNull(LocalDateTimeConversions.toLocalDateTime(null, converter));
        Mockito.verifyNoMoreInteractions(converter);
    }
}
