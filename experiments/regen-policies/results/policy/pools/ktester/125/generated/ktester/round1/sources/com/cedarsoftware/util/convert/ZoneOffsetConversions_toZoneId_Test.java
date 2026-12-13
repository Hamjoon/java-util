package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.ZoneId;
import java.time.ZoneOffset;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.Mockito;
import java.time.zone.ZoneRules;
import java.io.DataOutput;
import java.io.IOException;

@ExtendWith(MockitoExtension.class)
class ZoneOffsetConversions_toZoneId_Test {

    /**
     * The {@link Converter} required by the method signature – it is not used by the implementation.
     */
    @Mock
    private Converter converter;

    /**
     * The {@link Converter} required by the method signature – it is not used by the implementation.
     */
    @Mock
    private Converter mockConverter;

    /**
     * A minimal custom {@link java.time.ZoneId} implementation used in one of the test cases.
     * The real {@code java.time.ZoneId} only requires {@code getId()} and {@code getRules()},
     * but in this project there is also an abstract {@code write(DataOutput)} method that must be
     * implemented (see compilation error). The implementation is a no‑op because the test does
     * not depend on its behaviour.
     */
//     static final class CustomZoneId extends ZoneId {

        @Override
        public String getId() {
            return "Custom/Zone";
        }

        @Override
        public ZoneRules getRules() {
            // Re‑use the rules of UTC – sufficient for the test.
            return ZoneOffset.UTC.getRules();
        }

        // Required by the project's abstract ZoneId definition.
        public void write(DataOutput out) throws IOException {
            // No‑op for testing purposes.
        }
    }

    /**
     * Supplies all valid cast scenarios (including a non‑null converter case).
     */
    private static Stream<Arguments> validCastProvider() {
        // A single reusable instance for the custom subclass test.
        CustomZoneId custom = new CustomZoneId();
        return Stream.of(// Simple ZoneOffset (UTC)
        Arguments.of(ZoneOffset.UTC, null, ZoneOffset.UTC, "Casting ZoneOffset.UTC should return the same instance."), // Region‑based ZoneId
        Arguments.of(ZoneId.of("Europe/Paris"), null, ZoneId.of("Europe/Paris"), "Casting a concrete region‑based ZoneId should return the same instance."), // Null source
        Arguments.of(null, null, null, "Casting null should return null."), // ZoneOffset with +05:00
        Arguments.of(ZoneOffset.ofHours(5), null, ZoneOffset.ofHours(5), "Casting ZoneOffset.ofHours(5) should return the same instance."), // Another region‑based ZoneId
        Arguments.of(ZoneId.of("America/New_York"), null, ZoneId.of("America/New_York"), "Casting ZoneId.of(\"America/New_York\") should return the same instance."), // System default ZoneId
        Arguments.of(ZoneId.systemDefault(), null, ZoneId.systemDefault(), "Casting the JVM's default ZoneId should return the same instance."), // Custom subclass of ZoneId
        Arguments.of(custom, null, custom, "Casting a custom ZoneId subclass should return the same instance."), // Non‑null converter (mock) – method should ignore it
        Arguments.of(ZoneOffset.UTC, Mockito.mock(Converter.class), ZoneOffset.UTC, "Even with a non‑null Converter, the original ZoneId should be returned."));
    }

    /**
     * Supplies all inputs that must trigger a {@link ClassCastException}.
     */
    private static Stream<Arguments> invalidCastProvider() {
        return Stream.of(Arguments.of("2023-01-01T00:00Z", "String"), Arguments.of(new java.util.Date(), "Date"), Arguments.of(Integer.valueOf(5), "Integer"), Arguments.of(Double.valueOf(3.14), "Double"), Arguments.of(Boolean.TRUE, "Boolean"), Arguments.of(new Object(), "Object"), Arguments.of(new int[] { 1, 2, 3 }, "int[]"), Arguments.of(java.util.Collections.emptyList(), "List"), Arguments.of(java.util.Collections.emptyMap(), "Map"), Arguments.of(java.time.Instant.now(), "Instant"), Arguments.of(java.time.LocalDateTime.now(), "LocalDateTime"), Arguments.of(Long.valueOf(123L), "Long"), Arguments.of(Character.valueOf('Z'), "Character"));
    }

    @Test
    void toZoneId_givenZoneId_returnsSameInstance() {
        // GIVEN a concrete ZoneId implementation
        java.time.ZoneId expected = ZoneOffset.UTC;
        // WHEN
        java.time.ZoneId actual = ZoneOffsetConversions.toZoneId(expected, mockConverter);
        // THEN
        assertSame(expected, actual, "The method should return the same ZoneId instance it receives.");
    }

    @Test
    void toZoneId_givenNull_returnsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        java.time.ZoneId result = ZoneOffsetConversions.toZoneId(source, mockConverter);
        // THEN
        assertNull(result, "Casting null to ZoneId should yield null.");
    }

    @Test
    void toZoneId_givenNonZoneId_throwsClassCastException() {
        // GIVEN a String, not a ZoneId
        Object source = "UTC";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> ZoneOffsetConversions.toZoneId(source, mockConverter), "Casting a non‑ZoneId object should throw ClassCastException.");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("validCastProvider")
    void toZoneId_validCasts(Object from, Converter converter, ZoneId expected, String description) {
        // WHEN
        java.time.ZoneId actual = ZoneOffsetConversions.toZoneId(from, converter);
        // THEN
        assertSame(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] Casting {0} ({1}) should throw ClassCastException")
    @MethodSource("invalidCastProvider")
    void toZoneId_invalidCasts(Object from, String typeName) {
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> ZoneOffsetConversions.toZoneId(from, null), "Casting a " + typeName + " to ZoneId must throw ClassCastException.");
    }
}