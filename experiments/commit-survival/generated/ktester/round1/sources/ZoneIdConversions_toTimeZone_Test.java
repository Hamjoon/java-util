package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.ZoneId;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.DateTimeException;
import java.util.Date;
import java.util.stream.Stream;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class ZoneIdConversions_toTimeZone_Test {

    @Mock
    private Converter // not used by the method but required by signature
    mockConverter;

    private static Stream<Arguments> validZoneIdProvider() {
        return Stream.of(Arguments.of(ZoneId.of("UTC"), "UTC"), Arguments.of(ZoneId.of("America/New_York"), "America/New_York"), Arguments.of(ZoneId.of("Europe/Paris"), "Europe/Paris"));
    }

    private static Stream<Arguments> offsetZoneIdProvider() {
        return Stream.of(Arguments.of(ZoneId.of("+02:00"), "+02:00"), Arguments.of(ZoneId.of("-05:00"), "-05:00"));
    }

    private static Stream<Arguments> etcGmtProvider() {
        return Stream.of(Arguments.of(ZoneId.of("Etc/GMT+5"), "Etc/GMT+5"), Arguments.of(ZoneId.of("Etc/GMT-3"), "Etc/GMT-3"));
    }

    private static Stream<Arguments> nonNullConverterProvider() {
        return Stream.of(Arguments.of(ZoneId.of("America/Los_Angeles"), "America/Los_Angeles"), Arguments.of(ZoneId.of("GMT"), "GMT"));
    }

    private static Stream<Arguments> dstAwareProvider() {
        return Stream.of(Arguments.of(ZoneId.of("Europe/London"), "Europe/London"), Arguments.of(ZoneId.of("Australia/Sydney"), "Australia/Sydney"));
    }

    private static Stream<Arguments> edgeCaseProvider() {
        return Stream.of(Arguments.of(ZoneId.of("GMT0"), "GMT0"), Arguments.of(ZoneId.of("UTC"), "UTC"));
    }

    private static Stream<Arguments> invalidInputProvider() {
        return Stream.of(// null source
        Arguments.of(null, NullPointerException.class), // wrong type – String
        Arguments.of("not-a-zone-id", ClassCastException.class), // wrong type – Date
        Arguments.of(new Date(), ClassCastException.class));
    }

    private static Stream<Arguments> invalidSupplierProvider() {
        return Stream.of(Arguments.of((java.util.function.Supplier<ZoneId>) () -> ZoneId.of("Z"), DateTimeException.class));
    }

    @Test
    void toTimeZone_WithValidZoneId_ReturnsCorrespondingTimeZone() {
        // given
        ZoneId zoneId = ZoneId.of("America/New_York");
        // when
        TimeZone result = ZoneIdConversions.toTimeZone(zoneId, mockConverter);
        // then
        assertNotNull(result, "Resulting TimeZone should not be null");
        assertEquals("America/New_York", result.getID(), "TimeZone ID should match the original ZoneId");
    }

    @Test
    void toTimeZone_WithNullFrom_ThrowsNullPointerException() {
        // given
        Object nullFrom = null;
        // when / then
        assertThrows(NullPointerException.class, () -> ZoneIdConversions.toTimeZone(nullFrom, mockConverter), "Passing null as the source object should throw NPE");
    }

    @ParameterizedTest(name = "[{index}] ZoneId {0} → TimeZone ID \"{1}\"")
    @MethodSource("validZoneIdProvider")
    void toTimeZone_ValidZoneId_ReturnsCorrespondingTimeZone(ZoneId from, String expectedId) {
        // when
        TimeZone tz = ZoneIdConversions.toTimeZone(from, null);
        // then
        assertNotNull(tz, "Resulting TimeZone must not be null");
        assertEquals(expectedId, tz.getID(), "TimeZone ID should match the original ZoneId");
    }

    @ParameterizedTest(name = "[{index}] Offset ZoneId {0} → TimeZone ID \"{1}\"")
    @MethodSource("offsetZoneIdProvider")
    void toTimeZone_OffsetZoneId_ReturnsCorrespondingTimeZone(ZoneId from, String expectedId) {
        TimeZone tz = ZoneIdConversions.toTimeZone(from, null);
        assertNotNull(tz);
        assertEquals(expectedId, tz.getID());
    }

    @ParameterizedTest(name = "[{index}] Etc/GMT ZoneId {0} → TimeZone ID \"{1}\"")
    @MethodSource("etcGmtProvider")
    void toTimeZone_EtcGmtZoneId_ReturnsCorrespondingTimeZone(ZoneId from, String expectedId) {
        TimeZone tz = ZoneIdConversions.toTimeZone(from, null);
        assertNotNull(tz);
        assertEquals(expectedId, tz.getID());
    }

    @ParameterizedTest(name = "[{index}] Non‑null Converter with ZoneId {0}")
    @MethodSource("nonNullConverterProvider")
    void toTimeZone_WithNonNullConverter_ReturnsCorrespondingTimeZone(ZoneId from, String expectedId) {
        // Create a mock ConverterOptions because the real class is abstract
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        Converter nonNullConverter = new Converter(mockOptions);
        TimeZone tz = ZoneIdConversions.toTimeZone(from, nonNullConverter);
        assertNotNull(tz);
        assertEquals(expectedId, tz.getID());
    }

    @ParameterizedTest(name = "[{index}] DST‑aware ZoneId {0} → TimeZone ID \"{1}\"")
    @MethodSource("dstAwareProvider")
    void toTimeZone_DstAwareZoneId_ReturnsCorrespondingTimeZone(ZoneId from, String expectedId) {
        TimeZone tz = ZoneIdConversions.toTimeZone(from, null);
        assertNotNull(tz);
        assertEquals(expectedId, tz.getID());
    }

    @ParameterizedTest(name = "[{index}] Edge‑case ZoneId {0} → TimeZone ID \"{1}\"")
    @MethodSource("edgeCaseProvider")
    void toTimeZone_EdgeCaseZoneId_ReturnsCorrespondingTimeZone(ZoneId from, String expectedId) {
        TimeZone tz = ZoneIdConversions.toTimeZone(from, null);
        assertNotNull(tz);
        assertEquals(expectedId, tz.getID());
    }

    @ParameterizedTest(name = "[{index}] Invalid input {0} → throws {1}")
    @MethodSource("invalidInputProvider")
    void toTimeZone_InvalidInput_ThrowsExpectedException(Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> ZoneIdConversions.toTimeZone(from, null), () -> "Expected " + expectedException.getSimpleName() + " for input: " + from);
    }

    /**
     * Helper test that unwraps a {@code Supplier<ZoneId>} used in the
     * {@code invalidInputProvider} for the "Z" case.  JUnit cannot directly
     * pass a lambda that throws, so we treat the supplier as the {@code from}
     * argument and invoke it inside the test.
     */
    @ParameterizedTest(name = "[{index}] Invalid supplier input throws {1}")
    @MethodSource("invalidSupplierProvider")
    void toTimeZone_InvalidSupplierInput_ThrowsExpectedException(java.util.function.Supplier<ZoneId> supplier, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> {
            // This line throws for "Z"
            ZoneId zone = supplier.get();
            ZoneIdConversions.toTimeZone(zone, null);
        });
    }
}
