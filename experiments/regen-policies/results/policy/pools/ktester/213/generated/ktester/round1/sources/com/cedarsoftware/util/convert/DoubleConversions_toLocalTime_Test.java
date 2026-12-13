package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalTime;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DoubleConversions_toLocalTime_Test {

    @Mock
    private Converter // Converter is not used by the method but required by signature
    mockConverter;

    @Test
    void shouldConvertZeroSecondsToMidnight() {
        Object from = 0.0d;
        LocalTime result = DoubleConversions.toLocalTime(from, mockConverter);
        assertEquals(LocalTime.MIDNIGHT, result);
    }

    @Test
    void shouldConvertTypicalValue() {
        // 3600.5 seconds = 1 hour + 0.5 second
        Object from = 3600.5d;
        LocalTime expected = LocalTime.of(1, 0, 0, 500_000_000);
        LocalTime result = DoubleConversions.toLocalTime(from, mockConverter);
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertMaximumValidSecondValue() {
        // 86 399.999 999 999 seconds is the last nanosecond before next day
        Object from = 86_399.999_999_999d;
        LocalTime expected = LocalTime.of(23, 59, 59, 999_999_999);
        LocalTime result = DoubleConversions.toLocalTime(from, mockConverter);
        assertEquals(expected, result);
    }

    @Test
    void shouldThrowWhenNegativeSecondsProvided() {
        Object from = -1.0d;
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> DoubleConversions.toLocalTime(from, mockConverter));
        assertTrue(ex.getMessage().contains("must be >= 0 && <= 86399.999999999"));
    }

    @Test
    void shouldThrowWhenSecondsExceedOneDay() {
        // exactly 24 hours – out of range
        Object from = 86_400.0d;
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> DoubleConversions.toLocalTime(from, mockConverter));
        assertTrue(ex.getMessage().contains("must be >= 0 && <= 86399.999999999"));
    }

    /**
     * {@code from = null} triggers a {@link NullPointerException}
     * because the method attempts to unbox the argument to a primitive {@code double}.
     */
    @Test
    void testToLocalTime_NullInput() {
        Object from = null;
        NullPointerException ex = assertThrows(NullPointerException.class, () -> DoubleConversions.toLocalTime(from, mockConverter));
        // No specific message is required; the exception type is sufficient.
    }

    /**
     * Providing a non‑numeric object (e.g., a {@link String}) results in a
     * {@link ClassCastException} when the method casts the argument to {@code double}.
     */
    @Test
    void testToLocalTime_InvalidType() {
        Object from = "not-a-number";
        ClassCastException ex = assertThrows(ClassCastException.class, () -> DoubleConversions.toLocalTime(from, mockConverter));
        // The exception message typically contains the source and target types.
    }

    /**
     * {@code Double.POSITIVE_INFINITY} is a legal {@code double} value, but the
     * computed nanosecond count overflows the valid range for {@link LocalTime},
     * causing the method to wrap the resulting {@link java.time.DateTimeException}
     * into an {@link IllegalArgumentException}.
     */
    @Test
    void testToLocalTime_InfiniteValue() {
        Object from = Double.POSITIVE_INFINITY;
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> DoubleConversions.toLocalTime(from, mockConverter));
        assertTrue(ex.getMessage().contains("must be >= 0 && <= 86399.999999999"));
    }
}
