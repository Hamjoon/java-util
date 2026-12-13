package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Date;
import java.time.Instant;

@ExtendWith(MockitoExtension.class)
class DateConversions_sqlDateToString_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class requires a ConverterOptions instance.
        // Using the default options is sufficient for these tests.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static Converter reference.
        converter = null;
    }

    /**
     * Verify that a {@link java.sql.Date} is converted to the same string representation as a
     * {@link java.util.Date} with the identical epoch millisecond value.
     */
    @Test
    void sqlDateToString_returnsSameStringAsToStringOnUtilDate() {
        // GIVEN
        long now = Instant.now().toEpochMilli();
        // java.sql.Date instance
        Date sqlDate = new Date(now);
        // java.util.Date with same timestamp
        java.util.Date utilDate = new java.util.Date(now);
        // WHEN
        String resultFromSql = DateConversions.sqlDateToString(sqlDate, converter);
        String expected = DateConversions.toString(utilDate, converter);
        // THEN
        assertEquals(expected, resultFromSql, "sqlDateToString should produce the same string as toString on an equivalent java.util.Date");
    }

    /**
     * Verify that passing {@code null} as the source object results in a {@link NullPointerException},
     * because the implementation casts the argument to {@link java.util.Date} without a null‑check.
     */
    @Test
    void sqlDateToString_nullArgument_throwsNullPointerException() {
        // GIVEN
        Object nullObj = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> DateConversions.sqlDateToString(nullObj, converter), "Calling sqlDateToString with a null source should throw NullPointerException");
    }

    /**
     * Verify that providing an object that is not a {@link java.util.Date} (e.g., a {@code String})
     * triggers a {@link ClassCastException} when the method attempts to cast it to {@code Date}.
     */
    @Test
    void sqlDateToString_invalidType_throwsClassCastException() {
        // GIVEN
        String notADate = "2023-01-01";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> DateConversions.sqlDateToString(notADate, converter), "Passing a non‑Date object should result in a ClassCastException");
    }

    /**
     * Verify that supplying a {@code null} {@link Converter} leads to a {@link NullPointerException}
     * inside the delegated {@code toString(...)} call.
     */
    @Test
    void sqlDateToString_nullConverter_throwsNullPointerException() {
        // GIVEN
        // epoch start
        Date sqlDate = new Date(0L);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> DateConversions.sqlDateToString(sqlDate, null), "Calling sqlDateToString with a null Converter should throw NullPointerException");
    }
}