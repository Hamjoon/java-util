package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.ZoneId;
import java.util.TimeZone;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.time.DateTimeException;
import java.util.SimpleTimeZone;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TimeZoneConversions_toZoneId_Test {

    /**
     * Converter required by the method signature – it is not used internally.
     */
    private static Converter converter;

    /**
     * A {@link TimeZone} subclass whose {@code toZoneId()} deliberately throws.
     */
    private static final class ExplodingTimeZone extends SimpleTimeZone {

        ExplodingTimeZone(String id) {
            super(0, id);
        }

        @Override
        public ZoneId toZoneId() {
            throw new IllegalStateException("ExplodingTimeZone exception");
        }
    }

    /**
     * A {@link TimeZone} subclass that returns {@code null} for {@code getID()}.
     */
    private static final class NullIdTimeZone extends SimpleTimeZone {

        NullIdTimeZone(String id) {
            super(0, id);
        }

        @Override
        public String getID() {
            // Force ZoneId.of(null) -> NPE
            return null;
        }
    }

    /* --------------------------------------------------------------------- */
    private static final class ArgumentsHolder {

        // e.g. "TimeZone:UTC" or null
        final String from;

        // may be null – test harness will supply default
        final Converter converter;

        // expected ZoneId ID when success expected
        final String expectedString;

        // expected exception class when failure expected
        final Class<? extends Throwable> expectedException;

        // Success case constructor
        ArgumentsHolder(String from, Converter converter, String expectedString) {
            this.from = from;
            this.converter = converter;
            this.expectedString = expectedString;
            this.expectedException = null;
        }

        // Failure case constructor
        ArgumentsHolder(String from, Converter converter, Class<? extends Throwable> expectedException) {
            this.from = from;
            this.converter = converter;
            this.expectedString = null;
            this.expectedException = expectedException;
        }

        @Override
        public String toString() {
            return "from=" + from + ", converter=" + (converter == null ? "null" : "provided") + (expectedException != null ? ", expects=" + expectedException.getSimpleName() : ", expects ZoneId=" + expectedString);
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class provides a no‑arg constructor for default options.
//         converter = new Converter();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release static resources if any (none here).
        converter = null;
    }

    /**
     * Parses a string like {@code "TimeZone:UTC"} into a concrete {@link TimeZone}.
     */
    private static TimeZone parseTimeZone(String spec) {
        // spec format: Type:Detail
        String[] parts = spec.split(":", 2);
        String type = parts[0];
        String detail = parts.length > 1 ? parts[1] : "";
        switch(type) {
            case "TimeZone":
                return TimeZone.getTimeZone(detail);
            case "SimpleTimeZone":
                // format: rawOffsetMillis:ID
                String[] args = detail.split(":", 2);
                int offset = Integer.parseInt(args[0]);
                String id = args[1];
                return new SimpleTimeZone(offset, id);
            case "ExplodingTimeZone":
                // detail is the ID (ignored)
                return new ExplodingTimeZone(detail);
            case "NullIdTimeZone":
                return new NullIdTimeZone(detail);
            default:
                throw new IllegalArgumentException("Unsupported spec: " + spec);
        }
    }

    /**
     * Returns a mock {@link Converter} that throws on any method invocation.
     */
    private static Converter throwingConverter() {
        // Mockito Answer that throws for every call.
        return Mockito.mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be called");
        });
    }

    /**
     * Valid conversions – standard, offset and short IDs.
     */
    static Stream<ArgumentsHolder> validConversionsProvider() {
        return Stream.of(new ArgumentsHolder("TimeZone:UTC", null, "UTC"), new ArgumentsHolder("TimeZone:America/New_York", Mockito.mock(Converter.class), "America/New_York"), new ArgumentsHolder("TimeZone:GMT+02:00", null, "GMT+02:00"), new ArgumentsHolder("TimeZone:GMT-04:00", Mockito.mock(Converter.class), "GMT-04:00"), new ArgumentsHolder("TimeZone:EST", null, "EST"), new ArgumentsHolder("TimeZone:PST", Mockito.mock(Converter.class), "PST"), new ArgumentsHolder("SimpleTimeZone:3600000:Custom", null, "Custom"));
    }

    /**
     * Null and invalid input handling.
     */
    static Stream<ArgumentsHolder> nullAndInvalidProvider() {
        return Stream.of(new ArgumentsHolder(null, null, NullPointerException.class), new ArgumentsHolder(null, Mockito.mock(Converter.class), NullPointerException.class), new ArgumentsHolder("String:NotATimeZone", null, ClassCastException.class), new ArgumentsHolder("Object:GenericObject", Mockito.mock(Converter.class), ClassCastException.class));
    }

    /**
     * Invalid ZoneId creation – should surface DateTimeException.
     */
    static Stream<ArgumentsHolder> invalidZoneIdProvider() {
        return Stream.of(new ArgumentsHolder("SimpleTimeZone:0:Invalid/ID", null, DateTimeException.class), new ArgumentsHolder("SimpleTimeZone:0:BadOffset", Mockito.mock(Converter.class), DateTimeException.class));
    }

    /**
     * Custom TimeZone that throws from toZoneId – exception must propagate.
     */
    static Stream<ArgumentsHolder> explodingTimeZoneProvider() {
        return Stream.of(new ArgumentsHolder("ExplodingTimeZone:Custom", null, IllegalStateException.class), new ArgumentsHolder("ExplodingTimeZone:Custom", Mockito.mock(Converter.class), IllegalStateException.class));
    }

    /**
     * Null ID in a subclass – should result in NullPointerException.
     */
    static Stream<ArgumentsHolder> nullIdTimeZoneProvider() {
        return Stream.of(new ArgumentsHolder("NullIdTimeZone:NullID", null, NullPointerException.class));
    }

    /**
     * Converter that throws – should not affect toZoneId result.
     */
    static Stream<ArgumentsHolder> converterIgnoranceProvider() {
        return Stream.of(new ArgumentsHolder("TimeZone:UTC", throwingConverter(), "UTC"));
    }

    @Test
    void toZoneId_returnsCorrectZoneId_forUtc() {
        // GIVEN
        TimeZone tz = TimeZone.getTimeZone("UTC");
        // WHEN
        ZoneId result = TimeZoneConversions.toZoneId(tz, converter);
        // THEN
        assertNotNull(result, "Resulting ZoneId should not be null");
        assertEquals("Z", result.getId(), "UTC TimeZone should map to ZoneId 'Z'");
    }

    @Test
    void toZoneId_returnsCorrectZoneId_forCustomRegion() {
        // GIVEN
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        // WHEN
        ZoneId result = TimeZoneConversions.toZoneId(tz, converter);
        // THEN
        assertNotNull(result);
        assertEquals("America/New_York", result.getId(), "The ZoneId should match the original TimeZone ID");
    }

    @Test
    void toZoneId_throwsNullPointerException_whenNullTimeZone() {
        // GIVEN
        Object nullObj = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> TimeZoneConversions.toZoneId(nullObj, converter), "Casting null to TimeZone and invoking toZoneId() should throw NPE");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionsProvider")
    void toZoneId_validConversions(ArgumentsHolder holder) {
        // GIVEN
        TimeZone tz = holder.from != null ? parseTimeZone(holder.from) : null;
        Converter conv = holder.converter != null ? holder.converter : converter;
        // WHEN
        ZoneId result = TimeZoneConversions.toZoneId(tz, conv);
        // THEN
        assertNotNull(result, "Resulting ZoneId must not be null");
        assertEquals(holder.expectedString, result.getId(), "ZoneId ID should match expected value");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nullAndInvalidProvider")
    void toZoneId_nullOrInvalidInputs(ArgumentsHolder holder) {
        // GIVEN
        Object fromObj = null;
        if (holder.from != null) {
            if (holder.from.startsWith("String:")) {
                fromObj = holder.from.substring("String:".length());
            } else if (holder.from.startsWith("Object:")) {
                fromObj = new Object();
            } else {
                fromObj = parseTimeZone(holder.from);
            }
        }
        Converter conv = holder.converter != null ? holder.converter : converter;
        // WHEN / THEN
        assertThrows(holder.expectedException, () -> TimeZoneConversions.toZoneId(fromObj, conv));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidZoneIdProvider")
    void toZoneId_invalidZoneIdThrows(ArgumentsHolder holder) {
        // GIVEN
        TimeZone tz = parseTimeZone(holder.from);
        Converter conv = holder.converter != null ? holder.converter : converter;
        // WHEN / THEN
        assertThrows(holder.expectedException, () -> TimeZoneConversions.toZoneId(tz, conv));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("explodingTimeZoneProvider")
    void toZoneId_explodingTimeZonePropagates(ArgumentsHolder holder) {
        // GIVEN
        TimeZone tz = parseTimeZone(holder.from);
        Converter conv = holder.converter != null ? holder.converter : converter;
        // WHEN / THEN
        assertThrows(holder.expectedException, () -> TimeZoneConversions.toZoneId(tz, conv));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nullIdTimeZoneProvider")
    void toZoneId_nullIdInSubclassThrowsNPE(ArgumentsHolder holder) {
        // GIVEN
        TimeZone tz = parseTimeZone(holder.from);
        Converter conv = holder.converter != null ? holder.converter : converter;
        // WHEN / THEN
        assertThrows(holder.expectedException, () -> TimeZoneConversions.toZoneId(tz, conv));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("converterIgnoranceProvider")
    void toZoneId_ignoresThrowingConverter(ArgumentsHolder holder) {
        // GIVEN
        TimeZone tz = parseTimeZone(holder.from);
        // this one throws on any call
        Converter badConverter = holder.converter;
        // WHEN
        ZoneId result = TimeZoneConversions.toZoneId(tz, badConverter);
        // THEN
        assertNotNull(result);
        assertEquals(holder.expectedString, result.getId(), "Even with a throwing Converter, conversion should succeed");
    }
}