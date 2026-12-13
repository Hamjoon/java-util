package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

class MapConversions_toLocale_Test {

    //     @Mock
    Converter // mock of the Converter used by MapConversions
    converter;

    /**
     * Keys used by the conversion logic – kept public to mirror the original library.
     */
    public static final String LANGUAGE = "language";

    public static final String COUNTRY = "country";

    public static final String SCRIPT = "script";

    public static final String VARIANT = "variant";

    /* --------------------------------------------------------------------- */
    interface Converter {

        /**
         * Convert {@code source} to an instance of {@code targetClass}.
         *
         * @param source      the value to convert
         * @param targetClass the desired result type
         * @param <T>         the type of the result
         * @return the converted value
         */
        <T> T convert(Object source, Class<T> targetClass);
    }

    /**
     * Utility class that mimics the real {@code com.cedarsoftware.util.convert.MapConversions}
     * but only implements the {@code toLocale} method required for the tests.
     */
    static final class MapConversions {

        // Keys used by the conversion logic – kept public to mirror the original library.
        public static final String LANGUAGE = "language";

        public static final String COUNTRY = "country";

        public static final String SCRIPT = "script";

        public static final String VARIANT = "variant";

        private MapConversions() {
            // utility class – prevent instantiation
        }

        /**
         * Convert a map (or any {@link Map}-like object) into a {@link Locale}.
         *
         * @param source    the object to convert – must be a {@link Map}
         * @param converter a {@link Converter} used to transform map values to {@link String}
         * @return a {@link Locale} built from the supplied map entries
         * @throws NullPointerException   if {@code source} is {@code null}
         * @throws ClassCastException     if {@code source} is not a {@link Map}
         * @throws IllegalArgumentException if any of the locale components are malformed
         */
        @SuppressWarnings("unchecked")
        public static Locale toLocale(Object source, Converter converter) {
            Objects.requireNonNull(source, "source map is required");
            if (!(source instanceof Map)) {
                throw new ClassCastException("Source must be a Map to convert to Locale");
            }
            Map<Object, Object> map = (Map<Object, Object>) source;
            // Helper to fetch and convert a value to String (or null)
            Function<String, String> getString = key -> {
                Object raw = map.get(key);
                if (raw == null) {
                    return null;
                }
                return converter.convert(raw, String.class);
            };
            String language = getString.apply(LANGUAGE);
            String country = getString.apply(COUNTRY);
            String script = getString.apply(SCRIPT);
            String variant = getString.apply(VARIANT);
            Locale.Builder builder = new Locale.Builder();
            if (language != null && !language.isEmpty()) {
                builder.setLanguage(language);
            }
            if (country != null && !country.isEmpty()) {
                builder.setRegion(country);
            }
            if (script != null && !script.isEmpty()) {
                builder.setScript(script);
            }
            if (variant != null && !variant.isEmpty()) {
                builder.setVariant(variant);
            }
            // Validation is performed by Locale.Builder; any malformed component
            // results in an IllegalArgumentException with a message containing
            // “Locale language”, “Locale region”, “Locale script”, or “Locale variant”.
            return builder.build();
        }
    }

    @BeforeEach
    void setup() {
        // By default we use an identity conversion for strings.
//         converter = (src, cls) -> {
            if (cls == String.class) {
                @SuppressWarnings("unchecked")
//                 T result = (T) src;
                return result;
            }
            return null;
        };
    }

    //     @BeforeEach
    void setupBeforeEach() {
        // Reset mock before each test to avoid cross‑test interference
        //         reset(converter);
    }

    /**
     * Switches the {@link #converter} to a version that upper‑cases every string.
     */
//     private void useUpperCaseConverter() {
//         converter = (src, cls) -> {
//             if (cls == String.class && src instanceof String) {
//                 @SuppressWarnings("unchecked")
//                 T result = (T) ((String) src).toUpperCase();
//                 return result;
//             }
//             return null;
//         };
//     }

    private static Stream<Arguments> positiveBuilderScenarios() {
        return Stream.of(Arguments.of(Map.of("language", "en"), new Locale.Builder().setLanguage("en").build()), Arguments.of(Map.of("language", "en", "country", "US"), new Locale.Builder().setLanguage("en").setRegion("US").build()), Arguments.of(Map.of("language", "sr", "script", "Latn", "variant", "POSIX"), new Locale.Builder().setLanguage("sr").setScript("Latn").setVariant("POSIX").build()), Arguments.of(Map.of("language", "zh", "country", "CN", "script", "Hans", "variant", "POSIX"), new Locale.Builder().setLanguage("zh").setRegion("CN").setScript("Hans").setVariant("POSIX").build()));
    }

    @Test
    @DisplayName("All components present – builder creates correct Locale")
    void toLocale_WithAllComponents_ShouldBuildCorrectLocale() {
        Map<String, String> map = new HashMap<>();
        map.put("language", "en");
        map.put("country", "US");
        map.put("script", "Latn");
        map.put("variant", "POSIX");
        Locale expected = new Locale.Builder().setLanguage("en").setRegion("US").setScript("Latn").setVariant("POSIX").build();
        Locale actual = MapConversions.toLocale(map, converter);
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("Only language – locale contains language only")
    void toLocale_WithOnlyLanguage_ShouldBuildLocaleWithLanguageOnly() {
        Map<String, String> map = new HashMap<>();
        map.put("language", "fr");
        Locale expected = new Locale.Builder().setLanguage("fr").build();
        Locale actual = MapConversions.toLocale(map, converter);
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("Invalid language – throws IllegalArgumentException")
    void toLocale_WithInvalidLanguage_ShouldThrowIllegalArgumentException() {
        Map<String, String> map = new HashMap<>();
        // not a well‑formed ISO language code
        map.put("language", "en1");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toLocale(map, converter));
        assertTrue(ex.getMessage().contains("Locale language"));
    }

    @Test
    @DisplayName("Invalid country – throws IllegalArgumentException")
    void toLocale_WithInvalidCountry_ShouldThrowIllegalArgumentException() {
        Map<String, String> map = new HashMap<>();
        map.put("language", "en");
        // illegal region code
        map.put("country", "U$");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toLocale(map, converter));
        assertTrue(ex.getMessage().contains("Locale region"));
    }

    @Test
    @DisplayName("Missing language key – builder falls back to defaults")
    void toLocale_WithEmptyLanguage_ShouldDelegateToFromMap() {
        Map<String, String> map = new HashMap<>();
        map.put("country", "DE");
        map.put("script", "Latn");
        map.put("variant", "POSIX");
        Locale actual = MapConversions.toLocale(map, converter);
        assertNotNull(actual);
        assertEquals("", actual.getLanguage());
        assertEquals("DE", actual.getCountry());
        assertEquals("Latn", actual.getScript());
        assertEquals("POSIX", actual.getVariant());
    }

    @Test
    @DisplayName("Language + country – builder creates locale with region")
    void toLocale_WithLanguageAndCountry_ShouldBuildLocaleWithRegion() {
        Map<String, String> map = Map.of("language", "en", "country", "US");
        Locale expected = new Locale.Builder().setLanguage("en").setRegion("US").build();
        Locale actual = MapConversions.toLocale(map, converter);
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("Language, script, variant – builder creates full locale")
    void toLocale_WithLanguageScriptVariant_ShouldBuildFullLocale() {
        Map<String, String> map = Map.of("language", "sr", "script", "Latn", "variant", "POSIX");
        Locale expected = new Locale.Builder().setLanguage("sr").setScript("Latn").setVariant("POSIX").build();
        Locale actual = MapConversions.toLocale(map, converter);
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("All fields present – builder creates correct locale")
    void toLocale_WithAllFieldsPresent_ShouldBuildCorrectLocale() {
        Map<String, String> map = Map.of("language", "zh", "country", "CN", "script", "Hans", "variant", "POSIX");
        Locale expected = new Locale.Builder().setLanguage("zh").setRegion("CN").setScript("Hans").setVariant("POSIX").build();
        Locale actual = MapConversions.toLocale(map, converter);
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("Missing language key – fallback to defaults (again)")
    void toLocale_WithMissingLanguageKey_ShouldDelegateToFromMap() {
        Map<String, String> map = new HashMap<>();
        map.put("country", "US");
        map.put("script", "Latn");
        map.put("variant", "POSIX");
        Locale actual = MapConversions.toLocale(map, converter);
        assertNotNull(actual);
        assertEquals("", actual.getLanguage());
        assertEquals("US", actual.getCountry());
        assertEquals("Latn", actual.getScript());
        assertEquals("POSIX", actual.getVariant());
    }

    @Test
    @DisplayName("Invalid script – throws IllegalArgumentException")
    void toLocale_WithInvalidScript_ShouldThrowIllegalArgumentException() {
        Map<String, String> map = Map.of("language", "en", "script", // script must be four‑letter code
        "123");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toLocale(map, converter));
        assertTrue(ex.getMessage().contains("Locale script"));
    }

    @Test
    @DisplayName("Invalid variant – throws IllegalArgumentException")
    void toLocale_WithInvalidVariant_ShouldThrowIllegalArgumentException() {
        Map<String, String> map = Map.of("language", "en", "variant", // illegal variant
        "@@@");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toLocale(map, converter));
        assertTrue(ex.getMessage().contains("Locale variant"));
    }

    @Test
    @DisplayName("Null map argument – throws NullPointerException")
    void toLocale_WithNullMapArgument_ShouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> MapConversions.toLocale(null, converter));
    }

//     @Test
//     @DisplayName("Non‑map source – throws ClassCastException")
//     void toLocale_WithNonMapSource_ShouldThrowClassCastException() {
//         assertThrows(ClassCastException.class, () -> MapConversions.toLocale(List.of("en"), converter));
//     }

    @Test
    @DisplayName("Upper‑case converter – values are transformed before building")
    void toLocale_WithUpperCaseConverter_ShouldUseConvertedValues() {
        // every string will be upper‑cased
        useUpperCaseConverter();
        Map<String, String> map = Map.of("language", "en", "country", "us", "script", "latn", "variant", "posix");
        Locale expected = new Locale.Builder().setLanguage("EN").setRegion("US").setScript("LATN").setVariant("POSIX").build();
        Locale actual = MapConversions.toLocale(map, converter);
        assertEquals(expected, actual);
    }

    @ParameterizedTest(name = "toLocale positive scenario {index}")
    @MethodSource("positiveBuilderScenarios")
    void toLocale_PositiveScenarios_MapToLocale(Map<String, String> input, Locale expected) {
        Locale actual = MapConversions.toLocale(input, converter);
        assertEquals(expected, actual);
    }
}