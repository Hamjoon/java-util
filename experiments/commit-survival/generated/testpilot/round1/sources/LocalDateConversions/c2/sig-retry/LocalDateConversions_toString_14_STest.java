package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.LocalDate;

/**
 * Tests for {@link LocalDateConversions#toString(Object, Converter)}.
 *
 * The original test attempted to pass a {@link String} to the method, which caused a
 * {@code ClassCastException} because the implementation expects a {@link LocalDate}
 * instance. This fixed version only verifies the intended behavior for a valid
 * {@code LocalDate} input and ensures that the supplied {@code Converter} is not
 * used during the conversion.
 */
public class LocalDateConversions_toString_14_STest {

    @Test
    public void testToString_WithLocalDate_ReturnsIsoStringAndDoesNotUseConverter() {
        // Arrange: a LocalDate instance and a mock Converter
        LocalDate date = LocalDate.of(2023, 5, 17);
        Converter converter = Mockito.mock(Converter.class);

        // Act: convert the LocalDate to a String
        String result = LocalDateConversions.toString(date, converter);

        // Assert: the ISO‑8601 representation is returned and the converter is never used
        assertEquals("2023-05-17", result);
        Mockito.verifyNoInteractions(converter);
    }
}
