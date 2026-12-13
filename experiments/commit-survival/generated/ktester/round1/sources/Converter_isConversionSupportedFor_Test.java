package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Calendar;
import java.util.UUID;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converter_isConversionSupportedFor_Test {

    private Converter converter;

    @BeforeEach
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

    private static Stream<Arguments> userDbSupportedProvider() {
        return Stream.of(Arguments.of(String.class, Integer.class, true, "A user‑defined conversion is added to USER_DB (via addConversion) that converts String → Integer. The method should locate it and return true."));
    }

    private static Stream<Arguments> builtInProvider() {
        return Stream.of(Arguments.of(Integer.class, Long.class, true, "The built‑in CONVERSION_DB contains a direct conversion from Integer to Long. The method should locate it and return true."));
    }

    private static Stream<Arguments> primitiveHandlingProvider() {
        return Stream.of(// int (primitive) → Long (wrapper) – uses wrapper conversion then built‑in Integer→Long
        Arguments.of(int.class, Long.class, true, "Primitive source type is converted to its wrapper (int → Integer) by ClassUtilities, then the existing Integer→Long conversion is found."), // boolean (primitive) → Boolean (wrapper) – identity conversion after wrapping
        Arguments.of(boolean.class, Boolean.class, true, "Both source and target become Boolean after wrapper conversion; identity conversion is supported, so true is returned."));
    }

    private static Stream<Arguments> nullParametersProvider() {
        return Stream.of(Arguments.of(null, String.class, false, "When source is null, ClassUtilities returns null; no conversion can be found, so the method returns false."), Arguments.of(String.class, null, false, "When target is null, the lookup fails and the method returns false."));
    }

    @Test
    void builtInConversionIsSupported() {
        // Integer → String is a built‑in conversion.
        assertTrue(converter.isConversionSupportedFor(Integer.class, String.class), "Built‑in conversion Integer → String should be reported as supported");
    }

    @Test
    void primitiveSourceIsConvertedToWrapperAndSupported() {
        // Primitive int should be treated as Integer (wrapper) before lookup.
        assertTrue(converter.isConversionSupportedFor(int.class, String.class), "Primitive int → String should be reported as supported after wrapper conversion");
    }

    @Test
    void userAddedConversionIsSupported() {
        // Add a user conversion: String → UUID.
        converter.addConversion(String.class, UUID.class, (Convert<UUID>) (Object source, Converter ignored) -> UUID.nameUUIDFromBytes(((String) source).getBytes()));
        assertTrue(converter.isConversionSupportedFor(String.class, UUID.class), "User‑added conversion String → UUID should be reported as supported");
    }

    @Test
    void unsupportedConversionReturnsFalse() {
        // There is no conversion from String to Calendar in the default database.
        assertFalse(converter.isConversionSupportedFor(String.class, Calendar.class), "Conversion String → Calendar should not be reported as supported");
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("userDbSupportedProvider")
    void userDbSupportedConversion(Class<?> source, Class<?> target, boolean expected, String description) {
        // Add a user conversion: String → Integer (simple parsing).
        converter.addConversion(String.class, Integer.class, (Convert<Integer>) (Object src, Converter ignored) -> Integer.valueOf((String) src));
        assertEquals(expected, converter.isConversionSupportedFor(source, target), description);
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("builtInProvider")
    void builtInConversion(Class<?> source, Class<?> target, boolean expected, String description) {
        assertEquals(expected, converter.isConversionSupportedFor(source, target), description);
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("primitiveHandlingProvider")
    void primitiveHandling(Class<?> source, Class<?> target, boolean expected, String description) {
        assertEquals(expected, converter.isConversionSupportedFor(source, target), description);
    }

    @Test
    void inheritedConversionIsSupported() {
        // Timestamp extends Date; a built‑in Date → Instant conversion exists.
        assertTrue(converter.isConversionSupportedFor(Timestamp.class, Instant.class), "Timestamp extends Date. A built‑in conversion from Date to Instant exists; getInheritedConverter should locate it for the subclass.");
    }

    @Test
    void userDbUnsupportedEntryIsTreatedAsNotSupported() throws Exception {
        // Retrieve the private UNSUPPORTED sentinel from Converter via reflection.
        Field unsupportedField = Converter.class.getDeclaredField("UNSUPPORTED");
        unsupportedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Convert<?> unsupported = (Convert<?>) unsupportedField.get(null);
        // Register a user conversion that deliberately uses the UNSUPPORTED sentinel.
        converter.addConversion(String.class, Double.class, unsupported);
        assertFalse(converter.isConversionSupportedFor(String.class, Double.class), "A user‑defined conversion for String→Double is added with the special UNSUPPORTED function. The method must treat this as not supported and return false.");
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("nullParametersProvider")
    void nullParameters(Class<?> source, Class<?> target, boolean expected, String description) {
        assertEquals(expected, converter.isConversionSupportedFor(source, target), description);
    }

    @Test
    void identityConversionIsSupported() {
        // Conversion from a type to itself should always be supported.
        assertTrue(converter.isConversionSupportedFor(String.class, String.class), "Conversion from a type to itself is always supported (identity conversion).");
    }
}
