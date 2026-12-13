package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.LocalDate;

/**
 * Tests for {@link LocalDateConversions#toTimestamp(Object, Converter)}.
 */
public class LocalDateConversions_toTimestamp_8_STest {

    /**
     * Verify conversion of a {@code java.time.LocalDate} to {@code java.sql.Timestamp}.
     */
    @Test
    public void testToTimestampWithLocalDate() {
        // Arrange
        LocalDate localDate = LocalDate.of(2023, 1, 15);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        Timestamp result = LocalDateConversions.toTimestamp(localDate, mockConverter);
        Timestamp expected = Timestamp.valueOf(localDate.atStartOfDay());

        // Assert
        assertEquals("LocalDate should be converted to Timestamp at start of day",
                expected, result);

        // The mock converter must not be invoked for a supported type.
        Mockito.verifyNoInteractions(mockConverter);
    }

    /**
     * Verify that passing an unsupported type results in a {@code ClassCastException}.
     * The current implementation of {@code LocalDateConversions.toTimestamp} casts the
     * input directly to {@code LocalDate} without a type‑check, so a non‑LocalDate
     * argument triggers a {@code ClassCastException}.
     */
    @Test(expected = ClassCastException.class)
    public void testToTimestampWithUnsupportedType() {
        // Arrange
        String unsupportedInput = "unsupported";
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – this should throw ClassCastException before the converter is used.
        LocalDateConversions.toTimestamp(unsupportedInput, mockConverter);
    }
}
