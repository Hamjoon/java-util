package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.*;

public class LocalDateTimeConversions_toOffsetDateTime_2_STest {

    @Test
    public void testToOffsetDateTime() {
        // 1. null input should return null (converter is irrelevant)
        assertNull(LocalDateTimeConversions.toOffsetDateTime(null, null));

        // 2. Passing an OffsetDateTime should return the same instance
        OffsetDateTime offsetNow = OffsetDateTime.now();
        assertSame(offsetNow, LocalDateTimeConversions.toOffsetDateTime(offsetNow, null));

        // 3. Passing a ZonedDateTime should be converted to OffsetDateTime without using the Converter
        ZonedDateTime zoned = ZonedDateTime.of(2023, 5, 10, 12, 30, 0, 0, ZoneId.of("Europe/Paris"));
        OffsetDateTime expectedFromZoned = zoned.toOffsetDateTime();
        assertEquals(expectedFromZoned, LocalDateTimeConversions.toOffsetDateTime(zoned, null));

        // 4. Passing a LocalDateTime should delegate to the provided Converter
        LocalDateTime local = LocalDateTime.of(2023, 5, 10, 12, 30);
        @SuppressWarnings("unchecked")
        Converter<OffsetDateTime> mockConverter = Mockito.mock(Converter.class);
        OffsetDateTime mockedResult = OffsetDateTime.of(2023, 5, 10, 12, 30, 0, 0, ZoneOffset.UTC);

        // The Converter API is convert(Object source, Class<T> targetClass)
        Mockito.when(mockConverter.convert(local, OffsetDateTime.class)).thenReturn(mockedResult);

        OffsetDateTime actual = LocalDateTimeConversions.toOffsetDateTime(local, mockConverter);
        assertSame(mockedResult, actual);
        Mockito.verify(mockConverter).convert(local, OffsetDateTime.class);
    }
}
