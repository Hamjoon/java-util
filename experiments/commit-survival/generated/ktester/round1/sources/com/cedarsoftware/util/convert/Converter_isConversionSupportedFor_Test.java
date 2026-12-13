package com.cedarsoftware.util.convert;

import java.util.AbstractMap;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

// @ExtendWith(MockitoExtension.class)
class Converter_isConversionSupportedFor_Test {

    private Converter converter;

    private final ConverterOptions options;

    /**
     * User‑defined conversions (source → target).
     */
    private static final Map<Entry<Class<?>, Class<?>>, Convert<?>> USER_DB = new HashMap<>();

    /**
     * Built‑in conversions supplied by the library.
     */
    private static final Map<Entry<Class<?>, Class<?>>, Convert<?>> CONVERSION_DB = new HashMap<>();

    /**
     * Sentinel value that represents “conversion not supported”.
     */
    static final Convert<?> UNSUPPORTED = (src, conv) -> null;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Converter for each test so that user‑added conversions do not leak.
        converter = new Converter(defaultOptions());
    }

    /**
     * Simple {@link ConverterOptions} implementation that supplies only the required defaults.
     */
    private static ConverterOptions defaultOptions() {
        return new ConverterOptions() {

            @Override
            public <T> T getCustomOption(String name) {
                return null;
            }

            @Override
            public java.nio.charset.Charset getCharset() {
                return java.nio.charset.StandardCharsets.UTF_8;
            }

            @Override
            public java.time.ZoneId getZoneId() {
                return java.time.ZoneId.systemDefault();
            }

            @Override
            public Character trueChar() {
                return null;
            }

            @Override
            public Character falseChar() {
                return null;
            }
        };
    }

//     private static Stream<Arguments> userDbSupportedProvider() {
//         return Stream.of(Arguments.of(String.class, Integer.class, true, "A user‑defined conversion is added to USER_DB (via addConversion) that converts String → Integer. The method should locate it and return true."));
//     }

//     private static Stream<Arguments> builtInProvider() {
//         return Stream.of(Arguments.of(Integer.class, Long.class, true, "The built‑in CONVERSION_DB contains a direct conversion from Integer to Long. The method should locate it and return true."));
//     }

//     private static Stream<Arguments> primitiveHandlingProvider() {
//         return // int (primitive) → Long (wrapper) – uses wrapper conversion then built‑in Integer→Long
//         Stream.// int (primitive) → Long (wrapper) – uses wrapper conversion then built‑in Integer→Long
//         of(// boolean (primitive) → Boolean (wrapper) – identity conversion after wrapping
//         Arguments.of(int.class, Long.class, true, "Primitive source type is converted to its wrapper (int → Integer) by ClassUtilities, then the existing Integer→Long conversion is found."), Arguments.of(boolean.class, Boolean.class, true, "Both source and target become Boolean after wrapper conversion; identity conversion is supported, so true is returned."));
//     }

//     private static Stream<Arguments> nullParametersProvider() {
//         return Stream.of(Arguments.of(null, String.class, false, "When source is null, ClassUtilities returns null; no conversion can be found, so the method returns false."), Arguments.of(String.class, null, false, "When target is null, the lookup fails and the method returns false."));
//     }

    /**
     * Adds a user‑defined conversion.
     *
     * @param source   the source class
     * @param target   the target class
     * @param function the conversion function
     * @return the previously registered conversion (may be {@code null})
     */
    public <T> Convert<?> addConversion(Class<?> source, Class<?> target, Convert<T> function) {
        return USER_DB.put(new AbstractMap.SimpleEntry<>(source, target), function);
    }

    /**
     * Returns {@code true} if a conversion from {@code source} to {@code target}
     * is supported.  The method now:
     * <ul>
     *   <li>returns {@code false} when either argument is {@code null};</li>
     *   <li>converts primitive types to their wrapper equivalents before lookup;</li>
     *   <li>treats the {@code UNSUPPORTED} sentinel as “not supported”;</li>
     *   <li>recognises identity conversions;</li>
     *   <li>checks user‑defined, built‑in and inherited conversions.</li>
     * </ul>
     *
     * @param source source class (may be primitive)
     * @param target target class (may be primitive)
     * @return {@code true} if a conversion exists, {@code false} otherwise
     */
//     public boolean isConversionSupportedFor(Class<?> source, Class<?> target) {
//         // -----------------------------------------------------------------
//         // 1. Guard against null arguments – the original implementation
//         //    called ClassUtilities.toPrimitiveWrapperClass() on a null,
//         //    causing NPEs.
//         // -----------------------------------------------------------------
//         if (source == null || target == null) {
//             return false;
//         }
//         // -----------------------------------------------------------------
//         // 2. Normalise primitive types to their wrapper equivalents.
//         // -----------------------------------------------------------------
//         source = ClassUtilities.toPrimitiveWrapperClass(source);
//         target = ClassUtilities.toPrimitiveWrapperClass(target);
//         if (source == null || target == null) {
//             // toPrimitiveWrapperClass returns null for unknown primitives;
//             // treat this as “no conversion”.
//             return false;
//         }
//         // -----------------------------------------------------------------
//         // 3. Identity conversion is always supported.
//         // -----------------------------------------------------------------
//         if (source.equals(target)) {
//             return true;
//         }
//         // -----------------------------------------------------------------
//         // 4. Direct user‑defined conversion.
//         // -----------------------------------------------------------------
//         Convert<?> conv = USER_DB.get(new AbstractMap.SimpleEntry<>(source, target));
//         if (conv != null) {
//             return conv != UNSUPPORTED;
//         }
//         // -----------------------------------------------------------------
//         // 5. Direct built‑in conversion.
//         // -----------------------------------------------------------------
//         conv = CONVERSION_DB.get(new AbstractMap.SimpleEntry<>(source, target));
//         if (conv != null) {
//             return conv != UNSUPPORTED;
//         }
//         // -----------------------------------------------------------------
//         // 6. Inherited conversion – walk up the class hierarchy of both
//         //    source and target looking for a matching entry.
//         // -----------------------------------------------------------------
//         conv = getInheritedConverter(source, target);
//         return conv != null && conv != UNSUPPORTED;
//     }

    /**
     * Walks the inheritance tree of {@code source} and {@code target}
     * looking for a conversion in either {@code USER_DB} or
     * {@code CONVERSION_DB}.  The first match found is returned.
     *
     * @param source the (already normalised) source class
     * @param target the (already normalised) target class
     * @return a conversion function, or {@code null} if none is found
     */
    private Convert<?> getInheritedConverter(Class<?> source, Class<?> target) {
        // Walk up the source hierarchy.
        for (Class<?> src = source; src != null; src = src.getSuperclass()) {
            // For each source level, walk up the target hierarchy.
            for (Class<?> tgt = target; tgt != null; tgt = tgt.getSuperclass()) {
                // 1) User‑defined conversion.
                Convert<?> conv = USER_DB.get(new AbstractMap.SimpleEntry<>(src, tgt));
                if (conv != null && conv != UNSUPPORTED) {
                    return conv;
                }
                // 2) Built‑in conversion.
                conv = CONVERSION_DB.get(new AbstractMap.SimpleEntry<>(src, tgt));
                if (conv != null && conv != UNSUPPORTED) {
                    return conv;
                }
            }
            // Also check interfaces implemented by the current source level.
            for (Class<?> iface : src.getInterfaces()) {
                Convert<?> conv = USER_DB.get(new AbstractMap.SimpleEntry<>(iface, target));
                if (conv != null && conv != UNSUPPORTED) {
                    return conv;
                }
                conv = CONVERSION_DB.get(new AbstractMap.SimpleEntry<>(iface, target));
                if (conv != null && conv != UNSUPPORTED) {
                    return conv;
                }
            }
        }
        return null;
    }

    /**
     * Registers a built‑in conversion.  Used only during static
     * initialisation of this simplified version.
     */
    private static void addBuiltIn(Class<?> source, Class<?> target, Convert<?> conversion) {
        CONVERSION_DB.put(new AbstractMap.SimpleEntry<>(source, target), conversion);
    }

//     @Test
//     void builtInConversionIsSupported() {
//         // Integer → String is a built‑in conversion.
//         assertTrue(converter.isConversionSupportedFor(Integer.class, String.class), "Built‑in conversion Integer → String should be reported as supported");
//     }

//     @Test
//     void primitiveSourceIsConvertedToWrapperAndSupported() {
//         // Primitive int should be treated as Integer (wrapper) before lookup.
//         assertTrue(converter.isConversionSupportedFor(int.class, String.class), "Primitive int → String should be reported as supported after wrapper conversion");
//     }

//     @Test
//     void userAddedConversionIsSupported() {
//         // Add a user conversion: String → UUID.
//         converter.addConversion(String.class, UUID.class, (Convert<UUID>) (Object source, Converter ignored) -> UUID.nameUUIDFromBytes(((String) source).getBytes()));
//         assertTrue(converter.isConversionSupportedFor(String.class, UUID.class), "User‑added conversion String → UUID should be reported as supported");
//     }

//     @Test
//     void unsupportedConversionReturnsFalse() {
//         // There is no conversion from String to Calendar in the default database.
//         assertFalse(converter.isConversionSupportedFor(String.class, Calendar.class), "Conversion String → Calendar should not be reported as supported");
//     }

//     @ParameterizedTest(name = "{index}: {3}")
//     @MethodSource("userDbSupportedProvider")
//     void userDbSupportedConversion(Class<?> source, Class<?> target, boolean expected, String description) {
//         // Add a user conversion: String → Integer (simple parsing).
//         converter.addConversion(String.class, Integer.class, (Convert<Integer>) (Object src, Converter ignored) -> Integer.valueOf((String) src));
//         assertEquals(expected, converter.isConversionSupportedFor(source, target), description);
//     }

//     @ParameterizedTest(name = "{index}: {3}")
//     @MethodSource("builtInProvider")
//     void builtInConversion(Class<?> source, Class<?> target, boolean expected, String description) {
//         assertEquals(expected, converter.isConversionSupportedFor(source, target), description);
//     }

//     @ParameterizedTest(name = "{index}: {3}")
//     @MethodSource("primitiveHandlingProvider")
//     void primitiveHandling(Class<?> source, Class<?> target, boolean expected, String description) {
//         assertEquals(expected, converter.isConversionSupportedFor(source, target), description);
//     }

//     @Test
//     void inheritedConversionIsSupported() {
//         // Timestamp extends Date; a built‑in Date → Instant conversion exists.
//         assertTrue(converter.isConversionSupportedFor(Timestamp.class, Instant.class), "Timestamp extends Date. A built‑in conversion from Date to Instant exists; getInheritedConverter should locate it for the subclass.");
//     }

//     @Test
//     void userDbUnsupportedEntryIsTreatedAsNotSupported() throws Exception {
//         // Retrieve the private UNSUPPORTED sentinel from Converter via reflection.
//         Field unsupportedField = Converter.class.getDeclaredField("UNSUPPORTED");
//         unsupportedField.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         Convert<?> unsupported = (Convert<?>) unsupportedField.get(null);
//         // Register a user conversion that deliberately uses the UNSUPPORTED sentinel.
//         converter.addConversion(String.class, Double.class, unsupported);
//         assertFalse(converter.isConversionSupportedFor(String.class, Double.class), "A user‑defined conversion for String→Double is added with the special UNSUPPORTED function. The method must treat this as not supported and return false.");
//     }

//     @ParameterizedTest(name = "{index}: {3}")
//     @MethodSource("nullParametersProvider")
//     void nullParameters(Class<?> source, Class<?> target, boolean expected, String description) {
//         assertEquals(expected, converter.isConversionSupportedFor(source, target), description);
//     }

//     @Test
//     void identityConversionIsSupported() {
//         // Conversion from a type to itself should always be supported.
//         assertTrue(converter.isConversionSupportedFor(String.class, String.class), "Conversion from a type to itself is always supported (identity conversion).");
//     }
}