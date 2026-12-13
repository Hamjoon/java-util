package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.time.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toInstant_Test {

    /**
     * The Converter is not used by the method under test, but we provide a mock to satisfy the signature.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Dummy {@link Converter} implementation used for the test case where a non‑null
     * converter is supplied.  The real {@code Converter} API is irrelevant for the
     * {@code toInstant} method, so an empty anonymous subclass is sufficient.
     */
//     private static final class DummyConverter extends Converter {
        // No behaviour needed – the method under test ignores the converter.
    }

    private static Stream<Arguments> provideValidConversions() {
        return Stream.of(// Standard UTC ZonedDateTime
        Arguments.of(ZonedDateTime.parse("2023-01-01T12:34:56Z"), Instant.parse("2023-01-01T12:34:56Z"), "Standard UTC ZonedDateTime should be converted to the identical Instant."), // +02:00 offset – should be normalised to UTC (subtract two hours)
        Arguments.of(ZonedDateTime.of(2023, 6, 15, 10, 0, 0, 0, ZoneId.of("+02:00")), Instant.parse("2023-06-15T08:00:00Z"), "ZonedDateTime with a +02:00 offset should be normalised to UTC."), // America/New_York during DST (UTC‑4)
        Arguments.of(ZonedDateTime.of(2023, 7, 1, 12, 0, 0, 0, ZoneId.of("America/New_York")), Instant.parse("2023-07-01T16:00:00Z"), "During daylight‑saving time New York is UTC‑4; the Instant should reflect the UTC time."), // Epoch
        Arguments.of(ZonedDateTime.parse("1970-01-01T00:00:00Z"), Instant.EPOCH, "The epoch ZonedDateTime must map to Instant.EPOCH."), // Maximum representable Instant
        Arguments.of(ZonedDateTime.ofInstant(Instant.MAX, ZoneId.of("UTC")), Instant.MAX, "Maximum representable Instant should be returned unchanged."), // Minimum representable Instant
        Arguments.of(ZonedDateTime.ofInstant(Instant.MIN, ZoneId.of("UTC")), Instant.MIN, "The minimum representable Instant should be returned unchanged."), // One second before epoch
        Arguments.of(ZonedDateTime.ofInstant(Instant.ofEpochSecond(-1), ZoneId.of("UTC")), Instant.ofEpochSecond(-1), "A ZonedDateTime representing one second before the epoch should map to the corresponding negative‑epoch Instant."), // Nanosecond precision
        Arguments.of(ZonedDateTime.of(2023, 12, 31, 23, 59, 59, 999_999_999, ZoneId.of("UTC")), Instant.parse("2023-12-31T23:59:59.999999999Z"), "ZonedDateTime with nanosecond precision should preserve the nanoseconds in the resulting Instant."), // DST gap in Europe/Paris (2023‑03‑26 02:30 does not exist; Java resolves to the earlier offset)
        Arguments.of(ZonedDateTime.of(2023, 3, 26, 2, 30, 0, 0, ZoneId.of("Europe/Paris")), Instant.parse("2023-03-26T01:30:00Z"), "Europe/Paris switches to DST on 2023‑03‑26 at 02:00 local time (+01:00→+02:00). The method must correctly handle the gap."), // Non‑standard zone identifier (GMT+05:30)
        Arguments.of(ZonedDateTime.ofInstant(Instant.parse("2000-02-29T12:00:00Z"), ZoneId.of("GMT+05:30")), Instant.parse("2000-02-29T12:00:00Z"), "A non‑standard zone identifier should still result in the original Instant when converted back."), // Non‑null dummy Converter – method should ignore it
        Arguments.of(ZonedDateTime.of(2024, 2, 29, 0, 0, 0, 0, ZoneId.of("UTC")), Instant.parse("2024-02-29T00:00:00Z"), "Even when a non‑null Converter instance is supplied, the method ignores it and returns the correct Instant."));
    }

    @Test
    void toInstant_givenZonedDateTime_returnsCorrespondingInstant() {
        // GIVEN
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 17, 12, 30, 45, 123_456_789, ZoneId.of("America/New_York"));
        Instant expected = zdt.toInstant();
        // WHEN
        Instant actual = ZonedDateTimeConversions.toInstant(zdt, mockConverter);
        // THEN
        assertEquals(expected, actual, "The Instant returned should match the ZonedDateTime's instant");
    }

    @Test
    void toInstant_givenNullObject_throwsNullPointerException() {
        // GIVEN
        Object nullObject = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toInstant(nullObject, mockConverter), "Calling toInstant with a null source should throw NPE because the method casts to ZonedDateTime and invokes toInstant()");
    }

    /**
     * Parameterised test that covers all *valid* conversion scenarios described in the JSON spec.
     * Each argument consists of:
     *   - the source {@code ZonedDateTime} (or {@code null} for the converter argument)
     *   - the expected {@link Instant}
     *   - a textual description (used only for readability in the test name)
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("provideValidConversions")
    void toInstant_validConversions(ZonedDateTime from, Instant expected, String description) {
        // WHEN
        Instant actual = ZonedDateTimeConversions.toInstant(from, mockConverter);
        // THEN
        assertEquals(expected, actual, description);
    }

    @Test
    void toInstant_nullSource_throwsNullPointerException() {
        // GIVEN
        Object nullObject = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toInstant(nullObject, mockConverter), "Passing a null source object should result in NullPointerException.");
    }

    @Test
    void toInstant_nonZonedDateTime_throwsClassCastException() {
        // GIVEN
        LocalDateTime notZdt = LocalDateTime.of(2023, 1, 1, 12, 0);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> ZonedDateTimeConversions.toInstant(notZdt, mockConverter), "Providing an object that is not a ZonedDateTime must cause a ClassCastException.");
    }

    @Test
    void toInstant_zonedDateTimeWithNullZone_throwsNullPointerException() throws Exception {
        // This test creates a valid ZonedDateTime and then uses reflection to null‑out its internal zone field.
        // The subsequent call to toInstant() should throw NullPointerException when the method tries to
        // access the zone to compute the instant.
        // GIVEN
        ZonedDateTime valid = ZonedDateTime.of(2023, 1, 1, 12, 0, 0, 0, ZoneId.of("UTC"));
        // Use reflection to set the private final field "zone" to null
        Field zoneField = ZonedDateTime.class.getDeclaredField("zone");
        zoneField.setAccessible(true);
        zoneField.set(valid, null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toInstant(valid, mockConverter), "A ZonedDateTime with a null ZoneId should cause NullPointerException when toInstant() is invoked.");
    }

    @Test
    void toInstant_withDummyConverter_ignoresConverter() {
        // GIVEN
        ZonedDateTime zdt = ZonedDateTime.of(2024, 2, 29, 0, 0, 0, 0, ZoneId.of("UTC"));
        Instant expected = Instant.parse("2024-02-29T00:00:00Z");
        // Use the already‑mocked (but non‑null) converter to prove the method ignores it.
        Converter dummy = mockConverter;
        // WHEN
        Instant actual = ZonedDateTimeConversions.toInstant(zdt, dummy);
        // THEN
        assertEquals(expected, actual, "Method should ignore the supplied non‑null Converter and return the correct Instant.");
    }
}