package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toDouble_Test {

    /**
     * A mock Converter is sufficient – the method under test does not invoke any Converter behaviour.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Simple immutable holder for the arguments required by the parameterised tests.
     */
    private static final class ArgumentsHolder {

        // ISO‑8601 representation of the OffsetDateTime
        final String fromString;

        // null or any object; the mock will be used in the test
        final Object converterObject;

        // Expected double result
        final double expected;

        // Test description (used as display name)
        final String description;

        ArgumentsHolder(String fromString, Object converterObject, double expected, String description) {
            this.fromString = fromString;
            this.converterObject = converterObject;
            this.expected = expected;
            this.description = description;
        }
    }

    /* --------------------------------------------------------------
     *  Normal conversion test cases (parameterised)
     * -------------------------------------------------------------- */
    private static Stream<ArgumentsHolder> normalConversionProvider() {
        return Stream.of(// Typical positive OffsetDateTime with +02:00 offset and nanoseconds
        new ArgumentsHolder("2023-01-01T12:34:56.123456789+02:00", null, 1672569296.1234567, "Typical positive OffsetDateTime with non‑zero nanos and +02:00 offset"), // Unix epoch instant
        new ArgumentsHolder("1970-01-01T00:00:00Z", null, 0.0, "Unix epoch instant"), // Pre‑1970 date (negative epoch seconds)
        new ArgumentsHolder("1960-01-01T00:00:00Z", null, -315619200.0, "Pre‑1970 OffsetDateTime"), // Zero nanos
        new ArgumentsHolder("2022-05-10T10:00:00Z", null, 1652176800.0, "OffsetDateTime with zero nanos"), // Maximum nanosecond value (should round up to next whole second)
        new ArgumentsHolder("2022-05-10T10:00:00.999999999Z", null, 1652176801.0, "OffsetDateTime with maximum nanosecond value"), // Same epoch test but with a non‑null Converter object
        new ArgumentsHolder("1970-01-01T00:00:00Z", // any non‑null object; the mock will be used
        new Object(), 0.0, "Epoch with non‑null Converter"));
    }

    /* --------------------------------------------------------------
     *  Offset variation test cases (parameterised)
     * -------------------------------------------------------------- */
    private static Stream<ArgumentsHolder> offsetVariationProvider() {
        return Stream.of(new ArgumentsHolder("2023-03-15T12:45:30.123456789+05:30", null, 1678864530.1234567, "Offset +05:30"), new ArgumentsHolder("2023-03-15T12:15:30.123456789-04:00", null, 1678896930.1234567, "Negative offset -04:00"));
    }

    @Test
    void toDouble_WholeSeconds() {
        // GIVEN an OffsetDateTime representing an exact whole‑second instant
        OffsetDateTime odt = OffsetDateTime.of(2023, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC);
        // WHEN converting to double
        double result = OffsetDateTimeConversions.toDouble(odt, mockConverter);
        // THEN the double value equals the epoch second as a double
        long expectedEpochSecond = odt.toInstant().getEpochSecond();
        assertEquals((double) expectedEpochSecond, result, "Double conversion of whole‑second OffsetDateTime should equal its epoch second");
    }

    @Test
    void toDouble_WithNanos() {
        // GIVEN an OffsetDateTime with a known nanosecond component
        // 0.123456789 seconds
        int nanos = 123_456_789;
        OffsetDateTime odt = OffsetDateTime.of(2023, 1, 1, 12, 34, 56, nanos, ZoneOffset.UTC);
        // WHEN converting to double
        double result = OffsetDateTimeConversions.toDouble(odt, mockConverter);
        // THEN the double value equals epoch seconds plus nanos/1_000_000_000
        long epochSecond = odt.toInstant().getEpochSecond();
        double expected = epochSecond + nanos / 1_000_000_000.0;
        assertEquals(expected, result, 1e-12, "Double conversion should combine seconds and nanos accurately");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("normalConversionProvider")
    void toDouble_NormalConversions(ArgumentsHolder holder) {
        // GIVEN an OffsetDateTime parsed from the supplied ISO‑8601 string
        OffsetDateTime odt = OffsetDateTime.parse(holder.fromString);
        // WHEN converting to double (use mockConverter unless a specific non‑null object is supplied)
        Converter converter = holder.converterObject == null ? mockConverter : mockConverter;
        double result = OffsetDateTimeConversions.toDouble(odt, converter);
        // THEN the result matches the expected double within a tight tolerance
        assertEquals(holder.expected, result, 1e-12, () -> "Conversion of " + holder.fromString + " produced unexpected double value");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("offsetVariationProvider")
    void toDouble_OffsetVariations(ArgumentsHolder holder) {
        OffsetDateTime odt = OffsetDateTime.parse(holder.fromString);
        double result = OffsetDateTimeConversions.toDouble(odt, mockConverter);
        assertEquals(holder.expected, result, 1e-12, () -> "Offset variation conversion failed for " + holder.fromString);
    }

    /* --------------------------------------------------------------
     *  Error handling test cases
     * -------------------------------------------------------------- */
    @Test
    void toDouble_NullInput_ThrowsNPE() {
        // GIVEN a null OffsetDateTime
        Object nullOdt = null;
        // WHEN invoking the conversion
        // THEN a NullPointerException is expected (the cast succeeds, but toInstant() will NPE)
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toDouble(nullOdt, mockConverter), "Passing null should result in NullPointerException");
    }

    @Test
    void toDouble_WrongType_ThrowsClassCastException() {
        // GIVEN an object of the wrong type (String)
        Object wrongType = "2022-01-01";
        // WHEN invoking the conversion
        // THEN a ClassCastException is expected at the cast to OffsetDateTime
        assertThrows(ClassCastException.class, () -> OffsetDateTimeConversions.toDouble(wrongType, mockConverter), "Passing a non‑OffsetDateTime should result in ClassCastException");
    }
}
