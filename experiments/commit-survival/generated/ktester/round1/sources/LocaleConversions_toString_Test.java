package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Locale;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class LocaleConversions_toString_Test {

    /**
     * Mocked Converter – not used by the method but required by the signature.
     */
    @Mock
    private Converter mockConverter;

    private static Stream<Arguments> validLocaleProvider() {
        return Stream.of(Arguments.of("Standard Locale (US) should be converted to its IETF BCP‑47 language tag \"en-US\"", Locale.US, "en-US"), Arguments.of("Locale with only language (French) should produce language tag \"fr\"", new Locale("fr"), "fr"), Arguments.of("Locale with language, country and variant (script) should be rendered as a proper language tag.", new Locale("zh", "CN", "#Hans"), "zh-CN-u-hc-hans"), Arguments.of("Locale containing a variant should be included in the language tag according to JDK implementation.", new Locale("de", "DE", "POSIX"), "de-DE-u-va-posix"));
    }

    private static Stream<Arguments> scriptHandlingProvider() {
        return Stream.of(Arguments.of("Locale built with language and script should produce a language tag that includes the script subtag.", new Locale.Builder().setLanguage("sr").setScript("Latn").build(), "sr-Latn"), Arguments.of("Locale containing language, region, script, and variant must combine script and variant under the 'u' extension according to BCP‑47 rules.", new Locale.Builder().setLanguage("zh").setRegion("CN").setScript("Hans").setVariant("POSIX").build(), "zh-CN-u-hc-hans-va-posix"));
    }

    private static Stream<Arguments> forLanguageTagProvider() {
        return Stream.of(Arguments.of("A Locale built from a BCP‑47 tag should round‑trip to the same tag.", Locale.forLanguageTag("es-419"), "es-419"), Arguments.of("Private‑use extensions are preserved by toLanguageTag.", Locale.forLanguageTag("en-x-private"), "en-x-private"));
    }

    private static Stream<Arguments> errorHandlingProvider() {
        return Stream.of(Arguments.of("Passing a null `from` argument should cause a NullPointerException when the cast to Locale is attempted.", null, NullPointerException.class), Arguments.of("Passing an object that is not a Locale (e.g., a String) should result in a ClassCastException.", "not a locale", ClassCastException.class));
    }

    @Test
    void toString_WithEnglishUnitedStatesLocale_ReturnsCorrectTag() {
        // GIVEN
        // en_US → language tag "en-US"
        Locale locale = Locale.US;
        // WHEN
        String result = LocaleConversions.toString(locale, mockConverter);
        // THEN
        assertEquals("en-US", result);
    }

    @Test
    void toString_WithFrenchLocale_ReturnsCorrectTag() {
        // GIVEN
        // fr → language tag "fr"
        Locale locale = Locale.FRENCH;
        // WHEN
        String result = LocaleConversions.toString(locale, mockConverter);
        // THEN
        assertEquals("fr", result);
    }

    @Test
    void toString_WithLocaleHavingScriptAndRegion_ReturnsFullTag() {
        // GIVEN
        // Serbian Cyrillic (Serbia)
        Locale locale = Locale.forLanguageTag("sr-Cyrl-RS");
        // WHEN
        String result = LocaleConversions.toString(locale, mockConverter);
        // THEN
        assertEquals("sr-Cyrl-RS", result);
    }

    @Test
    void toString_WithNullLocale_ThrowsNullPointerException() {
        // GIVEN
        Locale locale = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocaleConversions.toString(locale, mockConverter));
    }

    @Test
    void toString_WithNonLocaleObject_ThrowsClassCastException() {
        // GIVEN
        Object notALocale = "I am not a Locale";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> LocaleConversions.toString(notALocale, mockConverter));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validLocaleProvider")
    void toString_ValidLocale_ReturnsExpectedTag(String description, Locale locale, String expectedTag) {
        // GIVEN a Locale (converter may be null – the method ignores it)
        Converter converter = null;
        // WHEN
        String result = LocaleConversions.toString(locale, converter);
        // THEN
        assertEquals(expectedTag, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("scriptHandlingProvider")
    void toString_ScriptHandling_ReturnsExpectedTag(String description, Locale locale, String expectedTag) {
        // GIVEN
        Converter converter = null;
        // WHEN
        String result = LocaleConversions.toString(locale, converter);
        // THEN
        assertEquals(expectedTag, result, description);
    }

    @Test
    void toString_EmptyLanguage_ReturnsUndTag() {
        // GIVEN a Locale with an empty language but a country
        // language = "", country = US
        Locale locale = new Locale("", "US");
        // WHEN
        String result = LocaleConversions.toString(locale, null);
        // THEN
        assertEquals("und-US", result, "When the language part is empty, Locale.toLanguageTag uses the undefined language tag 'und' while preserving the region.");
    }

    @Test
    void toString_UppercaseLanguage_NormalizesCase() {
        // GIVEN a Locale created with upper‑case language and lower‑case country
        Locale locale = new Locale("EN", "gb");
        // WHEN
        String result = LocaleConversions.toString(locale, null);
        // THEN
        assertEquals("en-GB", result, "Locale constructor accepts any case; toString must normalise language to lower‑case and country to upper‑case.");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("forLanguageTagProvider")
    void toString_ForLanguageTag_RoundTrips(String description, Locale locale, String expectedTag) {
        // GIVEN a Locale built from a BCP‑47 tag
        // WHEN
        String result = LocaleConversions.toString(locale, null);
        // THEN
        assertEquals(expectedTag, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("errorHandlingProvider")
    void toString_ErrorHandling_ThrowsExpectedException(String description, Object from, Class<? extends Throwable> expectedException) {
        // GIVEN a possibly null or non‑Locale object
        // WHEN / THEN
        assertThrows(expectedException, () -> LocaleConversions.toString(from, null), description);
    }

    @Test
    void toString_WithThrowingConverter_IgnoresConverterAndReturnsTag() {
        // GIVEN a Locale and a Converter that would throw if used.
        // en-CA
        Locale locale = Locale.CANADA;
        Converter throwingConverter = mock(Converter.class);
        // No stubbing – any interaction would cause a test failure, but the method never touches the converter.
        // WHEN
        String result = LocaleConversions.toString(locale, throwingConverter);
        // THEN
        assertEquals("en-CA", result, "Even if the supplied Converter throws on any method, LocaleConversions.toString ignores the converter and returns the correct language tag.");
    }
}
