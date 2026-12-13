package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Date;

import static org.junit.Assert.*;

public class OffsetDateTimeConversions_toDate_14_SBTest {

    @Test
    public void testToDate() {
        // Arrange – an OffsetDateTime instance and a mock Converter that returns its epoch‑millis
        OffsetDateTime odt = OffsetDateTime.of(2023, 5, 10, 12, 34, 56, 0, ZoneOffset.UTC);
        long expectedMillis = odt.toInstant().toEpochMilli();

        @SuppressWarnings("unchecked")
        Converter converter = Mockito.mock(Converter.class);
        // The internal toLong method ultimately asks the Converter to produce a Long.
        Mockito.when(converter.convert(Mockito.eq(odt), Mockito.eq(Long.class)))
               .thenReturn(expectedMillis);

        // Act – invoke the method under test
        Date result = OffsetDateTimeConversions.toDate(odt, converter);

        // Assert – the Date should represent the same instant as the original OffsetDateTime
        assertEquals(new Date(expectedMillis), result);
    }
}
