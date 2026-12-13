package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.LocalDateConversions;
import org.junit.Test;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

public class LocalDateConversions_toLong_2_STest {

    @Test
    public void testToLong() {
        // Arrange – a known LocalDate and its epoch‑day value
        LocalDate date = LocalDate.of(2020, 1, 15);
        long expectedEpochDay = date.toEpochDay();

        // Mock a Converter that safely returns an empty options map
        // (LocalDateConversions calls converter.getOptions() even for direct LocalDate values)
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.getOptions()).thenReturn(Collections.emptyMap());

        // Direct conversion from a LocalDate instance
        long directResult = LocalDateConversions.toLong(date, mockConverter);
        assertEquals("Direct LocalDate conversion should return epoch day",
                expectedEpochDay, directResult);

        // Stub the conversion of a String to a LocalDate
        when(mockConverter.convert("2020-01-15", LocalDate.class)).thenReturn(date);

        // Conversion from a String using the mocked Converter
        long stringResult = LocalDateConversions.toLong("2020-01-15", mockConverter);
        assertEquals("String conversion via Converter should return epoch day",
                expectedEpochDay, stringResult);
    }
}
