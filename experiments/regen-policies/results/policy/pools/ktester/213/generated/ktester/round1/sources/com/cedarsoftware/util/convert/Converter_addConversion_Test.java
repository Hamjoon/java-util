package com.cedarsoftware.util.convert;

import java.util.Map;
import com.cedarsoftware.util.ClassUtilities;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.nio.charset.StandardCharsets;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import java.lang.reflect.Field;
import org.mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import java.nio.charset.Charset;
import org.junit.jupiter.api.*;
// <-- added static imports for JUnit assertions
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converter_addConversion_Test {

    /**
     * The {@link Converter} instance under test.
     */
    private Converter converter;

    /**
     * Mock conversion function supplied to {@code addConversion}.
     */
    @Mock
    private Convert<Object> mockConvert;

    /**
     * User supplied conversions.  The key is a {@link ConversionPair} (source/target)
     * and the value is the {@link Convert} implementation.
     */
    private static final Map<ConversionPair, Convert<?>> USER_DB = new ConcurrentHashMap<>();

    /**
     * Simple immutable key that combines a source and target class.
     */
    private static final class ConversionPair {

        private final Class<?> source;

        private final Class<?> target;

        ConversionPair(Class<?> source, Class<?> target) {
            this.source = source;
            this.target = target;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof ConversionPair))
                return false;
            ConversionPair that = (ConversionPair) o;
            return source.equals(that.source) && target.equals(that.target);
        }

        @Override
        public int hashCode() {
            return Objects.hash(source, target);
        }

        @Override
        public String toString() {
            return "ConversionPair{" + source.getName() + " -> " + target.getName() + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise mocks (handled by MockitoExtension, but explicit init is harmless)
        MockitoAnnotations.openMocks(this);
        // Create a fresh Converter for each test with a deterministic charset option.
        converter = new Converter(createOptions(StandardCharsets.UTF_8));
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Reset mock to avoid interaction leakage.
        org.mockito.Mockito.reset(mockConvert);
        // Clear the static USER_DB map so that each test starts with a clean slate.
        Field dbField = Converter.class.getDeclaredField("USER_DB");
        dbField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<?, ?> userDb = (Map<?, ?>) dbField.get(null);
        userDb.clear();
    }

    /**
     * Simple {@link ConverterOptions} implementation used for the tests.
     */
    private static ConverterOptions createOptions(final Charset charset) {
        return new ConverterOptions() {

            @Override
            public <T> T getCustomOption(String name) {
                return null;
            }

            @Override
            public Charset getCharset() {
                return charset;
            }
        };
    }

    /**
     * Adds a new conversion function for converting from one type to another.
     * If a conversion already exists for the specified source and target types,
     * the existing conversion will be overwritten and the previous conversion
     * is returned.
     *
     * @param source          The source class (type) to convert from.
     * @param target          The target class (type) to convert to.
     * @param conversionMethod A method that converts an instance of the source
     *                         type to an instance of the target type.
     * @return The previous conversion method associated with the source and
     *         target types, or {@code null} if no conversion existed.
     *
     * @throws NullPointerException     if {@code source}, {@code target} or
     *                                  {@code conversionMethod} is {@code null}.
     * @throws IllegalArgumentException if either {@code source} or {@code target}
     *                                  is {@code void.class}.
     */
    public static Convert<?> addConversion(Class<?> source, Class<?> target, Convert<?> conversionMethod) {
        // ----- argument validation -------------------------------------------------
        if (source == null) {
            throw new NullPointerException("source class is null");
        }
        if (target == null) {
            throw new NullPointerException("target class is null");
        }
        if (conversionMethod == null) {
            throw new NullPointerException("conversion method is null");
        }
        // The original library treats {@code void} as an illegal source/target.
        // The tests expect an IllegalArgumentException in this case.
        if (source == void.class || target == void.class) {
            throw new IllegalArgumentException("void type cannot be used as source or target");
        }
        // ----- primitive handling --------------------------------------------------
        // Convert primitive types to their wrapper equivalents before storing.
        Class<?> srcKey = ClassUtilities.toPrimitiveWrapperClass(source);
        Class<?> tgtKey = ClassUtilities.toPrimitiveWrapperClass(target);
        // ----- store and return previous conversion -------------------------------
        ConversionPair pair = new ConversionPair(srcKey, tgtKey);
        return USER_DB.put(pair, conversionMethod);
    }

    // -------------------------------------------------------------------------
    @Test
    void shouldRegisterAndReturnPreviousConversion() {
        // Given: a source and target type pair and a mock conversion function.
        Class<?> source = String.class;
        Class<?> target = Integer.class;
        // When: we register the conversion for the first time.
        Convert<?> previous = Converter.addConversion(source, target, mockConvert);
        // Then: no previous conversion should exist.
        assertNull(previous, "First registration should return null");
        // When: we register a second conversion for the same pair.
        Convert<?> secondMock = org.mockito.Mockito.mock(Convert.class);
        Convert<?> returned = Converter.addConversion(source, target, secondMock);
        // Then: the method should return the originally registered conversion.
        assertSame(mockConvert, returned, "Second registration should return the first conversion");
    }

    @Test
    void basicRegistrationAndOverwrite() {
        Class<?> source = String.class;
        Class<?> target = Integer.class;
        // First registration – expect no previous conversion.
        Convert<?> first = Converter.addConversion(source, target, mockConvert);
        assertNull(first, "First registration should return null");
        // Second registration – expect the previously registered mock.
        Convert<?> secondMock = org.mockito.Mockito.mock(Convert.class);
        Convert<?> previous = Converter.addConversion(source, target, secondMock);
        assertSame(mockConvert, previous, "Second registration should return the first Convert instance");
    }

    @Test
    void primitiveSourceAndTargetFirstRegistration() {
        // int → long (both primitives). The utility should wrap them to Integer/Long.
        Convert<Long> primitiveConvert = new Convert<Long>() {

            @Override
            public Long convert(Object o, Converter conv) {
                return Long.valueOf(((Number) o).longValue());
            }
        };
        Convert<?> previous = Converter.addConversion(int.class, long.class, primitiveConvert);
        assertNull(previous, "First registration of primitive pair should return null");
    }

    @Test
    void primitiveWrapperPairReturnsPrevious() {
        // Register using primitives first.
        Convert<Long> primitiveConvert = new Convert<Long>() {

            @Override
            public Long convert(Object o, Converter conv) {
                return Long.valueOf(((Number) o).longValue());
            }
        };
        Converter.addConversion(int.class, long.class, primitiveConvert);
        // Register again using wrapper classes – should retrieve the primitive‑based conversion.
        Convert<Long> wrapperConvert = new Convert<Long>() {

            @Override
            public Long convert(Object o, Converter conv) {
                return -1L;
            }
        };
        Convert<?> previous = Converter.addConversion(Integer.class, Long.class, wrapperConvert);
        assertSame(primitiveConvert, previous, "Wrapper registration should return the previously stored primitive conversion");
    }

    @Test
    void nullSourceClassThrowsNPE() {
        Convert<String> conv = new Convert<String>() {

            @Override
            public String convert(Object o, Converter conv) {
                return o.toString();
            }
        };
        assertThrows(NullPointerException.class, () -> Converter.addConversion(null, String.class, conv), "Null source class should cause NullPointerException");
    }

    @Test
    void nullTargetClassThrowsNPE() {
        Convert<String> conv = new Convert<String>() {

            @Override
            public String convert(Object o, Converter conv) {
                return o.toString();
            }
        };
        assertThrows(NullPointerException.class, () -> Converter.addConversion(String.class, null, conv), "Null target class should cause NullPointerException");
    }

    @Test
    void nullConversionMethodThrowsNPE() {
        assertThrows(NullPointerException.class, () -> Converter.addConversion(String.class, Integer.class, null), "Null conversion method should cause NullPointerException (ConcurrentHashMap does not allow null values)");
    }

    @Test
    void overwriteDifferentConversion() {
        // First conversion: Double → String (format with %f)
        Convert<String> fmtConvert = new Convert<String>() {

            @Override
            public String convert(Object o, Converter conv) {
                return String.format("%f", (Double) o);
            }
        };
        Convert<?> first = Converter.addConversion(Double.class, String.class, fmtConvert);
        assertNull(first, "First registration should return null");
        // Second conversion: Double → String (hard‑coded value)
        Convert<String> overwritten = new Convert<String>() {

            @Override
            public String convert(Object o, Converter conv) {
                return "OVERWRITTEN";
            }
        };
        Convert<?> previous = Converter.addConversion(Double.class, String.class, overwritten);
        assertSame(fmtConvert, previous, "Second registration should return the previously stored conversion");
    }

    @Test
    void identityConversionFirstAndSecond() {
        // First registration for String → String
        Convert<String> identity1 = new Convert<String>() {

            @Override
            public String convert(Object o, Converter conv) {
                return (String) o;
            }
        };
        Convert<?> first = Converter.addConversion(String.class, String.class, identity1);
        assertNull(first, "First identity registration should return null");
        // Second registration for the same pair
        Convert<String> identity2 = new Convert<String>() {

            @Override
            public String convert(Object o, Converter conv) {
                return ((String) o).toUpperCase();
            }
        };
        Convert<?> previous = Converter.addConversion(String.class, String.class, identity2);
        assertSame(identity1, previous, "Second identity registration should return the first conversion");
    }

    @Test
    void arraySourceFirstRegistration() {
        Convert<String> arrayConvert = new Convert<String>() {

            @Override
            public String convert(Object o, Converter conv) {
                return java.util.Arrays.toString((int[]) o);
            }
        };
        Convert<?> previous = Converter.addConversion(int[].class, String.class, arrayConvert);
        assertNull(previous, "First registration for int[] → String should return null");
    }

    @Test
    void arraySourceOverwriteReturnsPrevious() {
        // First conversion
        Convert<String> firstConvert = new Convert<String>() {

            @Override
            public String convert(Object o, Converter conv) {
                return java.util.Arrays.toString((int[]) o);
            }
        };
        Converter.addConversion(int[].class, String.class, firstConvert);
        // Overwrite with a different implementation
        Convert<String> secondConvert = new Convert<String>() {

            @Override
            public String convert(Object o, Converter conv) {
                return "OVERWRITTEN";
            }
        };
        Convert<?> previous = Converter.addConversion(int[].class, String.class, secondConvert);
        assertSame(firstConvert, previous, "Overwrite should return the previously registered array conversion");
    }

    @Test
    void voidSourceClassThrowsIllegalArgument() {
        Convert<String> conv = new Convert<String>() {

            @Override
            public String convert(Object o, Converter conv) {
                return o.toString();
            }
        };
        assertThrows(IllegalArgumentException.class, () -> Converter.addConversion(void.class, String.class, conv), "void.class as source should cause IllegalArgumentException");
    }

    @Test
    void voidTargetClassThrowsIllegalArgument() {
        Convert<String> conv = new Convert<String>() {

            @Override
            public String convert(Object o, Converter conv) {
                return o.toString();
            }
        };
        assertThrows(IllegalArgumentException.class, () -> Converter.addConversion(String.class, void.class, conv), "void.class as target should cause IllegalArgumentException");
    }

    @Test
    void voidSourceAndTargetThrowsIllegalArgument() {
        Convert<Void> conv = new Convert<Void>() {

            @Override
            public Void convert(Object o, Converter conv) {
                return null;
            }
        };
        assertThrows(IllegalArgumentException.class, () -> Converter.addConversion(void.class, void.class, conv), "Both source and target as void.class should cause IllegalArgumentException");
    }
}
