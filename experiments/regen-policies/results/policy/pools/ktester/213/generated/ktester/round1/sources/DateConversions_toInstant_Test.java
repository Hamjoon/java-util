package com.cedarsoftware.util.convert;

import java.time.Instant;
import java.time.DateTimeException;
import java.util.Date;
import java.util.stream.Stream;
import java.sql.Timestamp;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DateConversions_toInstant_Test {

    @Mock
    private Converter mockConverter; // not used by toInstant, present for API compatibility

    private static Stream<Arguments> normalConversionProvider() {
        // 2021‑10‑01T00:00:00Z
        long typicalMillis = 1_633_072_800_000L;
        return Stream.of(
                Arguments.of("java.util.Date should be converted via Date.toInstant()", new Date(typicalMillis), Instant.ofEpochMilli(typicalMillis)),
                Arguments.of("java.sql.Date triggers special branch – new util Date is created", new java.sql.Date(typicalMillis), Instant.ofEpochMilli(typicalMillis)),
                Arguments.of("java.sql.Timestamp (subclass of java.util.Date) falls through to Date.toInstant()", new Timestamp(typicalMillis), Instant.ofEpochMilli(typicalMillis)),
                Arguments.of("Epoch start (1970‑01‑01T00:00:00Z) converts correctly", new Date(0L), Instant.ofEpochMilli(0L)),
                Arguments.of("Negative epoch (one day before epoch) converts correctly", new Date(-86_400_000L), Instant.ofEpochMilli(-86_400_000L)),
                // Placeholder for overflow test – this case is not expected to be reached here
                Arguments.of("Maximum long value – conversion should fail with DateTimeException (handled in overflow tests)", new Date(Long.MAX_VALUE), null)
        );
    }

    private static Stream<Arguments> overflowProvider() {
        // Values just outside the Instant range (Instant.MAX is 31556889864403199L)
        long justAboveMax = 31_556_889_864_403_200L;          // 31556889864403200L
        long justBelowMin = -31_557_014_167_219_201L;        // -31557014167219201L
        return Stream.of(
                Arguments.of("java.util.Date just above Instant.MAX should throw DateTimeException", new Date(justAboveMax)),
                Arguments.of("java.util.Date just below Instant.MIN should throw DateTimeException", new Date(justBelowMin)),
                Arguments.of("java.sql.Date just above Instant.MAX should throw DateTimeException", new java.sql.Date(justAboveMax)),
                Arguments.of("java.sql.Date just below Instant.MIN should throw DateTimeException", new java.sql.Date(justBelowMin)),
                Arguments.of("java.util.Date with Long.MAX_VALUE epoch millis should overflow", new Date(Long.MAX_VALUE)),
                Arguments.of("java.util Date with Long.MIN_VALUE epoch millis should overflow", new Date(Long.MIN_VALUE))
        );
    }

    /**
     * Verifies that a range of valid {@link Date} subclasses are correctly
     * converted to {@link Instant}.  The test data includes:
     * <ul>
     *   <li>java.util.Date</li>
     *   <li>java.sql.Date (special branch)</li>
     *   <li>java.sql.Timestamp (extends java.util.Date, not java.sql.Date)</li>
     *   <li>Epoch start (0L)</li>
     *   <li>Negative epoch (one day before 1970‑01‑01)</li>
     *   <li>A typical positive epoch</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("normalConversionProvider")
    void toInstant_normalConversions(String description, Date input, Instant expected) {
        // WHEN
        Instant actual = DateConversions.toInstant(input, mockConverter);
        // THEN
        assertEquals(expected, actual, description);
    }

    @Test
    void toInstant_nullArgument_throwsNullPointerException() {
        // GIVEN
        Date nullDate = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class,
                () -> DateConversions.toInstant(nullDate, mockConverter),
                "Passing a null Date should result in NPE because the method casts the argument to Date");
    }

    @Test
    void toInstant_nonDateArgument_throwsClassCastException() {
        // GIVEN
        Object notADate = "2021-10-01";
        // WHEN / THEN
        assertThrows(ClassCastException.class,
                () -> DateConversions.toInstant(notADate, mockConverter),
                "Providing a non‑Date object must cause a ClassCastException at the cast operation");
    }

    /**
     * Values that lie outside the range supported by {@link Instant}
     * cause {@link Date#toInstant()} to throw {@link DateTimeException}.
     * This test covers:
     * <ul>
     *   <li>Just above {@code Instant.MAX}</li>
     *   <li>Just below {@code Instant.MIN}</li>
     *   <li>Extreme {@code Long.MAX_VALUE}</li>
     *   <li>Extreme {@code Long.MIN_VALUE}</li>
     *   <li>Same overflow checks for {@link java.sql.Date}</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("overflowProvider")
    void toInstant_overflowScenarios(String description, Date input) {
        // WHEN / THEN
        assertThrows(DateTimeException.class,
                () -> DateConversions.toInstant(input, mockConverter),
                description);
    }
}