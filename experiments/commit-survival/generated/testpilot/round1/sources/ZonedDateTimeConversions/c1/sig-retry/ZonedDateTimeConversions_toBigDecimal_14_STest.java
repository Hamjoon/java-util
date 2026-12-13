package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.*;

public class ZonedDateTimeConversions_toBigDecimal_14_STest {

    @Test
    public void testToBigDecimal() {
        // Arrange – a mock Converter (the implementation does not use it for ZonedDateTime)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – null input should yield null output
        assertNull(ZonedDateTimeConversions.toBigDecimal(null, mockConverter));

        // Arrange – a known ZonedDateTime instance (UTC to avoid offset complications)
        ZonedDateTime zdt = ZonedDateTime.of(2020, 5, 4, 12, 30, 15, 0, ZoneId.of("UTC"));

        // Stub the mock so that when the conversion logic asks the converter to convert
        // the supplied object to ZonedDateTime it returns the original instance.
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(ZonedDateTime.class)))
               .thenReturn(zdt);

        // Expected BigDecimal is the epoch‑millisecond representation of the ZonedDateTime
        BigDecimal expected = new BigDecimal(zdt.toInstant().toEpochMilli());

        // Act – perform the conversion
        BigDecimal actual = ZonedDateTimeConversions.toBigDecimal(zdt, mockConverter);

        // Assert – the conversion result matches the expected epoch‑millisecond value
        assertEquals(expected, actual);
    }
}
