package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Locale;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringConversions_toLocale_Test {

    /**
     * The Converter is not used by {@code StringConversions.toLocale}, but we provide a mock
     *  to satisfy the method signature.
     */
    @Mock
    Converter mockConverter;

    private static Stream<Arguments> provideValidLocaleInputs() {
        return Stream.of(// language‑only tag
        Arguments.of("fr", new Locale("fr")), // unknown/invalid tag – Locale keeps the language part
        Arguments.of("xyz-123", new Locale("xyz")), // whitespace only – Locale.forLanguageTag returns ROOT
        Arguments.of("  ", Locale.ROOT), // lower‑case region – case‑insensitive
        Arguments.of("en-us", Locale.forLanguageTag("en-us")), // script + region
        Arguments.of("zh-Hant-TW", new Locale.Builder().setLanguage("zh").setRegion("TW").setScript("Hant").build()), // variant
        Arguments.of("en-GB-oed", new Locale.Builder().setLanguage("en").setRegion("GB").setVariant("oed").build()), // standard language‑country
        Arguments.of("fr-CA", Locale.forLanguageTag("fr-CA")), // underscore separator – treated as whole language part
        Arguments.of("de_DE", new Locale("de_DE")));
    }

    private static Stream<Arguments> provideInvalidNonStringInputs() {
        return Stream.of(// Integer
        Arguments.of(12345), // StringBuilder
        Arguments.of(new StringBuilder("en-US")), // Boolean
        Arguments.of(true), // Arbitrary Object
        Arguments.of(new Object()), // Double
        Arguments.of(3.1415), // char[]
        Arguments.of(new char[] { 'e', 'n', '-', 'U', 'S' }));
    }

    @Test
    @DisplayName("toLocale returns Locale for a valid language tag")
    void toLocale_validTag_returnsLocale() {
        // given
        String languageTag = "en-US";
        // when
        Locale result = StringConversions.toLocale(languageTag, mockConverter);
        // then
        assertNotNull(result, "Resulting Locale should not be null for a valid tag");
        assertEquals("en", result.getLanguage(), "Language should be 'en'");
        assertEquals("US", result.getCountry(), "Country should be 'US'");
    }

    @Test
    @DisplayName("toLocale returns null for empty string")
    void toLocale_emptyString_returnsNull() {
        // given
        String empty = "";
        // when
        Locale result = StringConversions.toLocale(empty, mockConverter);
        // then
        assertNull(result, "Result should be null when the input string is empty");
    }

    @Test
    @DisplayName("toLocale returns null for null input")
    void toLocale_nullInput_returnsNull() {
        // given
        Object nullObj = null;
        // when
        Locale result = StringConversions.toLocale(nullObj, mockConverter);
        // then
        assertNull(result, "Result should be null when the input object is null");
    }

    @ParameterizedTest(name = "[{index}] from=''{0}'' → expected Locale ''{1}''")
    @MethodSource("provideValidLocaleInputs")
    @DisplayName("toLocale converts various language tags to expected Locale")
    void toLocale_variousValidInputs(Object from, Locale expected) {
        Locale result = StringConversions.toLocale(from, mockConverter);
        assertNotNull(result, "Result should not be null for input: " + from);
        assertEquals(expected.getLanguage(), result.getLanguage(), "Language mismatch");
        assertEquals(expected.getCountry(), result.getCountry(), "Country mismatch");
        // script and variant are optional – compare only when they are present
        if (!expected.getScript().isEmpty()) {
            assertEquals(expected.getScript(), result.getScript(), "Script mismatch");
        }
        if (!expected.getVariant().isEmpty()) {
            assertEquals(expected.getVariant(), result.getVariant(), "Variant mismatch");
        }
    }

    @ParameterizedTest(name = "[{index}] from={0} should throw ClassCastException")
    @MethodSource("provideInvalidNonStringInputs")
    @DisplayName("toLocale throws ClassCastException for non‑String inputs")
    void toLocale_nonStringInputs_throwClassCastException(Object from) {
        assertThrows(ClassCastException.class, () -> StringConversions.toLocale(from, mockConverter), "Expected ClassCastException for input: " + from);
    }
}
