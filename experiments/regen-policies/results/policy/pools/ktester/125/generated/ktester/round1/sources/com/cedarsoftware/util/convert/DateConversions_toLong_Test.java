package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Timestamp;
import java.util.Date;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link DateConversions#toLong(Object, Converter)}.
 *
 * The method simply casts the supplied object to {@link java.util.Date}
 * and returns {@code Date#getTime()}.  The tests therefore focus on:
 * <ul>
 *   <li>Correct conversion for various {@code Date} subclasses.</li>
 *   <li>Behaviour with {@code null} arguments.</li>
 *   <li>Propagation of exceptions thrown by overridden {@code getTime()}.</li>
 *   <li>Edge‑case timestamps (Long.MAX_VALUE / Long.MIN_VALUE).</li>
 *   <li>Ensuring the {@code Converter} argument is ignored.</li>
 * </ul>
 */
@ExtendWith(MockitoExtension.class)
class DateConversions_toLong_Test {

    @Mock
    Converter mockConverter;   // not used by toLong, but required by the method signature

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources needed for these tests
    }

    @BeforeEach
    void setupBeforeEach() {
        // Mockito initialises @Mock fields automatically
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup required
    }

    /* --------------------------------------------------------------------- */
    /*  Existing explicit tests (kept for readability)                      */
    /* --------------------------------------------------------------------- */

    @Test
    void toLong_returnsTimeFromUtilDate() {
        long expectedMillis = 1_632_072_800_000L; // 2021‑10‑01T00:00:00Z
        Date date = new Date(expectedMillis);
        long actual = DateConversions.toLong(date, mockConverter);
        assertEquals(expectedMillis, actual,
                "toLong should return the same epoch millis as Date#getTime()");
    }

    @Test
    void toLong_returnsTimeFromSqlDate() {
        long expectedMillis = 1_632_072_800_000L;
        java.sql.Date sqlDate = new java.sql.Date(expectedMillis);
        long actual = DateConversions.toLong(sqlDate, mockConverter);
        assertEquals(expectedMillis, actual,
                "toLong should handle java.sql.Date (subclass of java.util.Date)");
    }

    @Test
    void toLong_returnsTimeFromTimestamp() {
        long expectedMillis = 1_632_072_800_123L; // includes nanos part, but getTime() truncates to millis
        Timestamp ts = new Timestamp(expectedMillis);
        ts.setNanos(123_456_789); // extra nanos, should be ignored by getTime()
        long actual = DateConversions.toLong(ts, mockConverter);
        assertEquals(expectedMillis, actual,
                "toLong should return the millisecond part of a Timestamp");
    }

    @Test
    void toLong_throwsClassCastExceptionForNonDate() {
        Object notADate = "2021-10-01";
        assertThrows(ClassCastException.class,
                () -> DateConversions.toLong(notADate, mockConverter),
                "toLong should throw ClassCastException when the source object is not a Date");
    }

    @Test
    void toLong_throwsNullPointerExceptionWhenSourceIsNull() {
        Object nullObj = null;
        assertThrows(NullPointerException.class,
                () -> DateConversions.toLong(nullObj, mockConverter),
                "toLong should throw NPE when the source object is null");
    }

    /* --------------------------------------------------------------------- */
    /*  Parameterised tests covering the JSON‑driven test matrix            */
    /* --------------------------------------------------------------------- */

    /** Valid Date conversion cases (epoch, known timestamp, Timestamp). */
    @ParameterizedTest(name = "{3}")
    @MethodSource("validDateProvider")
    void toLong_validDates(Object from, Converter converter, long expected, String description) {
        long actual = DateConversions.toLong(from, converter);
        assertEquals(expected, actual, description);
    }

    static Stream<Arguments> validDateProvider() {
        return Stream.of(
                Arguments.of(new Date(0L), null, 0L,
                        "Converts a Date representing the epoch (0 milliseconds) to 0"),
                Arguments.of(new Date(1622548800000L), null, 1622548800000L,
                        "Converts a Date with known timestamp (2021‑06‑01T12:00:00Z)"),
                Arguments.of(new Timestamp(1622548800000L), null, 1622548800000L,
                        "Converts a java.sql.Timestamp (inherits getTime())")
        );
    }

    /** Invalid input cases – expecting specific exceptions. */
    @ParameterizedTest(name = "{3}")
    @MethodSource("invalidInputProvider")
    void toLong_invalidInputs(Object from, Converter converter, Class<? extends Throwable> expectedException,
                              String description) {
        assertThrows(expectedException,
                () -> DateConversions.toLong(from, converter),
                description);
    }

    static Stream<Arguments> invalidInputProvider() {
        return Stream.of(
                Arguments.of(null, null, NullPointerException.class,
                        "Passing a null 'from' argument should cause NullPointerException"),
                Arguments.of("2021-01-01", null, ClassCastException.class,
                        "Passing a non‑Date object (String) should cause ClassCastException")
        );
    }

    /** Boundary timestamp values (Long.MAX_VALUE, Long.MIN_VALUE, -1). */
    @ParameterizedTest(name = "{3}")
    @MethodSource("boundaryTimestampProvider")
    void toLong_boundaryTimestamps(Object from, Converter converter, long expected, String description) {
        long actual = DateConversions.toLong(from, converter);
        assertEquals(expected, actual, description);
    }

    static Stream<Arguments> boundaryTimestampProvider() {
        return Stream.of(
                Arguments.of(new Date(Long.MAX_VALUE), null, Long.MAX_VALUE,
                        "Date constructed with Long.MAX_VALUE should return the same max value"),
                Arguments.of(new Date(Long.MIN_VALUE), null, Long.MIN_VALUE,
                        "Date constructed with Long.MIN_VALUE should return the same min value"),
                Arguments.of(new Date(-1L), null, -1L,
                        "Negative epoch milliseconds (-1) are correctly returned")
        );
    }

    /** Subclass handling – java.sql.Date and Timestamp subclass overriding getTime(). */
    @ParameterizedTest(name = "{3}")
    @MethodSource("subclassHandlingProvider")
    void toLong_subclassHandling(Object from, Converter converter, long expected, String description) {
        long actual = DateConversions.toLong(from, converter);
        assertEquals(expected, actual, description);
    }

    static Stream<Arguments> subclassHandlingProvider() {
        // java.sql.Date extends java.util.Date
        java.sql.Date sqlDate = new java.sql.Date(1622548800000L);

        // Timestamp subclass that overrides getTime() to return a fixed value (999)
        Timestamp customTs = new Timestamp(1622548800123L) {
            @Override
            public long getTime() {
                return 999L;
            }
        };

        return Stream.of(
                Arguments.of(sqlDate, null, 1622548800000L,
                        "java.sql.Date extends java.util.Date; getTime() yields same millis"),
                Arguments.of(customTs, null, 999L,
                        "Timestamp subclass overrides getTime(); should return overridden value")
        );
    }

    /** Verify that a non‑null Converter argument is ignored. */
    @Test
    void toLong_nonNullConverterIgnored() {
        Date date = new Date(123456789L);
        // Pass a real (mocked) converter – it must not affect the result.
        long actual = DateConversions.toLong(date, mockConverter);
        assertEquals(123456789L, actual,
                "Converter argument is not used; result must equal Date#getTime()");
    }

    /** A Date subclass whose getTime() throws – the exception must propagate. */
    @Test
    void toLong_overriddenGetTimeExceptionPropagated() {
        Date explodingDate = new Date() {
            @Override
            public long getTime() {
                throw new IllegalStateException("forced");
            }
        };
        assertThrows(IllegalStateException.class,
                () -> DateConversions.toLong(explodingDate, null),
                "Exception from overridden getTime() should propagate");
    }
}