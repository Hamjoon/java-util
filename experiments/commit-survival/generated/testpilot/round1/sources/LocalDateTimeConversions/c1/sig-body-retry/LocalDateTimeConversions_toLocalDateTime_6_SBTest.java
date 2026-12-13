package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link LocalDateTimeConversions#toLocalDateTime(Object, Converter)}.
 */
public class LocalDateTimeConversions_toLocalDateTime_6_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Arrange: a known ZonedDateTime and a mock Converter that returns the expected LocalDateTime
        ZonedDateTime expectedZdt = ZonedDateTime.of(
                2023, 5, 10, 15, 30, 45, 0, ZoneId.of("UTC"));
        LocalDateTime expectedLdt = expectedZdt.toLocalDateTime();

        Converter mockConverter = Mockito.mock(Converter.class);
        // The conversion method should be asked for a LocalDateTime, not a ZonedDateTime
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(LocalDateTime.class)))
               .thenReturn(expectedLdt);

        // Act: invoke the method under test with an arbitrary input (the mock will handle the conversion)
        LocalDateTime result = LocalDateTimeConversions.toLocalDateTime("any input", mockConverter);

        // Assert: the returned LocalDateTime matches the one derived from the ZonedDateTime
        assertEquals(expectedLdt, result);

        // Verify that the converter was called with the original argument and the correct target type
        Mockito.verify(mockConverter).convert("any input", LocalDateTime.class);
    }
}
