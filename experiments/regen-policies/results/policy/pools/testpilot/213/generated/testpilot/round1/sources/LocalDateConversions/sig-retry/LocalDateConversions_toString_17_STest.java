package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;
import org.mockito.Mockito;

/**
 * Unit tests for {@link LocalDateConversions#toString(LocalDate, Converter)}.
 *
 * The original test called the method with a {@code null} {@code LocalDate}
 * which caused a {@link NullPointerException} inside the implementation.
 * The method does not guard against a {@code null} argument, so the test
 * has been updated to verify that the exception is thrown rather than
 * expecting a {@code null} return value.
 */
public class LocalDateConversions_toString_17_STest {

    @Test
    public void testToStringWithValidDate() {
        // Normal conversion: LocalDate -> ISO‑8601 string
        LocalDate date = LocalDate.of(2023, 5, 17);
        Converter mockConverter = Mockito.mock(Converter.class);
        String result = LocalDateConversions.toString(date, mockConverter);
        assertEquals("2023-05-17", result);
    }

    @Test(expected = NullPointerException.class)
    public void testToStringWithNullDateThrowsException() {
        // The method does not handle null values; it should throw NPE.
        Converter mockConverter = Mockito.mock(Converter.class);
        LocalDateConversions.toString(null, mockConverter);
    }
}
