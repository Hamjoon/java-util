package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Duration;
import java.time.format.DateTimeParseException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringConversions_toDuration_Test {

    @Mock
    private Converter // Converter is not used by toDuration, but we provide a mock
    mockConverter;

    private AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations for each test
        mocks = MockitoAnnotations.openMocks(this);
        // Ensure the mock has no prior interactions
        clearInvocations(mockConverter);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Verify that the Converter mock was never interacted with by the method under test
        verifyNoInteractions(mockConverter);
        // Close the Mockito open mocks
        mocks.close();
    }

    private static Stream<Arguments> provideValidIsoDurations() {
        return Stream.of(// PT20.345S -> 20.345 seconds (20 seconds + 345,000,000 nanos)
        Arguments.of("PT20.345S", Duration.ofSeconds(20, 345_000_000)), // PT15M -> 15 minutes
        Arguments.of("PT15M", Duration.ofMinutes(15)), // P2D -> 2 days
        Arguments.of("P2D", Duration.ofDays(2)), // -PT6H -> -6 hours
        Arguments.of("-PT6H", Duration.ofHours(-6)));
    }

    private static Stream<Arguments> provideInvalidFormatDurations() {
        return Stream.of(Arguments.of("not-a-duration"), // incomplete ISO‑8601 duration
        Arguments.of("P"));
    }

    private static Stream<Arguments> provideNonStringInputs() {
        return Stream.of(// Integer
        Arguments.of(12345), // Boolean
        Arguments.of(true));
    }

    private static Stream<Arguments> provideComplexIsoDurations() {
        return Stream.of(// P2W -> 2 weeks = 14 days
        Arguments.of("P2W", Duration.ofDays(14)), // P1DT2H3M4.567S -> 1 day, 2h, 3m, 4.567s
        Arguments.of("P1DT2H3M4.567S", Duration.ofDays(1).plusHours(2).plusMinutes(3).plusSeconds(4).plusNanos(567_000_000)), // -PT0S -> normalized to zero
        Arguments.of("-PT0S", Duration.ZERO), // PT2147483647S -> max int seconds
        Arguments.of("PT2147483647S", Duration.ofSeconds(2_147_483_647)));
    }

    private static Stream<Arguments> provideEdgeCaseDurations() {
        return Stream.of(// empty string
        Arguments.of(""), // leading/trailing whitespace
        Arguments.of(" PT10S "), // fractional minutes not supported
        Arguments.of("PT1.5M"), // years/months not supported by Duration.parse
        Arguments.of("P1Y2M"));
    }

    @Test
    void toDuration_ValidIsoString_ReturnsCorrectDuration() {
        // given
        // 15 minutes and 30 seconds
        String iso = "PT15M30S";
        Duration expected = Duration.ofMinutes(15).plusSeconds(30);
        // when
        Duration actual = StringConversions.toDuration(iso, mockConverter);
        // then
        assertEquals(expected, actual, "Duration should be parsed correctly from ISO‑8601 string");
    }

    @Test
    void toDuration_InvalidString_ThrowsIllegalArgumentException() {
        // given
        String bad = "not-a-duration";
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toDuration(bad, mockConverter), "Parsing an invalid duration string should throw IllegalArgumentException");
        // The cause should be a DateTimeParseException
        assertTrue(ex.getCause() instanceof DateTimeParseException, "Cause of the exception should be DateTimeParseException");
        assertTrue(ex.getMessage().contains(bad), "Exception message should contain the original input");
    }

    @Test
    void toDuration_NonStringInput_ThrowsIllegalArgumentException() {
        // given
        Integer notAString = 12345;
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toDuration(notAString, mockConverter), "Passing a non‑String should result in IllegalArgumentException");
        // The cause should be a ClassCastException
        assertTrue(ex.getCause() instanceof ClassCastException, "Cause should be ClassCastException when input is not a String");
    }

    @Test
    void toDuration_NullInput_ThrowsIllegalArgumentException() {
        // given
        Object nullObj = null;
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toDuration(nullObj, mockConverter), "Null input should result in IllegalArgumentException");
        // The cause should be a NullPointerException from Duration.parse
        assertTrue(ex.getCause() instanceof NullPointerException, "Cause should be NullPointerException when parsing null");
    }

    @ParameterizedTest(name = "[{index}] invalid format {0}")
    @MethodSource("provideInvalidFormatDurations")
    void toDuration_InvalidFormat_ThrowsIllegalArgumentException(String input) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toDuration(input, mockConverter), "Parsing an invalid duration string should throw IllegalArgumentException");
        // The cause must be a DateTimeParseException
        assertTrue(ex.getCause() instanceof DateTimeParseException, "Cause should be DateTimeParseException for input: " + input);
        // Message must contain the original input
        assertTrue(ex.getMessage().contains(input), "Exception message should contain the original input");
    }

    @ParameterizedTest(name = "[{index}] complex ISO‑8601 {0}")
    @MethodSource("provideComplexIsoDurations")
    void toDuration_ComplexIsoString_ReturnsCorrectDuration(String input, Duration expected) {
        Duration actual = StringConversions.toDuration(input, mockConverter);
        assertEquals(expected, actual, () -> "Complex ISO‑8601 duration \"" + input + "\" parsed incorrectly");
    }

    @ParameterizedTest(name = "[{index}] edge case {0}")
    @MethodSource("provideEdgeCaseDurations")
    void toDuration_EdgeCase_ThrowsIllegalArgumentException(String input) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toDuration(input, mockConverter), "Edge case input should result in IllegalArgumentException");
        assertTrue(ex.getCause() instanceof DateTimeParseException, "Cause should be DateTimeParseException for edge case input: \"" + input + "\"");
    }

    @Test
    void toDuration_NonStringCharSequence_ThrowsIllegalArgumentException() {
        // StringBuilder is a CharSequence but not a java.lang.String
        StringBuilder sb = new StringBuilder("PT5S");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toDuration(sb, mockConverter), "CharSequence that is not a String should cause ClassCastException wrapped in IllegalArgumentException");
        assertTrue(ex.getCause() instanceof ClassCastException, "Cause should be ClassCastException for CharSequence input");
    }

    @Test
    void toDuration_WithNonNullConverter_IgnoresConverter() {
        String iso = "PT5S";
        Duration expected = Duration.ofSeconds(5);
        Duration actual = StringConversions.toDuration(iso, mockConverter);
        assertEquals(expected, actual, "Method should ignore the Converter argument");
    }

    @Test
    void toDuration_OverflowBeyondLongMax_ThrowsIllegalArgumentException() {
        // This value exceeds Long.MAX_VALUE seconds and therefore cannot be represented
        String overflow = "PT9223372036854775808S";
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toDuration(overflow, mockConverter), "Overflowing duration should result in IllegalArgumentException");
        // Duration.parse throws DateTimeParseException for overflow
        assertTrue(ex.getCause() instanceof DateTimeParseException, "Cause should be DateTimeParseException for overflow input");
    }

    @Test
    void toDuration_ValidIsoString_ReturnsCorrectDuration_Original() {
        // given
        // 15 minutes and 30 seconds
        String iso = "PT15M30S";
        Duration expected = Duration.ofMinutes(15).plusSeconds(30);
        // when
        Duration actual = StringConversions.toDuration(iso, mockConverter);
        // then
        assertEquals(expected, actual, "Duration should be parsed correctly from ISO‑8601 string");
    }

    @Test
    void toDuration_InvalidString_ThrowsIllegalArgumentException_Original() {
        // given
        String bad = "not-a-duration";
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toDuration(bad, mockConverter), "Parsing an invalid duration string should throw IllegalArgumentException");
        // The cause should be a DateTimeParseException
        assertTrue(ex.getCause() instanceof DateTimeParseException, "Cause of the exception should be DateTimeParseException");
        assertTrue(ex.getMessage().contains(bad), "Exception message should contain the original input");
    }
}
