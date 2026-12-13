package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicLong;
import org.mockito.Mockito;

/**
 * Tests for {@link LocalDateConversions#toAtomicLong(Object, Converter)}.
 */
public class LocalDateConversions_toAtomicLong_7_SBTest {

    @Test
    public void testToAtomicLongFromLocalDate() {
        // Arrange – a mock Converter (should not be used for LocalDate input)
        Converter mockConverter = Mockito.mock(Converter.class);
        LocalDate date = LocalDate.of(2020, 1, 1);
        long expected = date.toEpochDay();

        // Act
        AtomicLong result = LocalDateConversions.toAtomicLong(date, mockConverter);

        // Assert
        assertNotNull("Resulting AtomicLong must not be null", result);
        assertEquals("AtomicLong value should match the epoch day of the LocalDate", expected, result.get());

        // Verify that the converter was never consulted
        Mockito.verifyZeroInteractions(mockConverter);
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicLongWithInvalidTypeThrows() {
        // Arrange – a mock Converter (won't be used because conversion fails before)
        Converter mockConverter = Mockito.mock(Converter.class);
        String invalidInput = "not-a-date";

        // Act – this should throw a ClassCastException because the method expects a LocalDate
        LocalDateConversions.toAtomicLong(invalidInput, mockConverter);
    }
}
