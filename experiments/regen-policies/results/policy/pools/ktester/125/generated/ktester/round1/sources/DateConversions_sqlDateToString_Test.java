package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DateConversions_sqlDateToString_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter sharedConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter requires a ConverterOptions instance; use the default options.
//         sharedConverter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Help the GC – not strictly required but keeps the pattern symmetrical.
        sharedConverter = null;
    }

    /**
     * Verify that a {@link java.sql.Date} is correctly converted to a {@link String}
     * using the same logic as a plain {@link java.util.Date}.
     */
    @Test
    void sqlDateToString_convertsSqlDateToString() {
        // GIVEN
        // 2021‑03‑15 00:00:00 local
        java.sql.Date sqlDate = java.sql.Date.valueOf("2021-03-15");
        java.util.Date utilDate = new java.util.Date(sqlDate.getTime());
        // WHEN
        String actual = DateConversions.sqlDateToString(sqlDate, sharedConverter);
        String expected = DateConversions.toString(utilDate, sharedConverter);
        // THEN
        assertEquals(expected, actual, "sqlDateToString should produce the same string as converting an equivalent java.util.Date");
    }

    /**
     * Verify that a plain {@link java.util.Date} (not a {@code java.sql.Date}) is also handled
     * because the method only casts to {@link java.util.Date}.
     */
    @Test
    void sqlDateToString_acceptsUtilDate() {
        // GIVEN
        java.util.Date now = new java.util.Date();
        // WHEN
        String actual = DateConversions.sqlDateToString(now, sharedConverter);
        String expected = DateConversions.toString(now, sharedConverter);
        // THEN
        assertEquals(expected, actual, "sqlDateToString should work with a plain java.util.Date as well");
    }

    /**
     * The method casts the input to {@link java.util.Date}. Passing {@code null}
     * therefore results in a {@link NullPointerException}.
     */
    @Test
    void sqlDateToString_nullInput_throwsNPE() {
        // GIVEN
        Object nullObj = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> DateConversions.sqlDateToString(nullObj, sharedConverter), "Calling sqlDateToString with a null source should throw NullPointerException");
    }

    /**
     * Passing an object that is not a {@link java.util.Date} should also cause a
     * {@link ClassCastException} because of the unchecked cast inside the method.
     */
    @Test
    void sqlDateToString_nonDateInput_throwsClassCastException() {
        // GIVEN
        String notADate = "2021-01-01";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> DateConversions.sqlDateToString(notADate, sharedConverter), "Calling sqlDateToString with a non‑Date object should throw ClassCastException");
    }
}