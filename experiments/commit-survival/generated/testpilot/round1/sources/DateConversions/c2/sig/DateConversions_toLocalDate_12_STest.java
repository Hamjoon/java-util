package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;
import java.time.Instant;
import java.util.Date;
import org.mockito.Mockito;

public class DateConversions_toLocalDate_12_STest {

    @Test
    public void testToLocalDate() {
        // Arrange
        // Create a known instant representing 2023‑01‑15 UTC
        Instant instant = Instant.parse("2023-01-15T00:00:00Z");
        Date utilDate = Date.from(instant);
        LocalDate expected = LocalDate.of(2023, 1, 15);

        // A mock Converter – not used for the direct Date conversion path,
        // but required by the method signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        LocalDate fromUtilDate = DateConversions.toLocalDate(utilDate, mockConverter);
        LocalDate fromLocalDate = DateConversions.toLocalDate(expected, mockConverter);

        // Assert
        assertEquals("Conversion from java.util.Date should yield the correct LocalDate",
                     expected, fromUtilDate);
        assertSame("Passing a LocalDate should return the same instance",
                   expected, fromLocalDate);
    }
}
