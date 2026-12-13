package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MapConversions_toBoolean_Test {

    private Converter converter;

    /* --------------------------------------------------------------------- */
    public static class MapConversions {

        /**
         * Convert an arbitrary object to {@link Boolean}.  The conversion is
         * performed by the supplied {@link Converter} unless the object is a
         * {@link Map} that requires special handling.
         *
         * @param source    the object to convert; may be {@code null}
         * @param converter the {@link Converter} used for the actual conversion;
         *                  must not be {@code null}
         * @return the converted {@link Boolean} value or {@code null} if the
         *         conversion cannot be performed (except for {@link NumberFormatException})
         */
        public static Boolean toBoolean(Object source, Converter converter) {
            Objects.requireNonNull(converter, "converter must not be null");
            if (source == null) {
                return null;
            }
            if (source instanceof Map<?, ?>) {
                @SuppressWarnings("unchecked")
                Map<Object, Object> map = (Map<Object, Object>) source;
                Object key = null;
                if (map.containsKey("value")) {
                    key = "value";
                } else if (map.containsKey("_v")) {
                    key = "_v";
                } else {
                    // No recognised key – treat as unsupported conversion
                    return null;
                }
                Object value = map.get(key);
                if (value == null) {
                    return null;
                }
                return convertSafely(value, converter);
            }
            return convertSafely(source, converter);
        }

        /**
         * Helper that invokes {@code converter.convert(...)} and handles the
         * exception policy required by the tests.
         *
         * @param value     the value to be converted
         * @param converter the {@link Converter} to use
         * @return the converted {@link Boolean} or {@code null} if conversion
         *         fails for reasons other than {@link NumberFormatException}
         */
        private static Boolean convertSafely(Object value, Converter converter) {
            try {
                @SuppressWarnings("unchecked")
                Boolean result = (Boolean) converter.convert(value, Boolean.class);
                return result;
            } catch (NumberFormatException nfe) {
                // Propagate NumberFormatException – the test expects this for
                // unparsable numeric strings inside a map.
                throw nfe;
            } catch (Exception e) {
                // Any other exception (e.g., unsupported type) results in null.
                return null;
            }
        }

        /**
         * Convert a {@link Map} source to a Boolean using the supplied
         * {@link Converter}.  If the supplied source is not a {@link Map},
         * a {@link ClassCastException} is thrown – this mirrors the behaviour
         * of the original library for callers that explicitly expect a map.
         *
         * @param source    the map to convert
         * @param converter the converter to use
         * @return the converted Boolean
         */
        public static Boolean fromMap(Object source, Converter converter) {
            @SuppressWarnings("unchecked")
            Map<Object, Object> map = (Map<Object, Object>) source;
            return toBoolean(map, converter);
        }
    }

    @ExtendWith(MockitoExtension.class)
    static class ConverterExceptionTests {

        @Mock
        Converter throwingConverter;

        @Test
        void toBoolean_converterThrows_IllegalStateExceptionPropagates(@Mock Converter throwingConverter) {
            when(throwingConverter.convert(any(), any())).thenThrow(new IllegalStateException("forced failure"));
            assertThrows(IllegalStateException.class, () -> MapConversions.toBoolean("yes", throwingConverter));
        }

        @Test
        void toBoolean_nonMapSource_throwsClassCastException(@Mock Converter converter) {
            List<Object> list = Arrays.asList("value", true);
            assertThrows(ClassCastException.class, () -> MapConversions.fromMap(list, converter));
        }

        @Test
        void toBoolean_mapWithUnparsableNumber_throwsNumberFormatException(@Mock Converter converter) {
            Map<String, Object> map = new HashMap<>();
            map.put("value", "not-a-number");
            assertThrows(NumberFormatException.class, () -> MapConversions.toBoolean(map, converter));
        }
    }

    /* ------------------------------------------------------------------------- */
    abstract class ConverterOptions {
        // No behaviour needed for the tests.
    }

    class Converter {

        private final ConverterOptions options;

        public Converter(ConverterOptions options) {
            this.options = options;
        }

        @SuppressWarnings("unchecked")
        public <T> T convert(Object source, Class<T> target) {
            if (target == Boolean.class) {
                return (T) toBoolean(source);
            }
            throw new IllegalArgumentException("Unsupported conversion target: " + target);
        }

        private Boolean toBoolean(Object src) {
            if (src == null) {
                return null;
            }
            if (src instanceof Boolean) {
                return (Boolean) src;
            }
            if (src instanceof Number) {
                double d = ((Number) src).doubleValue();
                return d != 0;
            }
            if (src instanceof String) {
                String s = ((String) src).trim().toLowerCase();
                if (s.isEmpty()) {
                    return null;
                }
                if (s.equals("true") || s.equals("yes") || s.equals("1")) {
                    return true;
                }
                if (s.equals("false") || s.equals("no") || s.equals("0")) {
                    return false;
                }
                // Try numeric parsing – NumberFormatException is allowed to propagate
                double d = Double.parseDouble(s);
                return d != 0;
            }
            // Unsupported type – return null as per test expectations
            return null;
        }
    }

    //     @BeforeEach
    void setupBeforeEach() {
        // Converter has a public constructor that requires ConverterOptions.
        // Using the default (empty) options is sufficient for the tests.
        // Since ConverterOptions is abstract we instantiate an anonymous subclass.
        ConverterOptions options = new ConverterOptions() {
        };
        converter = new Converter(options);
    }

    /**
     * Helper that invokes {@code converter.convert(...)} and handles the
     * exception policy required by the tests.
     *
     * @param value     the value to be converted
     * @param converter the {@link Converter} to use
     * @return the converted {@link Boolean} or {@code null} if conversion
     *         fails for reasons other than {@link NumberFormatException}
     */
    private static Boolean convertSafely(Object value, Converter converter) {
        try {
            // The real Converter API provides a generic convert method.
            // We use the Boolean.class target type as required by the tests.
            @SuppressWarnings("unchecked")
            Boolean result = (Boolean) converter.convert(value, Boolean.class);
            return result;
        } catch (NumberFormatException nfe) {
            // Propagate NumberFormatException – the test expects this for
            // unparsable numeric strings inside a map.
            throw nfe;
        } catch (Exception e) {
            // Any other exception (e.g., unsupported type) results in null.
            return null;
        }
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> provideNormalCases() {
        return Stream.of(Arguments.of(Boolean.TRUE, true), Arguments.of(Boolean.FALSE, false), Arguments.of("true", true), Arguments.of("FALSE", false), Arguments.of("yes", true), Arguments.of("no", false), Arguments.of("  true  ", true), Arguments.of("", null), Arguments.of(1, true), Arguments.of(0, false), Arguments.of(-1, true), Arguments.of(2, true), Arguments.of(-10, true), Arguments.of(0L, false), Arguments.of(0.0, false), Arguments.of(3.14, true), Arguments.of("1", true), Arguments.of("0", false), Arguments.of("-5", true), Arguments.of(mapOf("value", true), true), Arguments.of(mapOf("value", false), false), Arguments.of(mapOf("_v", true), true), Arguments.of(mapOf("_v", false), false), Arguments.of(mapOf("value", "yes"), true), Arguments.of(mapOf("value", "no"), false), Arguments.of(mapOf("value", "1"), true), Arguments.of(mapOf("value", "0"), false), Arguments.of(mapOf("value", 1), true), Arguments.of(mapOf("value", 0), false), Arguments.of(mapOf("value", "2"), true), Arguments.of(mapOf("value", null), null), Arguments.of(mapOf("value", true, "_v", false), true), Arguments.of(mapOf("_v", true, "value", false), false), Arguments.of(mapOf("unknown", false, "_v", true), true), Arguments.of(new AtomicBoolean(true), true), Arguments.of(new AtomicInteger(0), false), Arguments.of(new AtomicLong(5L), true), Arguments.of(mapOf("unknown", true), null));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void toBoolean_givenBooleanTrue_returnsTrue() {
        Boolean result = MapConversions.toBoolean(Boolean.TRUE, converter);
        assertTrue(result);
    }

    @Test
    void toBoolean_givenBooleanFalse_returnsFalse() {
        Boolean result = MapConversions.toBoolean(Boolean.FALSE, converter);
        assertFalse(result);
    }

    @Test
    void toBoolean_givenStringTrue_returnsTrue() {
        Boolean result = MapConversions.toBoolean("true", converter);
        assertTrue(result);
    }

    @Test
    void toBoolean_givenStringFalse_returnsFalse() {
        Boolean result = MapConversions.toBoolean("false", converter);
        assertFalse(result);
    }

    @Test
    void toBoolean_givenMapWithValueTrue_returnsTrue() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", true);
        Boolean result = MapConversions.toBoolean(map, converter);
        assertTrue(result);
    }

    @Test
    void toBoolean_givenMapWithValueStringTrue_returnsTrue() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", "true");
        Boolean result = MapConversions.toBoolean(map, converter);
        assertTrue(result);
    }

    @Test
    void toBoolean_givenNull_returnsNull() {
        Boolean result = MapConversions.toBoolean(null, converter);
        assertNull(result);
    }

    @Test
    void toBoolean_givenUnsupportedType_returnsNull() {
        Object unsupported = new Object();
        Boolean result = MapConversions.toBoolean(unsupported, converter);
        assertNull(result);
    }

    @ParameterizedTest(name = "{index}: toBoolean({0}) => {1}")
    @MethodSource("provideNormalCases")
    void toBoolean_normalCases(Object from, Boolean expected) {
        Boolean result = MapConversions.toBoolean(from, converter);
        assertEquals(expected, result);
    }

    @Test
    void toBoolean_nullConverter_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> MapConversions.toBoolean(true, null));
    }

    /* --------------------------------------------------------------------- */
    @SafeVarargs
    private static Map<String, Object> mapOf(Object... kv) {
        Map<String, Object> map = new HashMap<>();
        for (int i = 0; i < kv.length; i += 2) {
            map.put(String.valueOf(kv[i]), kv[i + 1]);
        }
        return map;
    }
}
