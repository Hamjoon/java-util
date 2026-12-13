package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Fixed unit test for {@link LocalDateTimeConversions#toSqlDate(Object, Converter)}.
 *
 * The original test passed a {@code String} value and mocked a conversion to {@code Long},
 * which caused a {@code ClassCastException} because the implementation first tries to
 * convert the supplied value to a {@code LocalDateTime}.  This test now supplies a
 * {@code LocalDateTime} directly and uses a real {@code Converter} instance (the
 * library provides a no‑arg constructor) so the conversion logic can be exercised
 * without any mocking.
 */
public class LocalDateTimeConversions_toSqlDate_12_SBTest {

    @Test
    public void testToSqlDate() {
        // Arrange: a LocalDateTime representing 2021‑01‑01T00:00:00
        LocalDateTime input = LocalDateTime.of(2021, 1, 1, 0, 0);
        // Expected java.sql.Date (date‑only, time is discarded)
        Date expected = Date.valueOf(LocalDate.of(2021, 1, 1));

        // Use the real Converter implementation provided by the library
        Converter converter = new Converter();

        // Act
        Date sqlDate = LocalDateTimeConversions.toSqlDate(input, converter);

        // Assert
        assertNotNull("Resulting java.sql.Date should not be null", sqlDate);
        assertEquals("java.sql.Date should represent the expected date", expected, sqlDate);
    }
}
