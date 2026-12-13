package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDateTime;

/**
 * Tests for {@link LocalDateTimeConversions#toLocalDateTime(Object, Converter)}.
 */
public class LocalDateTimeConversions_toLocalDateTime_6_SBTest {

    @Test
    public void testToLocalDateTime_WithLocalDateTime() {
        // Arrange – a LocalDateTime instance (the method should return it unchanged)
        LocalDateTime source = LocalDateTime.of(2023, 5, 10, 15, 30, 45);
        Converter converter = Mockito.mock(Converter.class);

        // Act – convert the LocalDateTime source
        LocalDateTime result = LocalDateTimeConversions.toLocalDateTime(source, converter);

        // Assert – the same instance (or equal value) is returned and the converter is never used
        assertEquals(source, result);
        Mockito.verifyNoInteractions(converter);
    }

    @Test
    public void testToLocalDateTime_NullSource() {
        // Arrange – a mock converter (should not be used)
        Converter converter = Mockito.mock(Converter.class);

        // Act & Assert – a null source yields null without invoking the converter
        assertNull(LocalDateTimeConversions.toLocalDateTime(null, converter));
        Mockito.verifyNoInteractions(converter);
    }
}
