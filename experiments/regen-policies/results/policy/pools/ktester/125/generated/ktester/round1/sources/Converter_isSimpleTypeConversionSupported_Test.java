package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Array;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Converter_isSimpleTypeConversionSupported_Test {

    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // a single Converter instance is sufficient for all tests – it is immutable after construction
        converter = new Converter(defaultOptions());
    }

    /**
     * Create a plain {@link ConverterOptions} instance that uses the default settings.
     */
    private static ConverterOptions defaultOptions() {
        return new ConverterOptions() {

            @Override
            public <T> T getCustomOption(String name) {
                return null;
            }

            @Override
            public java.nio.charset.Charset getCharset() {
                return StandardCharsets.UTF_8;
            }

            @Override
            public java.util.Locale getLocale() {
                return java.util.Locale.US;
            }

            @Override
            public java.time.ZoneId getZoneId() {
                return ZoneId.systemDefault();
            }
        };
    }

    /* --------------------------------------------------------------------- */
    private static Class<?> toClass(String name) throws ClassNotFoundException {
        if (name == null)
            return null;
        // array handling – count dimensions
        int dim = 0;
        while (name.endsWith("[]")) {
            dim++;
            name = name.substring(0, name.length() - 2);
        }
        // resolve the component type
        Class<?> component;
        switch(name) {
            case "byte":
                component = byte.class;
                break;
            case "short":
                component = short.class;
                break;
            case "int":
                component = int.class;
                break;
            case "long":
                component = long.class;
                break;
            case "char":
                component = char.class;
                break;
            case "float":
                component = float.class;
                break;
            case "double":
                component = double.class;
                break;
            case "boolean":
                component = boolean.class;
                break;
            case "void":
                component = void.class;
                break;
            default:
                component = Class.forName(name);
        }
        // build the array class if needed
        if (dim == 0) {
            return component;
        }
        // create a zero‑length array of the required dimensions and return its class
        int[] dims = new int[dim];
        return Array.newInstance(component, dims).getClass();
    }

    static Stream<Arguments> arrayOrCollectionProvider() {
        return Stream.of(Arguments.of("Source is an array type; method should immediately return false regardless of target.", "java.lang.String[]", "java.lang.Integer", false), Arguments.of("Source implements Collection; conversion is not supported for collection types.", "java.util.List", "java.lang.Double", false), Arguments.of("Target is an array type; method should return false.", "java.lang.Long", "java.lang.String[]", false), Arguments.of("Target implements Collection; conversion is not supported for collection types.", "java.lang.Float", "java.util.Set", false));
    }

    static Stream<Arguments> directConversionProvider() {
        return Stream.of(Arguments.of("String → Integer should be a supported simple conversion", "java.lang.String", "java.lang.Integer", true), Arguments.of("Integer → String conversion is directly supported", "java.lang.Integer", "java.lang.String", true), Arguments.of("Boolean → String conversion is directly supported", "java.lang.Boolean", "java.lang.String", true), Arguments.of("String → Boolean conversion is directly supported (e.g., \"true\"/\"false\")", "java.lang.String", "java.lang.Boolean", true), Arguments.of("Character → String conversion is directly supported", "java.lang.Character", "java.lang.String", true), Arguments.of("String → Character conversion is supported when the string length is one.", "java.lang.String", "java.lang.Character", true), Arguments.of("BigDecimal → BigInteger conversion is a simple numeric conversion.", "java.math.BigDecimal", "java.math.BigInteger", true), Arguments.of("BigInteger → BigDecimal conversion is a simple numeric conversion.", "java.math.BigInteger", "java.math.BigDecimal", true), Arguments.of("UUID → String conversion is directly supported.", "java.util.UUID", "java.lang.String", true), Arguments.of("String → UUID conversion is directly supported when the string is a valid UUID.", "java.lang.String", "java.util.UUID", true));
    }

    static Stream<Arguments> numberSpecialCaseProvider() {
        return Stream.of(Arguments.of("When source is Number.class, Long→Integer is supported.", "java.lang.Number", "java.lang.Integer", true), Arguments.of("Number.class source with target String checks Long→String, which is supported.", "java.lang.Number", "java.lang.String", true), Arguments.of("Number.class source with target Date is not a simple conversion; should return false.", "java.lang.Number", "java.util.Date", false));
    }

    static Stream<Arguments> inheritanceProvider() {
        return Stream.of(Arguments.of("Timestamp extends Date – conversion is inherited.", "java.sql.Timestamp", "java.util.Date", true), Arguments.of("Date can be converted to Timestamp via inheritance‑based conversion.", "java.util.Date", "java.sql.Timestamp", true), Arguments.of("Instant to Date conversion is supported through inherited converter.", "java.time.Instant", "java.util.Date", true), Arguments.of("Calendar to Date conversion is supported via inherited converter.", "java.util.Calendar", "java.util.Date", true), Arguments.of("Integer is a subclass of Number – inheritance‑based conversion should be recognized.", "java.lang.Integer", "java.lang.Number", true), Arguments.of("Conversion to Object is not considered a simple type conversion.", "java.lang.Integer", "java.lang.Object", false));
    }

    static Stream<Arguments> unsupportedProvider() {
        return Stream.of(Arguments.of("No direct simple conversion exists between LocalDate and LocalDateTime.", "java.time.LocalDate", "java.time.LocalDateTime", false), Arguments.of("ZonedDateTime to LocalTime conversion is not a simple supported conversion.", "java.time.ZonedDateTime", "java.time.LocalTime", false), Arguments.of("String to MonthDay conversion is not part of the simple conversion map.", "java.lang.String", "java.time.MonthDay", false), Arguments.of("Object to String is not a defined simple conversion.", "java.lang.Object", "java.lang.String", false));
    }

    static Stream<Arguments> nullArgumentsProvider() {
        return Stream.of(Arguments.of("Source class is null; method should throw NullPointerException.", null, "java.lang.String"), Arguments.of("Target class is null; method should throw NullPointerException.", "java.lang.Integer", null), Arguments.of("Both source and target are null; method should throw NullPointerException.", null, null));
    }

    @Test
    void directConversion_StringToInteger_isSupported() {
        assertTrue(converter.isSimpleTypeConversionSupported(String.class, Integer.class), "String → Integer should be a supported simple conversion");
    }

    @Test
    void directConversion_BooleanToString_isSupported() {
        assertTrue(converter.isSimpleTypeConversionSupported(Boolean.class, String.class), "Boolean → String should be a supported simple conversion");
    }

    @Test
    void arraySource_isNotSupported() {
        assertFalse(converter.isSimpleTypeConversionSupported(int[].class, Integer.class), "Array source should not be considered a simple conversion");
    }

    @Test
    void collectionSource_isNotSupported() {
        assertFalse(converter.isSimpleTypeConversionSupported(java.util.List.class, String.class), "Collection source should not be considered a simple conversion");
    }

    @Test
    void collectionTarget_isNotSupported() {
        assertFalse(converter.isSimpleTypeConversionSupported(String.class, java.util.Set.class), "Collection target should not be considered a simple conversion");
    }

    @Test
    void numberSource_toLong_isSupportedViaSpecialCase() {
        // The special‑case code checks isConversionInMap(Long.class, target)
        assertTrue(converter.isSimpleTypeConversionSupported(Number.class, Long.class), "Number → Long should be supported via the Number‑special case");
    }

    @Test
    void numberSource_toDate_isNotSupportedViaSpecialCase() {
        // There is no built‑in conversion from Long (the surrogate) to Date in the simple map
        assertFalse(converter.isSimpleTypeConversionSupported(Number.class, java.util.Date.class), "Number → Date should not be supported via the Number‑special case");
    }

    @Test
    void inheritedConversion_SubclassToSuperclass_isSupported() {
        // java.sql.Timestamp extends java.util.Date – conversion is inherited
        assertTrue(converter.isSimpleTypeConversionSupported(java.sql.Timestamp.class, java.util.Date.class), "Timestamp → Date should be supported via inheritance");
    }

    @Test
    void inheritedConversion_UnrelatedTypes_isNotSupported() {
        // No direct or inherited conversion between these unrelated types
        assertFalse(converter.isSimpleTypeConversionSupported(java.time.LocalDate.class, java.time.Instant.class), "LocalDate → Instant should not be a simple conversion");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("arrayOrCollectionProvider")
    void arrayOrCollectionTypes(String description, String sourceName, String targetName, boolean expected) throws Exception {
        Class<?> source = toClass(sourceName);
        Class<?> target = toClass(targetName);
        assertEquals(expected, converter.isSimpleTypeConversionSupported(source, target), description);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("directConversionProvider")
    void directConversions(String description, String sourceName, String targetName, boolean expected) throws Exception {
        Class<?> source = toClass(sourceName);
        Class<?> target = toClass(targetName);
        assertEquals(expected, converter.isSimpleTypeConversionSupported(source, target), description);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("numberSpecialCaseProvider")
    void numberClassSpecialCase(String description, String sourceName, String targetName, boolean expected) throws Exception {
        Class<?> source = toClass(sourceName);
        Class<?> target = toClass(targetName);
        assertEquals(expected, converter.isSimpleTypeConversionSupported(source, target), description);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("inheritanceProvider")
    void inheritanceBasedConversions(String description, String sourceName, String targetName, boolean expected) throws Exception {
        Class<?> source = toClass(sourceName);
        Class<?> target = toClass(targetName);
        assertEquals(expected, converter.isSimpleTypeConversionSupported(source, target), description);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unsupportedProvider")
    void unsupportedNonCollectionTypes(String description, String sourceName, String targetName, boolean expected) throws Exception {
        Class<?> source = toClass(sourceName);
        Class<?> target = toClass(targetName);
        assertEquals(expected, converter.isSimpleTypeConversionSupported(source, target), description);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nullArgumentsProvider")
    void nullArguments(String description, String sourceName, String targetName) {
        try {
            Class<?> source = sourceName == null ? null : toClass(sourceName);
            Class<?> target = targetName == null ? null : toClass(targetName);
            assertThrows(NullPointerException.class, () -> converter.isSimpleTypeConversionSupported(source, target), description);
        } catch (ClassNotFoundException e) {
            fail("Test setup failed – class not found: " + e.getMessage());
        }
    }
}
