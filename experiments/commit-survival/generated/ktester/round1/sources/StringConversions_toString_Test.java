package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;

@ExtendWith(MockitoExtension.class)
class StringConversions_toString_Test {

    /**
     * Mocked {@link Converter} – the method under test does not use it, but we provide it to satisfy the signature.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Initializes the mock before each test.
     */
    @BeforeEach
    void setupBeforeEach() {
        // MockitoExtension already creates the mock, but we can reset it to a clean state.
        reset(mockConverter);
    }

    /**
     * Cleans up after each test.
     */
    @AfterEach
    void teardownAfterEach() {
        // Verify that the method under test never interacts with the converter.
        verifyNoInteractions(mockConverter);
    }

    /**
     * Provides a stream of arguments for normal (non‑exception) scenarios.
     * Each argument is an array: {input object, expected string (or null)}.
     */
//     private static Object[][] normalCases() {
//         return new Object[][] { // Integer
//         { Integer.valueOf(42), "42" }, // StringBuilder – its toString() returns the built string
//         { new StringBuilder("test"), "test" }, // Date – fixed epoch date
//         { new Date(0L), new Date(0L).toString() }, // Boolean
//         { Boolean.TRUE, "true" }, // Enum
//         { SampleEnum.A, "A" }, // AtomicInteger
//         { new AtomicInteger(5), "5" }, // BigDecimal
//         { new BigDecimal("123.45"), "123.45" }, // Object whose toString() returns null
//         { new Object() {
// 
//             @Override
//             public String toString() {
//                 return null;
//             }
//         }, null }, // String (plain)
//         { "hello", "hello" }, // Another StringBuilder case
//         { new StringBuilder("builder"), "builder" } };
//     }

    /**
     * When the source object is {@code null}, the method should return {@code null}.
     */
    @Test
    void toString_NullInput_ReturnsNull() {
        String result = StringConversions.toString(null, mockConverter);
        assertNull(result, "Expected null when input object is null");
    }

    /**
     * When the source object is a regular {@link String}, its own {@code toString()} should be returned.
     */
    @Test
    void toString_StringInput_ReturnsSameString() {
        String input = "hello world";
        String result = StringConversions.toString(input, mockConverter);
        assertEquals(input, result, "Expected the original string to be returned");
    }

    /**
     * When the source object is an {@link Integer}, its {@code toString()} representation should be returned.
     */
    @Test
    void toString_IntegerInput_ReturnsStringRepresentation() {
        Integer input = 42;
        String result = StringConversions.toString(input, mockConverter);
        assertEquals("42", result, "Expected integer's string representation");
    }

    /**
     * When the source object overrides {@code toString()}, that value must be returned.
     */
    @Test
    void toString_CustomObject_ReturnsOverriddenToString() {
        Object custom = new Object() {

            @Override
            public String toString() {
                return "custom-value";
            }
        };
        String result = StringConversions.toString(custom, mockConverter);
        assertEquals("custom-value", result, "Expected overridden toString() value");
    }

    /**
     * Passing a {@code null} converter is allowed; the method should still work based solely on the source object.
     */
    @Test
    void toString_NullConverter_IgnoresConverter() {
        String input = "no-converter";
        String result = StringConversions.toString(input, null);
        assertEquals("no-converter", result, "Expected conversion to succeed even with null converter");
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("normalCases")
    void toString_VariousInputs_ReturnsExpected(Object from, String expected) {
        // The converter is not used by the method; any non‑null instance works.
        Converter converter = mockConverter;
        String result = StringConversions.toString(from, converter);
        assertEquals(expected, result, () -> "Unexpected result for input: " + from);
    }

    @Test
    void toString_ToStringThrowsNullPointerException_Propagates() {
        Object bad = new Object() {

            @Override
            public String toString() {
                throw new NullPointerException("toString NPE");
            }
        };
        NullPointerException ex = assertThrows(NullPointerException.class, () -> StringConversions.toString(bad, mockConverter));
        assertEquals("toString NPE", ex.getMessage());
    }

    @Test
    void toString_ToStringThrowsIllegalArgumentException_Propagates() {
        Object bad = new Object() {

            @Override
            public String toString() {
                throw new IllegalArgumentException("bad arg");
            }
        };
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toString(bad, mockConverter));
        assertEquals("bad arg", ex.getMessage());
    }

    @Test
    void toString_ToStringThrowsRuntimeException_Propagates() {
        Object bad = new Object() {

            @Override
            public String toString() {
                throw new RuntimeException("runtime failure");
            }
        };
        RuntimeException ex = assertThrows(RuntimeException.class, () -> StringConversions.toString(bad, null));
        assertEquals("runtime failure", ex.getMessage());
    }
}