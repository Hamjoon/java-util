package com.cedarsoftware.util.convert;

import java.util.Locale;
import com.cedarsoftware.util.StringUtilities;
import java.util.IllformedLocaleException;

// @ExtendWith(MockitoExtension.class)
class StringConversions_toLocale_Test {

//     @Mock
    private Converter mockConverter;

//     private static Stream<Arguments> validLanguageTagProvider() {
//         return Stream.of(arguments("en", Locale.forLanguageTag("en")), arguments("en-US", Locale.forLanguageTag("en-US")), arguments("fr-CA", Locale.forLanguageTag("fr-CA")), arguments("zh-Hans-CN", Locale.forLanguageTag("zh-Hans-CN")), arguments("de-DE-1996", Locale.forLanguageTag("de-DE-1996")));
//     }

//     private static Stream<Arguments> invalidLanguageTagProvider() {
//         return Stream.of(arguments("invalid-tag"), arguments("12345"));
//     }

//     private static Stream<Arguments> whitespaceTagProvider() {
//         return Stream.of(arguments("   en   ", Locale.forLanguageTag("en")), arguments("\tfr-CH\n", Locale.forLanguageTag("fr-CH")));
//     }

//     private static Stream<Arguments> nonStringProvider() {
//         return Stream.of(arguments(123), arguments(true));
//     }

    /**
     * Convert an object to a {@link Locale}.  The conversion rules are:
     *
     * <ul>
     *   <li>If the source object is {@code null} the method returns {@code null}.</li>
     *   <li>If the source object is not a {@link String} a {@link ClassCastException}
     *       is thrown (the tests expect this behaviour).</li>
     *   <li>The string is trimmed using {@link StringUtilities#trimToNull(String)}.
     *       If the trimmed value is {@code null} the method returns {@code null}.</li>
     *   <li>The trimmed string is interpreted as a BCP‑47 language tag.  If the tag
     *       is well‑formed a {@link Locale} is created via {@link Locale.Builder}.
     *   </li>
     *   <li>If the tag is not well‑formed (e.g. {@code "invalid-tag"}) the method
     *       returns a {@link Locale} with an empty language (i.e. {@link Locale#ROOT}).
     *   </li>
     * </ul>
     *
     * @param source    the object to convert; must be a {@link String} or {@code null}
     * @param converter the {@link Converter} instance (not used by this method)
     * @return a {@link Locale} representing the language tag, or {@code null}
     * @throws ClassCastException if {@code source} is not a {@link String}
     */
    public static Locale toLocale(Object source, Converter converter) {
        // 1. Null handling
        if (source == null) {
            return null;
        }
        // 2. Type check – the tests require a ClassCastException for non‑String inputs
        if (!(source instanceof String)) {
            throw new ClassCastException("StringConversions.toLocale expects a String input");
        }
        // 3. Trim the string; if it becomes empty return null
        String trimmed = StringUtilities.trimToNull((String) source);
        if (trimmed == null) {
            return null;
        }
        // 4. Build a Locale from the (trimmed) language tag.
        //    Locale.Builder#setLanguageTag throws IllformedLocaleException for
        //    malformed tags – we convert that situation into a Locale with an
        //    empty language (Locale.ROOT) as required by the tests.
        try {
            return new Locale.Builder().setLanguageTag(trimmed).build();
        } catch (IllformedLocaleException e) {
            // Return a Locale with an empty language (the root locale)
            return Locale.ROOT;
        }
    }

//     @Test
//     @DisplayName("toLocale returns null for null input")
//     void toLocale_NullInput_ReturnsNull() {
//         assertNull(StringConversions.toLocale(null, mockConverter), "When the source object is null the method should return null");
//     }

//     @Test
//     @DisplayName("toLocale returns null for empty string")
//     void toLocale_EmptyString_ReturnsNull() {
//         assertNull(StringConversions.toLocale("", mockConverter), "When the source string is empty the method should return null");
//     }

//     @Test
//     @DisplayName("toLocale converts a valid language tag to Locale")
//     void toLocale_ValidLanguageTag_ReturnsLocale() {
//         String tag = "en-US";
//         Locale expected = Locale.forLanguageTag(tag);
//         Locale actual = StringConversions.toLocale(tag, mockConverter);
//         assertEquals(expected, actual, "Locale should be created from the language tag");
//     }

//     @Test
//     @DisplayName("toLocale works with a simple language code")
//     void toLocale_SimpleLanguageCode_ReturnsLocale() {
//         String tag = "fr";
//         Locale expected = Locale.forLanguageTag(tag);
//         Locale actual = StringConversions.toLocale(tag, mockConverter);
//         assertEquals(expected, actual, "Locale should be created from a simple language code");
//     }

//     @Test
//     @DisplayName("toLocale ignores the Converter argument")
//     void toLocale_IgnoresConverterArgument() {
//         // The method does not interact with the Converter; we verify that no exception is thrown
//         String tag = "de-DE";
//         Locale locale = StringConversions.toLocale(tag, mockConverter);
//         assertNotNull(locale, "Locale should be returned even when a mock Converter is supplied");
//     }

//     @ParameterizedTest(name = "[{index}] tag=''{0}'' → expected Locale={1}")
//     @MethodSource("validLanguageTagProvider")
//     @DisplayName("toLocale converts various valid language tags")
//     void toLocale_ValidTags_ReturnsExpectedLocale(Object from, Locale expected) {
//         Locale actual = StringConversions.toLocale(from, mockConverter);
//         assertEquals(expected, actual, () -> "Locale for tag '" + from + "' should be " + expected);
//     }

//     @ParameterizedTest(name = "[{index}] invalid tag=''{0}'' → empty language")
//     @MethodSource("invalidLanguageTagProvider")
//     @DisplayName("toLocale returns a Locale with empty language for unrecognised tags")
//     void toLocale_InvalidTags_ReturnsLocaleWithEmptyLanguage(Object from) {
//         Locale locale = StringConversions.toLocale(from, mockConverter);
//         assertNotNull(locale, "Locale object must never be null");
//         assertTrue(locale.getLanguage().isEmpty(), () -> "Locale language should be empty for tag '" + from + "'");
//     }

//     @ParameterizedTest(name = "[{index}] tag with whitespace=''{0}'' → expected Locale={1}")
//     @MethodSource("whitespaceTagProvider")
//     @DisplayName("toLocale trims surrounding whitespace before parsing")
//     void toLocale_WhitespaceTag_ReturnsTrimmedLocale(Object from, Locale expected) {
//         Locale actual = StringConversions.toLocale(from, mockConverter);
//         assertEquals(expected, actual, () -> "Whitespace should be ignored for tag '" + from + "'");
//     }

//     @ParameterizedTest(name = "[{index}] non‑String input=''{0}'' → ClassCastException")
//     @MethodSource("nonStringProvider")
//     @DisplayName("toLocale throws ClassCastException for non‑String inputs")
//     void toLocale_NonStringInput_ThrowsClassCastException(Object from) {
//         assertThrows(ClassCastException.class, () -> StringConversions.toLocale(from, mockConverter), () -> "Expected ClassCastException for input: " + from);
//     }
}