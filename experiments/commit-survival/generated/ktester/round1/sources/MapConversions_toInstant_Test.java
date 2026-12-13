package com.cedarsoftware.util.convert;

import java.time.Instant;
import java.util.Map;

// @ExtendWith(MockitoExtension.class)
class MapConversions_toInstant_Test {

//     @Mock
    private Converter // mock supplied by MockitoExtension
    converter;

    /**
     * Key used for the seconds component of an Instant.
     */
    public static final String SECONDS = "seconds";

    /**
     * Key used for the nanos component of an Instant.
     */
    public static final String NANOS = "nanos";

    /**
     * Optional key used by the original library – not needed for the tests.
     */
    public static final String OPTIONAL = "optional";

    /**
     * Minimal contract used by the tests. The real library provides a richer implementation;
     * for the purposes of the unit‑tests only the {@code convert} method is required.
     */
    interface Converter {

        /**
         * Convert {@code source} to the requested {@code targetClass}. In the test suite the
         * {@code targetClass} is always {@code long.class}.
         *
         * @param source      the value to convert
         * @param targetClass the desired target type (only {@code long.class} is supported)
         * @param <T>         the target type
         * @return the converted value
         */
        <T> T convert(Object source, Class<T> targetClass);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset interactions after each test to keep them independent.
//         reset(converter);
    }

//     private static Stream<Arguments> secondsAndNanosProvider() {
//         return Stream.of(Arguments.of(1609459200L, 500_000_000L), Arguments.of(1622505600L, 0L));
//     }

    // ------------------------------------------------------------------------
    public static Object fromMap(Map<String, Object> map, Converter converter) {
        // Not used by the tests – throw the same exception the original method
        // would throw when the map does not contain a recognised key set.
        throw new IllegalArgumentException("To convert from Map to 'Instant' the map must include: [seconds, nanos (optional)], [value], or [_v] as keys with associated values.");
    }

    /**
     * Convert an arbitrary {@code source} object to an {@link Instant} using the supplied
     * {@link Converter}.  The method recognises three map‑based patterns:
     * <ul>
     *   <li>A map containing {@code "seconds"} (required) and optionally {@code "nanos"}.</li>
     *   <li>A map containing {@code "epochMillis"} – used as a fallback when {@code seconds}
     *       is absent or {@code null}.</li>
     *   <li>Any other map pattern results in an {@link IllegalArgumentException}.</li>
     * </ul>
     *
     * @param source    the object to convert; must be a {@link Map}
     * @param converter a {@link Converter} capable of converting map values to {@code long}
     * @return an {@link Instant} representing the supplied epoch data
     * @throws NullPointerException      if {@code source} is {@code null} or a required
     *                                   conversion returns {@code null}
     * @throws IllegalArgumentException  if the map does not contain a recognised key set
     * @throws ClassCastException        if {@code source} is not a {@link Map}
     */
    @SuppressWarnings("unchecked")
    public static Instant toInstant(Object source, Converter converter) {
        if (source == null)
            throw new NullPointerException("source is null");
        if (!(source instanceof Map))
            throw new ClassCastException("source is not a Map");
        Map<String, Object> map = (Map<String, Object>) source;
        // 1) Primary path – seconds (+ optional nanos)
        if (map.containsKey(SECONDS)) {
            Object secondsObj = map.get(SECONDS);
            // If the key exists but the value is null we treat it as “missing” and fall back.
            if (secondsObj != null) {
                Long seconds = converter.convert(secondsObj, long.class);
                if (seconds == null)
                    throw new NullPointerException("Converted seconds is null");
                Object nanosObj = map.get(NANOS);
                Long nanos = (nanosObj != null) ? converter.convert(nanosObj, long.class) : 0L;
                if (nanos == null)
                    throw new NullPointerException("Converted nanos is null");
                return Instant.ofEpochSecond(seconds, nanos);
            }
        }
        // 2) Fallback – epochMillis (used when seconds missing or null)
        if (map.containsKey("epochMillis")) {
            Object epochMillisObj = map.get("epochMillis");
            Long epochMillis = converter.convert(epochMillisObj, long.class);
            if (epochMillis == null)
                throw new NullPointerException("Converted epochMillis is null");
            return Instant.ofEpochMilli(epochMillis);
        }
        // 3) No recognised keys – mimic the behaviour of the original library.
        throw new IllegalArgumentException("To convert from Map to 'Instant' the map must include: [seconds, nanos (optional)], [value], or [_v] as keys with associated values.");
    }
}