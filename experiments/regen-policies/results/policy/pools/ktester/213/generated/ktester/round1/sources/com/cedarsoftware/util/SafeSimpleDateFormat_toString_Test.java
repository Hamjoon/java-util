package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.text.NumberFormat;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SafeSimpleDateFormat_toString_Test {

    private static Stream<String> provideFormatsForReturnCheck() {
        return Stream.of(// typical pattern
        "yyyy-MM-dd", // empty pattern
        "", // ISO‑8601 with literals & zone
        "yyyy-MM-dd'T'HH:mm:ssZ", // quoted literals and spaces
        "'Week' w 'of' yyyy");
    }

    /**
     * Supplies a {@code Stream} of arguments where each element contains:
     * <ul>
     *   <li>the format string for the constructor</li>
     *   <li>a {@code Consumer<SafeSimpleDateFormat>} that performs a specific
     *       state‑changing call (lenient, time‑zone, calendar, number‑format)</li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> provideFormatsAndStateMutators() {
        return Stream.of(// setLenient(false)
        org.junit.jupiter.params.provider.Arguments.of("yyyy/MM/dd", (java.util.function.Consumer<SafeSimpleDateFormat>) sdf -> sdf.setLenient(false)), // setTimeZone(UTC)
        org.junit.jupiter.params.provider.Arguments.of("dd-MM-yyyy", (java.util.function.Consumer<SafeSimpleDateFormat>) sdf -> sdf.setTimeZone(TimeZone.getTimeZone("UTC"))), // setCalendar(new GregorianCalendar())
        org.junit.jupiter.params.provider.Arguments.of("MM/dd/yyyy HH:mm", (java.util.function.Consumer<SafeSimpleDateFormat>) sdf -> {
            Calendar cal = new GregorianCalendar();
            sdf.setCalendar(cal);
        }), // setNumberFormat(NumberFormat.getInstance())
        org.junit.jupiter.params.provider.Arguments.of("EEE, MMM d, ''yy", (java.util.function.Consumer<SafeSimpleDateFormat>) sdf -> {
            NumberFormat nf = NumberFormat.getInstance();
            sdf.setNumberFormat(nf);
        }));
    }

    @Test
    void toStringReturnsProvidedFormat() {
        // given
        String format = "yyyy/MM/dd HH:mm:ss";
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(format);
        // when
        String result = sdf.toString();
        // then
        assertEquals(format, result, "toString() should return the exact format string supplied to the constructor");
    }

    @Test
    void toStringWithSimplePattern() {
        // given
        String format = "dd-MMM-yy";
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(format);
        // when
        String result = sdf.toString();
        // then
        assertEquals(format, result);
    }

    @Test
    void toStringWithEmptyPattern() {
        // given
        String format = "";
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(format);
        // when
        String result = sdf.toString();
        // then
        assertEquals(format, result, "Empty format string should be returned unchanged");
    }

    @Test
    void toStringWithNullPatternThrowsException() {
        // given / when / then
        assertThrows(NullPointerException.class, () -> new SafeSimpleDateFormat(null), "Constructor should reject null format and cause NPE before toString() is called");
    }

    /* -----------------------------------------------------------------
     *  Group 1: toString() must return the exact format supplied to the
     *           constructor.
     * ----------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] format={0}")
    @MethodSource("provideFormatsForReturnCheck")
    void testToStringReturnsProvidedFormat(String format) {
        // given
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(format);
        // when
        String result = sdf.toString();
        // then
        assertEquals(format, result, "toString() should return the exact format string supplied to the constructor");
    }

    /* -----------------------------------------------------------------
     *  Group 2: toString() must stay unchanged after mutating state.
     * ----------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] format={0} – {1}")
    @MethodSource("provideFormatsAndStateMutators")
    void testToStringUnchangedAfterStateChanges(String format, java.util.function.Consumer<SafeSimpleDateFormat> mutator) {
        // given
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(format);
        // capture the original string before any mutation
        String original = sdf.toString();
        // when – apply the state‑changing operation
        mutator.accept(sdf);
        String afterMutation = sdf.toString();
        // then – the format string must be identical
        assertEquals(original, afterMutation, "toString() must remain unchanged after state mutation");
    }

    /* -----------------------------------------------------------------
     *  Group 3: repeated invocations of toString() must be consistent.
     * ----------------------------------------------------------------- */
    @Test
    void testToStringMultipleInvocationsConsistency() {
        // given
        String format = "yyyyMMdd";
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(format);
        // when & then – call toString() several times and verify each result
        for (int i = 0; i < 5; i++) {
            assertEquals(format, sdf.toString(), "Each invocation of toString() should return the same format string");
        }
    }

    /* -----------------------------------------------------------------
     *  Additional sanity checks (already present in the original scaffold)
     * ----------------------------------------------------------------- */
    @Test
    void toStringReturnsProvidedFormat_originalScaffold() {
        // given
        String format = "yyyy/MM/dd HH:mm:ss";
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(format);
        // when
        String result = sdf.toString();
        // then
        assertEquals(format, result, "toString() should return the exact format string supplied to the constructor");
    }

    @Test
    void toStringWithSimplePattern_originalScaffold() {
        // given
        String format = "dd-MMM-yy";
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(format);
        // when
        String result = sdf.toString();
        // then
        assertEquals(format, result);
    }

    @Test
    void toStringWithEmptyPattern_originalScaffold() {
        // given
        String format = "";
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(format);
        // when
        String result = sdf.toString();
        // then
        assertEquals(format, result, "Empty format string should be returned unchanged");
    }

    @Test
    void toStringWithNullPatternThrowsException_originalScaffold() {
        // given / when / then
        assertThrows(NullPointerException.class, () -> new SafeSimpleDateFormat(null), "Constructor should reject null format and cause NPE before toString() is called");
    }
}
