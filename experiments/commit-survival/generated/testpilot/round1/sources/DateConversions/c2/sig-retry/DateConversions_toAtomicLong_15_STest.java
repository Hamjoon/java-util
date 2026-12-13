package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Date;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class DateConversions_toAtomicLong_15_STest {

    /**
     * Verify that a {@link java.util.Date} is converted to an {@link AtomicLong}
     * containing the same epoch‑millisecond value.  The supplied {@link Converter}
     * must not be consulted for this case.
     */
    @Test
    public void testToAtomicLongFromDate() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        Date date = new Date(1_620_000_000_000L); // fixed epoch time

        // Act
        AtomicLong result = DateConversions.toAtomicLong(date, mockConverter);

        // Assert
        assertNotNull("Result must not be null for Date input", result);
        assertEquals("AtomicLong should contain the Date's time value",
                date.getTime(), result.get());

        // The conversion of a Date should not delegate to the Converter.
        Mockito.verifyNoInteractions(mockConverter);
    }

    /**
     * Verify that a {@code null} source value yields a {@code null} result.
     * This mirrors the contract of the other conversion utilities in the
     * library.
     */
    @Test
    public void testToAtomicLongFromNull() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        AtomicLong result = DateConversions.toAtomicLong(null, mockConverter);

        // Assert
        assertNull("Result should be null when input is null", result);
        Mockito.verifyNoInteractions(mockConverter);
    }
}
