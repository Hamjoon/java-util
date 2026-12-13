package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.ZoneId;
import java.time.ZoneOffset;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.zone.ZoneRules;
import java.util.Objects;
import java.util.stream.Stream;
import java.util.TimeZone;
import java.io.DataOutput;

@ExtendWith(MockitoExtension.class)
class ZoneOffsetConversions_toZoneId_Test {

    /**
     * Mocked {@link Converter} – not used by the method but required by the signature.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Minimal user‑defined {@link java.time.ZoneId} implementation used to verify that
     * {@code toZoneId} works with any concrete subclass of {@link java.time.ZoneId}.
     */
//     private static final class CustomZoneId extends java.time.ZoneId {

        private static final long serialVersionUID = 1L;

        @Override
        public String getId() {
            return "CustomZoneId";
        }

        @Override
        public ZoneRules getRules() {
            // Return the rules of UTC – sufficient for the test; the rules are never examined.
            return ZoneOffset.UTC.getRules();
        }

        /**
         * The abstract {@code write(DataOutput)} method that appears in the project's
         * version of {@code java.time.ZoneId}.  The exact signature (no {@code throws})
         * matches that abstract declaration.
         */
        protected void write(DataOutput out) {
            // No‑op – the test never serialises this instance.
        }

        @Override
        public boolean equals(Object obj) {
            return this == obj || (obj instanceof CustomZoneId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(getId());
        }

        @Override
        public String toString() {
            return "CustomZoneId";
        }
    }

    private static Stream<Arguments> provideSuccessfulConversions() {
        // Custom ZoneId implementation for the dedicated test case
        CustomZoneId customZoneId = new CustomZoneId();
        return Stream.of(// Successful conversions – group: Successful conversions
        Arguments.of(ZoneOffset.UTC, ZoneOffset.UTC, "Casting a ZoneOffset (which implements ZoneId) should return the same instance."), Arguments.of(java.time.ZoneId.of("America/New_York"), java.time.ZoneId.of("America/New_York"), "Casting a concrete ZoneId obtained via ZoneId.of should return an equal ZoneId."), Arguments.of(null, null, "Casting a null reference should return null without throwing an exception."), // Converter parameter ignored – non‑null converter (the test still uses mockConverter)
        Arguments.of(java.time.ZoneId.of("Europe/London"), java.time.ZoneId.of("Europe/London"), "A non‑null Converter is ignored; the method still returns the original ZoneId instance."), // Custom ZoneId implementation
        Arguments.of(customZoneId, customZoneId, "A user‑defined class that implements ZoneId can be cast and returned unchanged."), // Other valid ZoneOffsets
        Arguments.of(ZoneOffset.ofHoursMinutes(5, 30), ZoneOffset.ofHoursMinutes(5, 30), "A non‑UTC ZoneOffset is a valid ZoneId; the cast returns the same instance."), Arguments.of(ZoneOffset.ofHours(-4), ZoneOffset.ofHours(-4), "A negative ZoneOffset (e.g., -04:00) is also a ZoneId and should be returned unchanged."), // Other valid ZoneIds
        Arguments.of(java.time.ZoneId.of("Europe/Paris"), java.time.ZoneId.of("Europe/Paris"), "Casting a different concrete ZoneId (Paris) should return the same instance."));
    }

    private static Stream<Arguments> provideInvalidConversions() {
        return Stream.of(// Invalid conversions – group: Invalid conversions
        Arguments.of("Europe/Paris", "Passing a String that is not a ZoneId should result in a ClassCastException."), Arguments.of(123, "Passing an Integer should cause a ClassCastException because it cannot be cast to ZoneId."), Arguments.of(TimeZone.getTimeZone("UTC"), "Passing a java.util.TimeZone instance (different type) should throw ClassCastException."), // Additional invalid conversions – group: Additional invalid conversions
        Arguments.of(true, "Passing a Boolean should cause a ClassCastException because it cannot be cast to ZoneId."), Arguments.of(3.14, "Passing a Double should cause a ClassCastException because it cannot be cast to ZoneId."), Arguments.of(new int[] { 1, 2, 3 }, "Passing an int array should cause a ClassCastException because an array cannot be cast to ZoneId."), Arguments.of(new Object(), "Passing a plain Object instance should cause a ClassCastException."), Arguments.of(java.time.LocalDate.now(), "Passing a LocalDate (a temporal type unrelated to ZoneId) should cause a ClassCastException."));
    }

    @Test
    void toZoneId_WithValidZoneId_ReturnsSameInstance() {
        // given
        java.time.ZoneId expected = ZoneOffset.ofHoursMinutes(5, 30);
        // when
        java.time.ZoneId actual = ZoneOffsetConversions.toZoneId(expected, mockConverter);
        // then
        assertSame(expected, actual, "Method should return the same ZoneId instance that was supplied");
    }

    @Test
    void toZoneId_WithNull_ReturnsNull() {
        // given
        Object from = null;
        // when
        java.time.ZoneId result = ZoneOffsetConversions.toZoneId(from, mockConverter);
        // then
        assertNull(result, "Casting null to ZoneId should yield null");
    }

    @Test
    void toZoneId_WithIncompatibleType_ThrowsClassCastException() {
        // given
        Object from = "not a ZoneId";
        // when / then
        assertThrows(ClassCastException.class, () -> ZoneOffsetConversions.toZoneId(from, mockConverter), "Casting a non‑ZoneId object should throw ClassCastException");
    }

    /**
     * Successful conversion cases – the method should simply return the same
     * {@link ZoneId} instance that was supplied (or {@code null} when the input is {@code null}).
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideSuccessfulConversions")
    void toZoneId_SuccessfulConversions(Object from, ZoneId expected, String description) {
        // The converter argument is deliberately varied (null or a real instance) in the data provider.
        java.time.ZoneId result = ZoneOffsetConversions.toZoneId(from, mockConverter);
        if (expected == null) {
            assertNull(result, description);
        } else {
            assertSame(expected, result, description);
        }
    }

    /**
     * Invalid conversion cases – a {@link ClassCastException} must be thrown.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideInvalidConversions")
    void toZoneId_InvalidConversions(Object from, String description) {
        assertThrows(ClassCastException.class, () -> ZoneOffsetConversions.toZoneId(from, mockConverter), description);
    }
}