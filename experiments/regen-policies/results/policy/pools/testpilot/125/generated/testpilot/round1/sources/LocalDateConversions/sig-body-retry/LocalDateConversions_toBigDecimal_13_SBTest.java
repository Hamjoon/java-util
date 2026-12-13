package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

public class LocalDateConversions_toBigDecimal_13_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange – a deterministic Instant that the mock Converter will always return
        Instant fixedInstant = Instant.ofEpochSecond(12_345L, 678_900_000L);
        Converter mockConverter = mock(Converter.class);
        ConverterOptions mockOptions = mock(ConverterOptions.class);

        // The conversion code uses converter.getOptions().getZoneId()
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));

        // The LocalDateConversions.toInstant implementation eventually calls
        // converter.convert(..., Instant.class). Stub that call.
        when(mockConverter.convert(any(), eq(Instant.class))).thenReturn(fixedInstant);

        // Any LocalDate value – it is irrelevant because the mock ignores the input
        LocalDate anyDate = LocalDate.of(2020, 1, 1);

        // Act – invoke the method under test
        BigDecimal actual = LocalDateConversions.toBigDecimal(anyDate, mockConverter);

        // Expected – use the same InstantConversions logic that LocalDateConversions delegates to
        BigDecimal expected = InstantConversions.toBigDecimal(fixedInstant, mockConverter);

        // Assert – the result must be exactly what InstantConversions produces
        assertEquals(expected, actual);

        // Verify that the converter was asked to produce an Instant from the supplied value
        verify(mockConverter, times(1)).convert(eq(anyDate), eq(Instant.class));
    }
}
