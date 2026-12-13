package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;
import java.time.Year;
import org.mockito.Mockito;

public class LocalDateConversions_toYear_14_SBTest {

    @Test
    public void testToYear() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        LocalDate date = LocalDate.of(2023, 5, 17);
        Year expectedYear = Year.of(2023);

        // Act
        Year result = LocalDateConversions.toYear(date, mockConverter);

        // Assert normal conversion
        assertEquals("Year should be extracted from LocalDate", expectedYear, result);

        // Assert that a null argument results in NPE (Year.from throws NPE)
        try {
            LocalDateConversions.toYear(null, mockConverter);
            fail("Expected NullPointerException when passing null as the source object");
        } catch (NullPointerException e) {
            // expected
        }

        // Assert that a non‑LocalDate argument results in ClassCastException
        try {
            LocalDateConversions.toYear("2023-01-01", mockConverter);
            fail("Expected ClassCastException when passing a non‑LocalDate object");
        } catch (ClassCastException e) {
            // expected
        }
    }
}
