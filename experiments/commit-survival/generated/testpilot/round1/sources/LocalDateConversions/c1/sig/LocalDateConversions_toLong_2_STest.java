package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.LocalDate;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

public class LocalDateConversions_toLong_2_STest {

    @Test
    public void testToLong() {
        // Direct conversion from a LocalDate instance
        LocalDate date = LocalDate.of(2020, 1, 15);
        long expectedEpochDay = date.toEpochDay();

        long directResult = LocalDateConversions.toLong(date, null);
        assertEquals("Direct LocalDate conversion should return epoch day", expectedEpochDay, directResult);

        // Conversion from a String using a mocked Converter
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert("2020-01-15", LocalDate.class)).thenReturn(date);

        long stringResult = LocalDateConversions.toLong("2020-01-15", mockConverter);
        assertEquals("String conversion via Converter should return epoch day", expectedEpochDay, stringResult);
    }
}
