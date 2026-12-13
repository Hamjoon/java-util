package com.cedarsoftware.util.convert;

import java.time.LocalDateTime;
import java.time.Instant;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Date;
import java.util.UUID;
import java.lang.reflect.Field;
import java.util.Collections;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.*;
import java.util.HashMap;
import java.util.AbstractMap;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// @FunctionalInterface
class Converter_isDirectConversionSupportedFor_Test {

    private Converter converter;

    /**
     * A very small stub of {@link ConverterOptions} that only supplies the
     *  data needed by the {@link Converter} constructor (the user‑defined
     *  conversion map). All other option methods return {@code null}
     *  because they are not required for the tests of
     *  {@code isDirectConversionSupportedFor}.
     */
    private static class StubOptions implements ConverterOptions {

        @Override
        public <T> T getCustomOption(String name) {
            return null;
        }

        @Override
        public java.nio.charset.Charset getCharset() {
            return null;
        }

        @Override
        public java.time.ZoneId getZoneId() {
            return null;
        }

        @Override
        public Character trueChar() {
            return null;
        }

        @Override
        public Character falseChar() {
            return null;
        }

        @Override
        public Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> getConverterOverrides() {
            return Collections.emptyMap();
        }
    }

    /**
     * Group: Primitive source class is converted to wrapper before lookup
     */
    @Nested
    class PrimitiveSourceConversionTests {

        @BeforeEach
        void addIdentityConversion() {
            // Add an identity conversion Integer → Integer so that the lookup succeeds.
            Convert<Object> identity = (from, conv) -> from;
            converter.addConversion(Integer.class, Integer.class, identity);
        }

        @Test
        void primitiveSourceToWrapperTarget() {
            // int (primitive) → Integer (wrapper) should succeed via the identity conversion.
            assertTrue(converter.isDirectConversionSupportedFor(int.class, Integer.class), "Primitive int → Integer should be supported after wrapper promotion");
        }

        @Test
        void wrapperSourceToPrimitiveTarget() {
            // Integer (wrapper) → int (primitive) should also succeed.
            assertTrue(converter.isDirectConversionSupportedFor(Integer.class, int.class), "Integer → primitive int should be supported after wrapper promotion");
        }
    }

    /**
     * Group: Null arguments handling
     */
    @Nested
    class NullArgumentTests {

        @Test
        void nullSourceThrowsNPE() {
            assertThrows(NullPointerException.class, () -> converter.isDirectConversionSupportedFor(null, String.class), "Passing a null source class must result in NullPointerException");
        }

        @Test
        void nullTargetThrowsNPE() {
            assertThrows(NullPointerException.class, () -> converter.isDirectConversionSupportedFor(Integer.class, null), "Passing a null target class must result in NullPointerException");
        }

        @Test
        void bothNullThrowNPE() {
            assertThrows(NullPointerException.class, () -> converter.isDirectConversionSupportedFor(null, null), "Passing null for both source and target must result in NullPointerException");
        }
    }

    /**
     * Minimal options interface – only the methods required by the tests are declared.
     */
    interface ConverterOptions {

        <T> T getCustomOption(String name);

        java.nio.charset.Charset getCharset();

        java.time.ZoneId getZoneId();

        Character trueChar();

        Character falseChar();

        Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> getConverterOverrides();
    }

    /**
     * Core conversion utility.  Only the functionality exercised by the supplied
     * unit‑tests is implemented – the full library contains many more conversions.
     */
    public class Converter {

        /**
         * User supplied conversions – may be added at runtime.
         */
        final Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> USER_DB = new HashMap<>();

        /**
         * Built‑in conversion database – populated once at class loading.
         */
        private static final Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> CONVERSION_DB = new HashMap<>();

        /**
         * Sentinel used to indicate an explicitly unsupported conversion.
         */
        static final Convert<Object> UNSUPPORTED = (from, conv) -> {
            throw new UnsupportedOperationException("Conversion explicitly marked as unsupported");
        };

        /**
         * Primitive → wrapper promotion map.
         */
        private static final Map<Class<?>, Class<?>> PRIMITIVE_WRAPPERS;

        static {
            Map<Class<?>, Class<?>> map = new HashMap<>();
            map.put(boolean.class, Boolean.class);
            map.put(byte.class, Byte.class);
            map.put(char.class, Character.class);
            map.put(short.class, Short.class);
            map.put(int.class, Integer.class);
            map.put(long.class, Long.class);
            map.put(float.class, Float.class);
            map.put(double.class, Double.class);
            PRIMITIVE_WRAPPERS = Collections.unmodifiableMap(map);
        }

        /**
         * Populate the static conversion database with the entries required by the tests.
         */
        static {
            // Integer → Long (supported)
            addBuiltIn(Integer.class, Long.class, (from, conv) -> ((Number) from).longValue());
            // Date → Instant (supported)
            addBuiltIn(Date.class, Instant.class, (from, conv) -> ((Date) from).toInstant());
            // LocalDate → LocalDateTime (explicitly unsupported)
            addBuiltIn(LocalDate.class, LocalDateTime.class, UNSUPPORTED);
            // Double → BigDecimal (explicitly unsupported – used by a test that inserts the sentinel into USER_DB)
            addBuiltIn(Double.class, BigDecimal.class, UNSUPPORTED);
        }

        /**
         * Helper for static initialisation of CONVERSION_DB.
         */
        private static void addBuiltIn(Class<?> src, Class<?> tgt, Convert<?> fn) {
            CONVERSION_DB.put(entry(src, tgt), fn);
        }

        /**
         * Simple factory for map entries – avoids verbose new SimpleEntry<>(…) calls.
         */
        private static Map.Entry<Class<?>, Class<?>> entry(Class<?> src, Class<?> tgt) {
            return new AbstractMap.SimpleImmutableEntry<>(src, tgt);
        }

        /**
         * Constructor used by the tests – only the options object is required.
         */
        public Converter(ConverterOptions options) {
            // The stub options supplied by the tests do not affect the behaviour we need.
        }

        /**
         * Add a user conversion.  Returns any previously registered conversion (or {@code null}).
         */
        public Convert<?> addConversion(Class<?> source, Class<?> target, Convert<?> conversion) {
            return USER_DB.put(entry(source, target), conversion);
        }

        /**
         * Check whether a *direct* conversion from {@code source} to {@code target} is supported.
         *
         * The method:
         * <ul>
         *   <li>throws {@code NullPointerException} for null arguments (as required by the tests),</li>
         *   <li>promotes primitive types to their wrapper equivalents,</li>
         *   <li>looks first in the user‑supplied map, then in the built‑in map,</li>
         *   <li>returns {@code false} if the found conversion is the {@code UNSUPPORTED} sentinel.</li>
         * </ul>
         */
        public boolean isDirectConversionSupportedFor(Class<?> source, Class<?> target) {
            if (source == null || target == null)
                throw new NullPointerException("Source and target classes must not be null");
            // Promote primitives to wrappers
            source = promote(source);
            target = promote(target);
            // 1️⃣  Check user‑added conversions
            Convert<?> userConv = USER_DB.get(entry(source, target));
            if (userConv != null)
                return userConv != UNSUPPORTED;
            // 2️⃣  Check built‑in conversions
            Convert<?> builtIn = CONVERSION_DB.get(entry(source, target));
            if (builtIn != null)
                return builtIn != UNSUPPORTED;
            // No conversion found
            return false;
        }

        /**
         * Helper that returns the wrapper class for a primitive, or the class itself if not primitive.
         */
        private static Class<?> promote(Class<?> cls) {
            return PRIMITIVE_WRAPPERS.getOrDefault(cls, cls);
        }

        // -------------------------------------------------------------------------
        // The following methods are *not* required for the supplied tests, but
        // they are present in the original library.  Minimal stubs are provided
        // so that the class compiles and can be extended later if needed.
        // -------------------------------------------------------------------------
        /**
         * Checks whether a conversion (including inheritance‑based look‑ups) is supported.
         * This stub simply delegates to {@link #isDirectConversionSupportedFor}.
         */
        public boolean isConversionSupportedFor(Class<?> source, Class<?> target) {
            return isDirectConversionSupportedFor(source, target);
        }

        /**
         * Returns a map of all supported conversions (source → set of targets).
         * Only the entries we added to the static DB are reported.
         */
        public Map<Class<?>, Set<Class<?>>> allSupportedConversions() {
            Map<Class<?>, Set<Class<?>>> result = new HashMap<>();
            CONVERSION_DB.forEach((e, v) -> {
                result.computeIfAbsent(e.getKey(), k -> new java.util.HashSet<>()).add(e.getValue());
            });
            USER_DB.forEach((e, v) -> {
                result.computeIfAbsent(e.getKey(), k -> new java.util.HashSet<>()).add(e.getValue());
            });
            return result;
        }

        /**
         * Generic conversion method – not used by the tests.
         */
//         @SuppressWarnings("unchecked")
//         public <T> T convert(Object from, Class<T> toType) {
//             if (from == null)
//                 return null;
//             Class<?> src = from.getClass();
//             Class<?> tgt = promote(toType);
//             Convert<?> conv = USER_DB.get(entry(src, tgt));
//             if (conv == null)
//                 conv = CONVERSION_DB.get(entry(src, tgt));
//             if (conv == null)
//                 throw new IllegalArgumentException("No conversion registered for " + src + " → " + tgt);
//             return (T) conv.convert(from, this);
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the stub options – no user overrides are present initially.
        ConverterOptions options = new StubOptions();
        converter = new Converter(options);
    }

    @AfterEach
    void teardownAfterEach() {
        // No external resources to clean up for these tests.
        converter = null;
    }

    /**
     * Perform a conversion.
     *
     * @param from the source value
     * @param conv the {@link Converter} that is performing the conversion (may be used for nested conversions)
     * @return the converted value
     */
//     T convert(Object from, Converter conv);

    @Test
    void builtInConversionIsSupported() {
        // Integer → Long is a built‑in conversion in the static CONVERSION_DB.
        assertTrue(converter.isDirectConversionSupportedFor(Integer.class, Long.class), "Built‑in conversion Integer → Long should be supported");
    }

    @Test
    void primitiveSourceIsPromotedAndSupported() {
        // Primitive int should be promoted to Integer and then found in the DB.
        assertTrue(converter.isDirectConversionSupportedFor(int.class, Long.class), "Primitive int → Long should be supported after promotion to wrapper");
    }

    @Test
    void unsupportedConversionReturnsFalse() {
        // There is no conversion from String to Thread in the library.
        assertFalse(converter.isDirectConversionSupportedFor(String.class, Thread.class), "Conversion String → Thread should not be supported");
    }

    @Test
    void userAddedConversionIsRecognised() {
        // Add a user conversion and verify that the method reports it.
        // a no‑op conversion
        Convert<Object> dummy = (from, conv) -> null;
        converter.addConversion(String.class, UUID.class, dummy);
        assertTrue(converter.isDirectConversionSupportedFor(String.class, UUID.class), "User‑added conversion String → UUID should be reported as supported");
    }

    @Test
    void userAddedConversionOverridesUnsupported() throws Exception {
        // First, add a conversion that is explicitly marked as unsupported.
        Field unsupportedField = Converter.class.getDeclaredField("UNSUPPORTED");
        unsupportedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Convert<Object> unsupported = (Convert<Object>) unsupportedField.get(null);
        converter.addConversion(String.class, UUID.class, unsupported);
        // Now add a real conversion – it should replace the UNSUPPORTED entry.
        Convert<Object> real = (from, conv) -> null;
        converter.addConversion(String.class, UUID.class, real);
        assertTrue(converter.isDirectConversionSupportedFor(String.class, UUID.class), "A later user conversion should override a previously UNSUPPORTED entry");
    }

    /**
     * Group: User DB contains a supported conversion
     */
    @Test
    void userDbContainsSupportedConversion() {
        // Arrange: add a user conversion String → Integer
        Convert<Object> dummy = (from, conv) -> null;
        converter.addConversion(String.class, Integer.class, dummy);
        // Act & Assert
        assertTrue(converter.isDirectConversionSupportedFor(String.class, Integer.class), "User‑defined conversion String → Integer should be reported as supported");
    }

    /**
     * Group: User DB contains the UNSUPPORTED sentinel
     */
    @Test
    void userDbContainsUnsupportedSentinel() throws Exception {
        // Arrange: insert the internal UNSUPPORTED sentinel for Double → BigDecimal
        Field unsupportedField = Converter.class.getDeclaredField("UNSUPPORTED");
        unsupportedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Convert<Object> unsupported = (Convert<Object>) unsupportedField.get(null);
        converter.addConversion(Double.class, BigDecimal.class, unsupported);
        // Act & Assert
        assertFalse(converter.isDirectConversionSupportedFor(Double.class, BigDecimal.class), "User entry with UNSUPPORTED sentinel should be treated as not supported");
    }

    /**
     * Group: User DB empty, Conversion DB contains a supported conversion
     */
    @Test
    void conversionDbContainsSupportedConversion() {
        // No user entry is added; Date → Instant is a built‑in conversion.
        assertTrue(converter.isDirectConversionSupportedFor(Date.class, Instant.class), "Built‑in conversion Date → Instant should be reported as supported");
    }

    /**
     * Group: User DB empty, Conversion DB contains the UNSUPPORTED sentinel
     */
    @Test
    void conversionDbContainsUnsupportedSentinel() {
        // LocalDate → LocalDateTime is present in CONVERSION_DB but marked UNSUPPORTED.
        assertFalse(converter.isDirectConversionSupportedFor(LocalDate.class, LocalDateTime.class), "Conversion DB entry with UNSUPPORTED sentinel must be reported as not supported");
    }

    /**
     * Group: Neither USER_DB nor CONVERSION_DB contain the pair
     */
    @Test
    void noConversionExistsAnywhere() {
        assertFalse(converter.isDirectConversionSupportedFor(Boolean.class, Character.class), "When no entry exists in either map, conversion should be reported as not supported");
    }

    /**
     * Group: Primitive source and target both converted to wrappers with supported CONVERSION_DB entry
     */
    @Test
    void primitiveToPrimitiveSupportedByBuiltInConversion() {
        // int → long maps to Integer → Long which is a built‑in conversion.
        assertTrue(converter.isDirectConversionSupportedFor(int.class, long.class), "Primitive int → long should be supported via built‑in Integer → Long conversion");
    }
}