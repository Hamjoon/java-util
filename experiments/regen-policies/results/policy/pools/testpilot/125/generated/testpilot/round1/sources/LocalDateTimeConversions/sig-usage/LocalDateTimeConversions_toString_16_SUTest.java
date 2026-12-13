package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.LocalDateTime;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class LocalDateTimeConversions_toString_16_SUTest {

    @Test
    public void testToString() {
        // Arrange – a concrete LocalDateTime and a mocked Converter
        LocalDateTime ldt = LocalDateTime.of(2023, 1, 1, 12, 34, 56);
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(ldt, String.class))
               .thenReturn("2023-01-01T12:34:56");

        // Act – convert the LocalDateTime
        String result = LocalDateTimeConversions.toString(ldt, converter);

        // Assert – the string returned matches the stubbed value and the converter was used correctly
        assertEquals("2023-01-01T12:34:56", result);
        Mockito.verify(converter).convert(ldt, String.class);

        // Act – pass a null source value
        String nullResult = LocalDateTimeConversions.toString(null, converter);

        // Assert – null input yields null output and does not trigger another conversion call
        assertNull(nullResult);
        Mockito.verifyNoMoreInteractions(converter);
    }
}
