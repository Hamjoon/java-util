package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;

import static org.junit.Assert.*;

public class LocalDateTimeConversions_toYearMonth_17_SBTest {

    @Test
    public void testToYearMonth() {
        // Arrange: a known LocalDateTime and a mocked Converter that returns a known ZoneId
        LocalDateTime ldt = LocalDateTime.of(2022, 12, 31, 23, 45, 0);

        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));

        // Act: invoke the static conversion method
        YearMonth result = LocalDateTimeConversions.toYearMonth(ldt, converter);

        // Assert: the YearMonth should correspond to the year and month of the supplied LocalDateTime
        assertEquals(YearMonth.of(2022, 12), result);
    }
}
