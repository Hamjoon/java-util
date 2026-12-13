package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;
import org.mockito.Mockito;

/**
 * Tests for {@link LocalDateConversions#toString(Object, Converter)}.
 */
public class LocalDateConversions_toString_14_SUTest {

    @Test
    public void testToString() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        LocalDate date = LocalDate.of(2023, 1, 15);
        String expected = "2023-01-15"; // ISO‑8601 format used by LocalDate.toString()

        // Act
        String result = LocalDateConversions.toString(date, mockConverter);

        // Assert
        assertEquals("The string representation of the LocalDate should match ISO‑8601 format", expected, result);

        // Additional check: null handling – should return null rather than throwing NPE
        assertNull("Converting a null value should return null", LocalDateConversions.toString(null, mockConverter));
    }
}
