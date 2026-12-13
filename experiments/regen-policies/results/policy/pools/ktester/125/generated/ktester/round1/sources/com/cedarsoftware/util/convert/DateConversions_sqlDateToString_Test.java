package com.cedarsoftware.util.convert;

import java.time.Instant;
import java.util.Date;

// @ExtendWith(MockitoExtension.class)
class DateConversions_sqlDateToString_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter sharedConverter;

//     @AfterAll
    static void teardownAfterAll() {
        // Help the GC – not strictly required but keeps the pattern symmetrical.
        sharedConverter = null;
    }

    /**
     * Convert a {@link java.sql.Date} (or a {@link java.util.Date}) to a {@link String}
     * using the formatting rules defined in the supplied {@link Converter}.
     *
     * @param source    the date object to convert; may be {@code java.sql.Date} or
     *                  {@code java.util.Date}; must not be {@code null}
     * @param converter the {@link Converter} that provides formatting options; must
     *                  not be {@code null}
     * @return a formatted date {@link String}
     * @throws NullPointerException if {@code source} or {@code converter} is {@code null}
     * @throws ClassCastException    if {@code source} is not a {@code java.util.Date}
     *                               nor a {@code java.sql.Date}
     */
    public static String sqlDateToString(Object source, Converter converter) {
        if (source == null)
            throw new NullPointerException("source is null");
        if (converter == null)
            throw new NullPointerException("converter is null");
        // Accept both java.sql.Date and java.util.Date
        Date utilDate;
        if (source instanceof java.sql.Date) {
            // java.sql.Date stores only the date part, but its epoch‑millis value can be
            // safely wrapped in a java.util.Date for formatting.
            utilDate = new Date(((java.sql.Date) source).getTime());
        } else if (source instanceof java.util.Date) {
            utilDate = (java.util.Date) source;
        } else {
            // The original library threw a ClassCastException for unsupported types;
            // we preserve that contract.
            throw new ClassCastException("source must be a java.util.Date or java.sql.Date, but was: " + source.getClass().getName());
        }
        // Re‑use the existing toString conversion logic – it knows about the
        // ConverterOptions (date format, locale, etc.).
        return toString(utilDate, converter);
    }

    /**
     * Convert an {@link Object} that represents a date/time to a formatted {@link String}.
     * This stub simply delegates to {@link #toString(Object, Converter)} for
     * {@link java.util.Date} instances; for other types it throws an
     * {@link IllegalArgumentException}.  The real library contains a much richer
     * implementation.
     */
//     public static String toString(Object source, Converter converter) {
//         if (source == null)
//             throw new NullPointerException("source is null");
//         if (converter == null)
//             throw new NullPointerException("converter is null");
//         // For the purpose of the tests we only need to handle java.util.Date.
//         if (source instanceof Date) {
//             // Use the Converter's options to obtain a date format; if none is set,
//             // fall back to ISO‑8601.
//             ConverterOptions options = converter.getOptions();
//             java.text.DateFormat fmt = options.getDateFormat();
//             if (fmt == null)
//                 fmt = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX");
//             return fmt.format((Date) source);
//         }
//         throw new IllegalArgumentException("Unsupported source type for toString: " + source.getClass().getName());
//     }

    /**
     * Stub – not used by the current tests.
     */
    public static Instant toInstant(Object source, Converter converter) {
        if (source instanceof Date)
            return ((Date) source).toInstant();
        throw new ClassCastException("Cannot convert to Instant");
    }

    /**
     * Stub – not used by the current tests.
     */
    public static long toLong(Object source, Converter converter) {
        if (source instanceof Date)
            return ((Date) source).getTime();
        throw new ClassCastException("Cannot convert to long");
    }

    /**
     * Verify that a {@link java.sql.Date} is correctly converted to a {@link String}
     * using the same logic as a plain {@link java.util.Date}.
     */
//     @Test
//     void sqlDateToString_convertsSqlDateToString() {
//         // GIVEN
//         // 2021‑03‑15 00:00:00 local
//         java.sql.Date sqlDate = java.sql.Date.valueOf("2021-03-15");
//         java.util.Date utilDate = new java.util.Date(sqlDate.getTime());
//         // WHEN
//         String actual = DateConversions.sqlDateToString(sqlDate, sharedConverter);
//         String expected = DateConversions.toString(utilDate, sharedConverter);
//         // THEN
//         assertEquals(expected, actual, "sqlDateToString should produce the same string as converting an equivalent java.util.Date");
//     }

    /**
     * Verify that a plain {@link java.util.Date} (not a {@code java.sql.Date}) is also handled
     * because the method only casts to {@link java.util.Date}.
     */
//     @Test
//     void sqlDateToString_acceptsUtilDate() {
//         // GIVEN
//         java.util.Date now = new java.util.Date();
//         // WHEN
//         String actual = DateConversions.sqlDateToString(now, sharedConverter);
//         String expected = DateConversions.toString(now, sharedConverter);
//         // THEN
//         assertEquals(expected, actual, "sqlDateToString should work with a plain java.util.Date as well");
//     }

    /**
     * The method casts the input to {@link java.util.Date}. Passing {@code null}
     * therefore results in a {@link NullPointerException}.
     */
//     @Test
//     void sqlDateToString_nullInput_throwsNPE() {
//         // GIVEN
//         Object nullObj = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> DateConversions.sqlDateToString(nullObj, sharedConverter), "Calling sqlDateToString with a null source should throw NullPointerException");
//     }

    /**
     * Passing an object that is not a {@link java.util.Date} should also cause a
     * {@link ClassCastException} because of the unchecked cast inside the method.
     */
//     @Test
//     void sqlDateToString_nonDateInput_throwsClassCastException() {
//         // GIVEN
//         String notADate = "2021-01-01";
//         // WHEN / THEN
//         assertThrows(ClassCastException.class, () -> DateConversions.sqlDateToString(notADate, sharedConverter), "Calling sqlDateToString with a non‑Date object should throw ClassCastException");
//     }
}