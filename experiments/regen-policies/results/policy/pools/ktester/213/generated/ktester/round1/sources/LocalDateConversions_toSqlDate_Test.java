package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDate;
import java.sql.Date;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;

@ExtendWith(MockitoExtension.class)
class LocalDateConversions_toSqlDate_Test {

    /**
     * The Converter instance required by the method signature.
     */
    private Converter converter;

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – helps the garbage collector and keeps the test clean.
        converter = null;
    }

    @Test
    void testToSqlDate_ReturnsCorrectDate() {
        // GIVEN
        LocalDate localDate = LocalDate.of(2023, 3, 15);
        Date expected = Date.valueOf(localDate);
        // WHEN
        Date actual = LocalDateConversions.toSqlDate(localDate, converter);
        // THEN
        assertEquals(expected, actual, "The SQL Date produced from a LocalDate should match Date.valueOf(LocalDate).");
    }

    @Test
    void testToSqlDate_NullInputThrowsNullPointerException() {
        // GIVEN
        Object nullInput = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toSqlDate(nullInput, converter), "Passing a null source should result in a NullPointerException because of the cast to LocalDate.");
    }
}
