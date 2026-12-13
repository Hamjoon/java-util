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
import java.time.ZoneOffset;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringConversions_toZoneId_Test {

    @Mock
    private Converter // Converter is not used by toZoneId but required by the signature
    mockConverter;

    /**
     * Supplies the arguments for {@link #toZoneId_inputValidation(Object, Object, String)}.
     *
     * <p>Each {@code Arguments} entry contains:
     * <ul>
     *   <li>the {@code from} value passed to the method,</li>
     *   <li>the expected result (either {@code null}, a {@code ZoneId}/{@code ZoneOffset},
     *       or an exception class), and</li>
     *   <li>a short description for readability.</li>
     * </ul>
     */
    private static Stream<Arguments> inputValidationProvider() {
        return Stream.of(// Empty string → null
        Arguments.of("", null, "Empty string should be treated as empty and return null"), // Null input → null (StringUtilities.isEmpty treats null as empty)
        Arguments.of(null, null, "Null input should be treated as empty and return null"), // Valid IANA zone ID
        Arguments.of("America/New_York", ZoneId.of("America/New_York"), "Valid IANA zone ID should be parsed directly by ZoneId.of"), // Legacy ID recognised by java.util.TimeZone (e.g., EST → -05:00)
        Arguments.of("EST", ZoneOffset.ofHours(-5), "Legacy ID 'EST' falls back to TimeZone and yields ZoneOffset -05:00"), // Unknown ID that TimeZone resolves to GMT → IllegalArgumentException
        Arguments.of("THIS_IS_NOT_A_ZONE", IllegalArgumentException.class, "Invalid zone string that resolves to GMT should trigger IllegalArgumentException"));
    }

    /**
     * Supplies non‑String inputs that should cause a {@code ClassCastException}.
     */
    private static Stream<Arguments> typeCastingExceptionProvider() {
        return Stream.of(Arguments.of(123, "Passing an Integer should cause ClassCastException"), Arguments.of(new java.util.HashMap<String, Boolean>() {

            {
                put("customObject", true);
            }
        }, "Passing a generic Object (Map) should cause ClassCastException"));
    }

    @Test
    void toZoneId_returnsNullWhenStringIsEmpty() {
        // given
        String empty = "";
        // when
        ZoneId result = StringConversions.toZoneId(empty, mockConverter);
        // then
        assertNull(result, "Empty string should result in null ZoneId");
    }

    @Test
    void toZoneId_returnsZoneIdForValidId() {
        // given
        String zone = "America/New_York";
        // when
        ZoneId result = StringConversions.toZoneId(zone, mockConverter);
        // then
        assertNotNull(result);
        assertEquals(ZoneId.of(zone), result);
    }

    @Test
    void toZoneId_fallsBackToTimeZoneWhenZoneIdNotRecognized() {
        // given
        // "GMT+2" is not a standard ZoneId but TimeZone can interpret it
        String tzId = "GMT+2";
        // when
        ZoneId result = StringConversions.toZoneId(tzId, mockConverter);
        // then
        assertNotNull(result);
        // TimeZone.getTimeZone("GMT+2") normalises the ID to "GMT+02:00"
        ZoneId expected = TimeZone.getTimeZone(tzId).toZoneId();
        assertEquals(expected, result);
    }

    @Test
    void toZoneId_throwsWhenTimeZoneIsGmtAndIdIsUnknown() {
        // given
        String unknown = "THIS_IS_NOT_A_ZONE";
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toZoneId(unknown, mockConverter));
        assertTrue(ex.getMessage().contains("Unknown time-zone ID"));
    }

    /**
     * Parameterized test covering the various input scenarios described in the
     * JSON test group “StringConversions.toZoneId - Input Validation and Branch Coverage”.
     *
     * The third argument is a short description used as the test name.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("inputValidationProvider")
    void toZoneId_inputValidation(Object from, Object expected, String description) {
        if (expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) expected)) {
            // Expected an exception to be thrown
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
            Throwable thrown = assertThrows(exClass, () -> StringConversions.toZoneId(from, mockConverter), description);
            // For IllegalArgumentException we also verify the message contains the expected text
            if (exClass == IllegalArgumentException.class) {
                assertTrue(thrown.getMessage().contains("Unknown time-zone ID"), "Exception message should mention unknown time-zone ID");
            }
        } else {
            // Expected a normal return value (null or a ZoneId/ZoneOffset)
            ZoneId result = StringConversions.toZoneId(from, mockConverter);
            if (expected == null) {
                assertNull(result, description);
            } else {
                assertEquals(expected, result, description);
            }
        }
    }

    /**
     * Parameterized test for inputs that are not {@code String} instances.
     * The method casts the input to {@code String} without checking, so a
     * {@code ClassCastException} is expected.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("typeCastingExceptionProvider")
    void toZoneId_typeCastingException(Object from, String description) {
        assertThrows(ClassCastException.class, () -> StringConversions.toZoneId(from, mockConverter), description);
    }
}
