package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

import static org.junit.Assert.*;

public class DateConversions_toLocalDateTime_11_STest {

    @Test
    public void testToLocalDateTime() {
        // Arrange – a mock Converter that will be used for types that DateConversions does not handle directly
        Converter converter = Mockito.mock(Converter.class);
        LocalDateTime stubResult = LocalDateTime.of(1999, 12, 31, 23, 59);
        // Any call to convert(.., LocalDateTime.class) should return the stubResult
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(LocalDateTime.class)))
               .thenReturn(stubResult);

        // 1. When the source is a java.util.Date it should be converted to a LocalDateTime
        Date nowDate = new Date(); // current instant
        LocalDateTime expectedFromDate = LocalDateTime.ofInstant(nowDate.toInstant(), ZoneId.systemDefault());
        assertEquals("java.util.Date should be converted to the corresponding LocalDateTime",
                expectedFromDate,
                DateConversions.toLocalDateTime(nowDate, converter));

        // 2. When the source is a LocalDate it should become a LocalDateTime at start of day
        LocalDate date = LocalDate.of(2022, 5, 10);
        LocalDateTime expectedFromLocalDate = LocalDateTime.of(2022, 5, 10, 0, 0);
        assertEquals("LocalDate should be converted to start‑of‑day LocalDateTime",
                expectedFromLocalDate,
                DateConversions.toLocalDateTime(date, converter));

        // 3. For an unknown type the method should delegate to the supplied Converter
        Object unknown = new Object();
        LocalDateTime fromUnknown = DateConversions.toLocalDateTime(unknown, converter);
        assertEquals("Result should be whatever the mock Converter returns", stubResult, fromUnknown);
        // Verify that the mock Converter was indeed invoked with the correct arguments
        Mockito.verify(converter).convert(unknown, LocalDateTime.class);
    }
}
