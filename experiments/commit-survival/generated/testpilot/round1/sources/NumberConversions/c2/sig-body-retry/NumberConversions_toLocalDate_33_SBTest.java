package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.assertEquals;

public class NumberConversions_toLocalDate_33_SBTest {

    @Test
    public void testToLocalDate() {
        // Arrange – use a Number (Long) because NumberConversions expects a numeric value
        Long input = 123L;
        ZonedDateTime expectedZdt = ZonedDateTime.of(
                2023, 5, 15,
                10, 20, 30, 0,
                ZoneId.of("Europe/Paris")
        );
        LocalDate expectedDate = expectedZdt.toLocalDate();

        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(input, ZonedDateTime.class))
               .thenReturn(expectedZdt);

        // Act
        LocalDate actualDate = NumberConversions.toLocalDate(input, mockConverter);

        // Assert
        assertEquals("The LocalDate extracted from the mocked ZonedDateTime should match",
                     expectedDate, actualDate);
        Mockito.verify(mockConverter).convert(input, ZonedDateTime.class);
    }
}
