package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Instant;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.sql.Time;
import java.sql.Timestamp;
import java.util.stream.Stream;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class DateConversions_toInstant_Test {

    /**
     * The Converter is required by the signature of the method under test, but the
     *  implementation of {@code DateConversions.toInstant} does not use it.
     *  A Mockito mock is sufficient.
     */
    @Mock
    private Converter converter;

    /**
     * The mock is only required because the method signature demands a
     *  {@code Converter}.  The implementation does not use it.
     */
    @Mock
    private Converter mockConverter;

    private static Stream<Arguments> standardCases() {
        return Stream.of(// java.util.Date (not a java.sql.Date)
        Arguments.of(new java.util.Date(1633024800000L), null, Instant.ofEpochMilli(1633024800000L)), // java.sql.Date – triggers the special branch
        Arguments.of(new java.sql.Date(1633024800000L), null, Instant.ofEpochMilli(1633024800000L)), // java.sql.Timestamp – extends java.util.Date but NOT java.sql.Date
        Arguments.of(new java.sql.Timestamp(1633024800000L), null, Instant.ofEpochMilli(1633024800000L)), // null 'from' argument – should throw NPE
        Arguments.of(null, null, NullPointerException.class));
    }

    private static Stream<Arguments> additionalCases() {
        // Helper: a non‑null Converter that does nothing (the method ignores it)
        Converter dummyConverter = Mockito.mock(Converter.class);
        // Anonymous subclass of java.util.Date overriding toInstant()
        java.util.Date customDate = new java.util.Date(5000L) {

            @Override
            public Instant toInstant() {
                return Instant.ofEpochMilli(9999L);
            }
        };
        return Stream.of(// java.sql.Time – not a java.sql.Date, else‑branch used
        Arguments.of(new Time(123456789L), null, Instant.ofEpochMilli(123456789L)), // Date with a negative epoch (before 1970)
        Arguments.of(new java.util.Date(-1000L), null, Instant.ofEpochMilli(-1000L)), // Very large epoch value (upper bound)
        Arguments.of(new java.util.Date(Long.MAX_VALUE), null, Instant.ofEpochMilli(Long.MAX_VALUE)), // Non‑Date object – should cause ClassCastException
        Arguments.of("2021-01-01", null, ClassCastException.class), // Non‑null Converter supplied – result must still be the epoch instant
        Arguments.of(new java.util.Date(0L), dummyConverter, Instant.EPOCH), // java.sql.Date with a non‑null Converter – same as above
        Arguments.of(new java.sql.Date(0L), dummyConverter, Instant.EPOCH), // Anonymous subclass overriding toInstant()
        Arguments.of(customDate, null, Instant.ofEpochMilli(9999L)));
    }

    @Test
    void toInstant_withUtilDate_returnsCorrespondingInstant() {
        // GIVEN
        // 2020‑12‑01T00:00:00Z
        long epochMillis = 1_609_459_200_000L;
        Date utilDate = new Date(epochMillis);
        // WHEN
        Instant result = DateConversions.toInstant(utilDate, converter);
        // THEN
        assertEquals(Instant.ofEpochMilli(epochMillis), result, "Instant produced from java.util.Date should match its epoch milliseconds");
    }

    @Test
    void toInstant_withSqlDate_returnsCorrespondingInstant() {
        // GIVEN
        // 2020‑12‑01T00:00:00Z
        long epochMillis = 1_609_459_200_000L;
        java.sql.Date sqlDate = new java.sql.Date(epochMillis);
        // WHEN
        Instant result = DateConversions.toInstant(sqlDate, converter);
        // THEN
        // The method creates a new java.util.Date from the same epoch millis,
        // so the resulting Instant must be identical.
        assertEquals(Instant.ofEpochMilli(epochMillis), result, "Instant produced from java.sql.Date should be based on its epoch milliseconds");
    }

    @Test
    void toInstant_withNull_throwsNullPointerException() {
        // GIVEN
        Object nullObj = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> DateConversions.toInstant(nullObj, converter), "Calling toInstant with a null argument should throw NPE");
    }

    @Test
    void toInstant_withNonDateObject_throwsClassCastException() {
        // GIVEN
        String notADate = "2020-12-01";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> DateConversions.toInstant(notADate, converter), "Calling toInstant with a non‑Date object should throw ClassCastException");
    }

    @ParameterizedTest(name = "[standard] case {index}")
    @MethodSource("standardCases")
    void toInstant_standard(Object from, Converter converter, Object expected) {
        // The expected value is either an {@link Instant} or an exception class.
        if (expected instanceof Class) {
            @SuppressWarnings("unchecked")
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
            assertThrows(exClass, () -> DateConversions.toInstant(from, converter), "Expected exception for input: " + from);
        } else {
            Instant result = DateConversions.toInstant(from, converter);
            assertEquals(expected, result, "Instant mismatch for input: " + from);
        }
    }

    @ParameterizedTest(name = "[additional] case {index}")
    @MethodSource("additionalCases")
    void toInstant_additional(Object from, Converter converter, Object expected) {
        if (expected instanceof Class) {
            @SuppressWarnings("unchecked")
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
            assertThrows(exClass, () -> DateConversions.toInstant(from, converter), "Expected exception for input: " + from);
        } else {
            Instant result = DateConversions.toInstant(from, converter);
            assertEquals(expected, result, "Instant mismatch for input: " + from);
        }
    }
}
