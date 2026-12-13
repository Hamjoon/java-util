package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.mockito.Mockito;

public class LocalDateTimeConversions_toLocalDate_7_STest {

    @Test
    public void testToLocalDate() {
        // 1. Direct conversion from LocalDateTime to LocalDate (no converter needed)
        LocalDateTime ldt = LocalDateTime.of(2021, 5, 15, 10, 30, 45);
        LocalDate resultFromLdt = LocalDateTimeConversions.toLocalDate(ldt, null);
        assertEquals(LocalDate.of(2021, 5, 15), resultFromLdt);

        // 2. Conversion of an unknown type should be delegated to the provided Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        Object unknown = new Object();
        LocalDate expected = LocalDate.of(1999, 12, 31);
        Mockito.when(mockConverter.convert(unknown, LocalDate.class)).thenReturn(expected);

        LocalDate resultFromUnknown = LocalDateTimeConversions.toLocalDate(unknown, mockConverter);
        assertEquals(expected, resultFromUnknown);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(unknown, LocalDate.class);
    }
}
