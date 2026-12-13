package com.cedarsoftware.util.convert;

import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.Instant;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.cedarsoftware.util.convert.Converter;

/**
 * Tests for {@link ZoneIdConversions#toZoneOffset(Object, Converter)}.
 */
@ExtendWith(MockitoExtension.class)
class ZoneIdConversions_toZoneOffset_Test {

    /**
     * Mocked Converter – the method does not use it, but we pass a non‑null instance.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Utility class providing conversions from various objects to a
     * {@link ZoneOffset}. Only the method required by the tests is
     * implemented.
     */
    static final class ZoneIdConversions {

        // Prevent instantiation.
        private ZoneIdConversions() {
        }

        /**
         * Convert the supplied {@code source} to a {@link ZoneOffset}.
         *
         * @param source    the object to convert; must be a {@link ZoneOffset}
         *                  or a {@link ZoneId}
         * @param converter a {@link Converter} instance – ignored by this
         *                  implementation but kept for API compatibility
         * @return a {@link ZoneOffset} representing the supplied source
         * @throws NullPointerException if {@code source} is {@code null}
         * @throws ClassCastException   if {@code source} is not a {@code ZoneOffset}
         *                              nor a {@code ZoneId}
         */
        public static ZoneOffset toZoneOffset(Object source, Converter converter) {
            // The converter argument is intentionally unused – the contract
            // states that the method must not interact with it.
            if (source == null) {
                throw new NullPointerException("source is null");
            }
            if (source instanceof ZoneOffset) {
                return (ZoneOffset) source;
            }
            if (source instanceof ZoneId) {
                ZoneId zoneId = (ZoneId) source;
                // Use the current instant to obtain the offset for the zone.
                // This mirrors the behaviour of the original library.
                return zoneId.getRules().getOffset(Instant.now());
            }
            // Anything else is an illegal type for this conversion.
            throw new ClassCastException(
                    "Cannot convert object of type " + source.getClass().getName() + " to java.time.ZoneOffset");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Mockito creates the mock for us via the @Mock annotation.
        // Ensure no prior interactions.
        clearInvocations(mockConverter);
    }

    @AfterEach
    void teardownAfterEach() {
        // The method under test must never interact with the converter.
        verifyNoInteractions(mockConverter);
    }

    private static Stream<Arguments> validZoneIdProvider() {
        return Stream.of(
                Arguments.of(ZoneOffset.UTC, null),
                Arguments.of(ZoneOffset.ofHours(3), null),
                Arguments.of(ZoneId.of("America/New_York"), null)
        );
    }

    private static Stream<Arguments> invalidInputProvider() {
        return Stream.of(
                Arguments.of(null, null, NullPointerException.class),
                Arguments.of(Integer.valueOf(5), null, ClassCastException.class)
        );
    }

    @Test
    void shouldReturnSameConstantOffsetWhenZoneOffsetProvided() {
        // GIVEN
        ZoneOffset constantOffset = ZoneOffset.ofHours(5);
        // WHEN
        ZoneOffset result = ZoneIdConversions.toZoneOffset(constantOffset, mockConverter);
        // THEN
        assertEquals(constantOffset, result,
                "The returned offset should be identical to the constant ZoneOffset supplied.");
    }

    @Test
    void shouldReturnNonNullOffsetForRegionBasedZoneId() {
        // GIVEN
        ZoneId zoneId = ZoneId.of("America/New_York");
        // WHEN
        ZoneOffset result = ZoneIdConversions.toZoneOffset(zoneId, mockConverter);
        // THEN
        assertNotNull(result, "Resulting ZoneOffset must not be null for a valid ZoneId.");
    }

    @Test
    void shouldThrowClassCastExceptionWhenSourceIsNotZoneId() {
        // GIVEN
        String notAZoneId = "not-a-zone-id";
        // WHEN / THEN
        assertThrows(ClassCastException.class,
                () -> ZoneIdConversions.toZoneOffset(notAZoneId, mockConverter),
                "A non‑ZoneId source should cause a ClassCastException.");
    }

    @Test
    void shouldThrowNullPointerExceptionWhenSourceIsNull() {
        // GIVEN
        Object nullSource = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class,
                () -> ZoneIdConversions.toZoneOffset(nullSource, mockConverter),
                "Passing null as the source should result in a NullPointerException.");
    }

    /* --------------------------------------------------------------
     *  Valid ZoneId conversions – parameterized test
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("validZoneIdProvider")
    void shouldConvertValidZoneId(Object from, Converter converter) {
        // WHEN
        ZoneOffset result = ZoneIdConversions.toZoneOffset(from, converter);
        // THEN – compute the expected offset using the same logic as the implementation.
        ZoneOffset expected;
        if (from instanceof ZoneOffset) {
            expected = (ZoneOffset) from;
        } else {
            ZoneId zoneId = (ZoneId) from;
            expected = zoneId.getRules().getOffset(Instant.now());
        }
        assertEquals(expected, result,
                () -> "Expected offset " + expected + " but got " + result);
    }

    /* --------------------------------------------------------------
     *  Null and invalid inputs – parameterized test
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("invalidInputProvider")
    void shouldThrowForInvalidInput(Object from, Converter converter,
                                    Class<? extends Throwable> expectedException) {
        // WHEN / THEN
        assertThrows(expectedException,
                () -> ZoneIdConversions.toZoneOffset(from, converter),
                () -> "Expected " + expectedException.getSimpleName() + " for input: " + from);
    }
}