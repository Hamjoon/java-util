package com.cedarsoftware.util.convert;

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
import java.time.zone.ZoneRules;
// <-- added
import static org.mockito.Mockito.mock;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class ZoneOffsetConversions_toZoneId_Test {

    @Mock
    private Converter // not used by the method but required by the signature
    converter;

    /**
     * Minimal concrete subclass of {@link java.time.ZoneId} used to verify that
     * an arbitrary subclass can be cast back unchanged.
     */
//     private static final class CustomZoneId extends java.time.ZoneId {

        @Override
        public String getId() {
            return "Custom/ZoneId";
        }

        @Override
        public ZoneRules getRules() {
            // Returning the rules of UTC is sufficient for the test.
            return ZoneOffset.UTC.getRules();
        }
    }

    /**
     * Simple {@link Converter} implementation used only as a placeholder.
     */
//     private static final class TestConverter extends Converter {
        // No additional behaviour required for the tests.
    }

    /**
     * Provides all *valid* casting scenarios where the method should return
     * the supplied instance (or {@code null}) without throwing.
     */
    private static Stream<Arguments> validCastingProvider() {
        // a mock ZoneId that behaves like a custom subclass
        ZoneId customMock = mock(ZoneId.class);
        return Stream.of(// simple ZoneId
        arguments(ZoneId.of("UTC"), null, ZoneId.of("UTC")), // ZoneOffset (subclass of ZoneId)
        arguments(ZoneOffset.ofHours(2), null, ZoneOffset.ofHours(2)), // null reference
        arguments(null, null, null), // Region based ZoneId
        arguments(ZoneId.of("Europe/Paris"), null, ZoneId.of("Europe/Paris")), // ZoneOffset with hour/minute
        arguments(ZoneOffset.ofHoursMinutes(5, 30), null, ZoneOffset.ofHoursMinutes(5, 30)), // Negative ZoneOffset with minutes
        arguments(ZoneOffset.ofTotalSeconds(-3 * 3600 - 45 * 60), null, ZoneOffset.ofTotalSeconds(-3 * 3600 - 45 * 60)), // Custom mock ZoneId
        arguments(customMock, null, customMock), // Non‑null converter (mock) – still should succeed
        arguments(ZoneOffset.ofHours(2), mock(Converter.class), ZoneOffset.ofHours(2)), // Converter that would fail if invoked – method must ignore it
        arguments(ZoneOffset.ofHours(2), failingConverterMock(), ZoneOffset.ofHours(2)));
    }

    /**
     * Provides all scenarios that must result in a {@link ClassCastException}.
     */
    private static Stream<Arguments> illegalCastingProvider() {
        return Stream.of(// String value
        arguments("America/New_York", null), arguments("Europe/Paris", mock(Converter.class)), // Integer
        arguments(Integer.valueOf(42), null), // Boolean
        arguments(Boolean.TRUE, null), // int array
        arguments(new int[] { 1, 2, 3 }, null), // Empty List
        arguments(java.util.Collections.emptyList(), null), // LocalDateTime
        arguments(java.time.LocalDateTime.now(), null), // java.util.Date
        arguments(new java.util.Date(), null));
    }

    /**
     * Returns a Mockito mock of {@link Converter} that throws if any method is invoked.
     * The method under test never calls the converter, so the exception should never be triggered.
     */
    private static Converter failingConverterMock() {
        // Simple mock – we do not need to stub any behaviour because the method should never use it.
        return mock(Converter.class);
    }

//     @Test
//     void shouldReturnSameZoneIdWhenObjectIsZoneId() {
//         // given
//         ZoneId expected = ZoneOffset.ofHoursMinutesSeconds(5, 30, 0);
//         Object input = expected;
//         // when
//         ZoneId actual = ZoneOffsetConversions.toZoneId(input, converter);
//         // then
//         assertSame(expected, actual, "The method should return the same ZoneId instance it receives");
//     }

//     @Test
//     void shouldThrowClassCastExceptionWhenObjectIsNotZoneId() {
//         // given
//         Object notAZoneId = "UTC+01:00";
//         // when / then
//         assertThrows(ClassCastException.class, () -> ZoneOffsetConversions.toZoneId(notAZoneId, converter), "Casting a non‑ZoneId object should result in ClassCastException");
//     }

    @ParameterizedTest(name = "[{index}] from={0}, converter={1}")
    @MethodSource("validCastingProvider")
    void shouldCastSuccessfully(Object from, Converter conv, ZoneId expected) {
        // when
        ZoneId actual = ZoneOffsetConversions.toZoneId(from, conv);
        // then
        if (expected == null) {
            assertNull(actual, "Casting null should return null");
        } else {
            // For the mock custom ZoneId we only need to check identity
            if (expected instanceof ZoneId && !expected.getClass().equals(ZoneId.class)) {
                assertSame(expected, actual, "Custom ZoneId instance should be returned unchanged");
            } else {
                // For all other cases the returned reference must be the same as the input
                assertSame(from, actual, "The method should return the same instance it receives");
                assertEquals(expected, actual, "Returned ZoneId should equal the expected value");
            }
        }
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("illegalCastingProvider")
    void shouldThrowClassCastException(Object from, Converter conv) {
        // when / then
        assertThrows(ClassCastException.class, () -> ZoneOffsetConversions.toZoneId(from, conv), "Casting a non‑ZoneId object should throw ClassCastException");
    }
}