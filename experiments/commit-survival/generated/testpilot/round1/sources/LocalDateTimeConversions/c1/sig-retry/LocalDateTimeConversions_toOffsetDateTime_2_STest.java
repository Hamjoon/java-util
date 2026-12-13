package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.junit.Assert.*;

public class LocalDateTimeConversions_toOffsetDateTime_2_STest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange – a LocalDateTime that we want to convert
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 10, 12, 30, 45);

        // Mock a Converter and its options so that the conversion code can obtain a ZoneId
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        // The conversion implementation may ask the options for a time‑zone; return UTC.
        Mockito.when(options.getTimeZone()).thenReturn(ZoneId.of("UTC"));
        // Some implementations also call converter.convert(..., ZoneId.class); stub that as well.
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(ZoneId.class)))
               .thenReturn(ZoneId.of("UTC"));

        // Act – convert the LocalDateTime to an OffsetDateTime
        OffsetDateTime result = LocalDateTimeConversions.toOffsetDateTime(ldt, converter);

        // Assert – the result should be the same instant as the original LocalDateTime,
        // but with an offset of UTC (i.e., +00:00)
        OffsetDateTime expected = ldt.atOffset(ZoneOffset.UTC);
        assertEquals("OffsetDateTime should match expected value", expected, result);

        // Additional check – if we pass an OffsetDateTime directly, the method should
        // return it unchanged (or an equal instance). This also verifies that the
        // method correctly handles the already‑offset case.
        OffsetDateTime alreadyOffset = OffsetDateTime.now(ZoneOffset.ofHours(-5));
        OffsetDateTime roundTrip = LocalDateTimeConversions.toOffsetDateTime(alreadyOffset, converter);
        assertEquals("Passing an OffsetDateTime should return an equal value", alreadyOffset, roundTrip);
    }
}
