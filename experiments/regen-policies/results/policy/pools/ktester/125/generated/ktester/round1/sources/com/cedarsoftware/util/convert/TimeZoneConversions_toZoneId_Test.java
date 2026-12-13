package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.jupiter.api.*;
import java.time.ZoneId;
import java.util.TimeZone;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests for {@link TimeZoneConversions#toZoneId(Object, Converter)}.
 */
@ExtendWith(MockitoExtension.class)
class TimeZoneConversions_toZoneId_Test {

    /**
     * The Converter instance required by the method signature.
     * It is not used by {@code TimeZoneConversions.toZoneId}, but a real instance
     * (or a mock) must be supplied.
     */
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a real Converter with default options – this keeps the test
        // independent from any internal static state of Converter.
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test.
        converter = null;
    }

    /**
     * Supplies the valid {@link TimeZone}/{@link ZoneId} pairs.
     */
    private static Stream<Arguments> validTimeZoneProvider() {
        return Stream.of(
                Arguments.of(TimeZone.getTimeZone("UTC"), ZoneId.of("UTC")),
                Arguments.of(TimeZone.getTimeZone("GMT+02:00"), ZoneId.of("GMT+02:00")),
                Arguments.of(TimeZone.getTimeZone("America/New_York"), ZoneId.of("America/New_York"))
        );
    }

    /**
     * Supplies objects that are not instances of {@link TimeZone}.
     */
    private static Stream<Arguments> invalidFromProvider() {
        return Stream.of(
                Arguments.of("not a TimeZone"),
                Arguments.of(12345)
        );
    }

    @Test
    void toZoneId_WithValidTimeZone_ReturnsCorrespondingZoneId() {
        // given
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        // when
        ZoneId result = TimeZoneConversions.toZoneId(tz, converter);
        // then
        assertEquals(ZoneId.of("America/New_York"), result,
                "The ZoneId returned should match the ZoneId of the supplied TimeZone");
    }

    @Test
    void toZoneId_WithUtcTimeZone_ReturnsUtcZoneId() {
        // given
        TimeZone tz = TimeZone.getTimeZone("UTC");
        // when
        ZoneId result = TimeZoneConversions.toZoneId(tz, converter);
        // then
        assertEquals(ZoneId.of("UTC"), result,
                "UTC TimeZone should be converted to the UTC ZoneId");
    }

    @Test
    void toZoneId_WithNonTimeZoneObject_ThrowsClassCastException() {
        // given
        Object notATimeZone = "not a time zone";
        // when / then
        assertThrows(ClassCastException.class,
                () -> TimeZoneConversions.toZoneId(notATimeZone, converter),
                "Passing a non‑TimeZone object should result in a ClassCastException");
    }

    @Test
    void toZoneId_WithNullObject_ThrowsNullPointerException() {
        // given
        Object nullObj = null;
        // when / then
        assertThrows(NullPointerException.class,
                () -> TimeZoneConversions.toZoneId(nullObj, converter),
                "Passing null as the source object should result in a NullPointerException");
    }

    /**
     * Parameterised test that checks conversion of several well‑known
     * {@link TimeZone} instances to their corresponding {@link ZoneId}.
     *
     * The {@code converter} argument is deliberately passed as {@code null}
     * because the implementation does not use it.
     */
    @ParameterizedTest(name = "{index}: from={0} => expected={1}")
    @MethodSource("validTimeZoneProvider")
    void toZoneId_validTimeZone(TimeZone from, ZoneId expected) {
        // when
        ZoneId result = TimeZoneConversions.toZoneId(from, null);
        // then
        assertEquals(expected, result,
                () -> "Expected ZoneId " + expected + " but got " + result);
    }

    /**
     * Verifies that a {@code null} source argument results in a
     * {@link NullPointerException}.  The method attempts to cast the
     * argument to {@link TimeZone} and then call {@code toZoneId()}, which
     * triggers the NPE.
     */
    @Test
    void toZoneId_nullFrom_throwsNullPointerException() {
        // given
        Object nullFrom = null;
        // when / then
        assertThrows(NullPointerException.class,
                () -> TimeZoneConversions.toZoneId(nullFrom, null),
                "Passing null as the source object should throw NullPointerException");
    }

    /**
     * Parameterised test that ensures a {@link ClassCastException} is thrown
     * when the supplied {@code from} argument cannot be cast to {@link TimeZone}.
     */
    @ParameterizedTest(name = "{index}: from={0}")
    @MethodSource("invalidFromProvider")
    void toZoneId_invalidFromType_throwsClassCastException(Object from) {
        // when / then
        assertThrows(ClassCastException.class,
                () -> TimeZoneConversions.toZoneId(from, null),
                () -> "Expected ClassCastException for input: " + from);
    }
}