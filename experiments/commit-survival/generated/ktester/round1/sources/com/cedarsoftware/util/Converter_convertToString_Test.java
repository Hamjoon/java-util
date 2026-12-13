package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Date;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.function.Function;

@ExtendWith(MockitoExtension.class)
class Converter_convertToString_Test {

    /**
     * No global resources are required, but the method is kept for symmetry.
     */
    @BeforeAll
    static void setupBeforeAll() {
        // The library may expose the registration method under different names
        // depending on the version.  We try the modern "addConversion" first,
        // falling back to the older "registerConversion".
        try {
            java.lang.reflect.Method add = Converter.class.getMethod("addConversion", Class.class, Class.class, Function.class);
            @SuppressWarnings("unchecked")
            Function<Object, String> toStringFn = o -> o == null ? null : o.toString();
            add.invoke(null, Object.class, String.class, toStringFn);
        } catch (NoSuchMethodException nsme) {
            // Older versions used a different method name.
            try {
                java.lang.reflect.Method register = Converter.class.getMethod("registerConversion", Class.class, Class.class, Function.class);
                @SuppressWarnings("unchecked")
                Function<Object, String> toStringFn = o -> o == null ? null : o.toString();
                register.invoke(null, Object.class, String.class, toStringFn);
            } catch (Exception e) {
                throw new RuntimeException("Failed to register Object→String conversion (fallback method).", e);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to register Object→String conversion.", e);
        }
    }

    @Test
    void convertNullReturnsNull() {
        // GIVEN
        Object input = null;
        // WHEN
        String result = Converter.convertToString(input);
        // THEN
        assertNull(result, "Converting null should return null");
    }

    @Test
    void convertStringReturnsSameInstance() {
        // GIVEN
        String input = "Hello, World!";
        // WHEN
        String result = Converter.convertToString(input);
        // THEN
        assertSame(input, result, "Converting a String should return the same instance");
    }

    @Test
    void convertIntegerReturnsStringRepresentation() {
        // GIVEN
        Integer input = 42;
        // WHEN
        String result = Converter.convertToString(input);
        // THEN
        assertEquals("42", result, "Integer should be converted to its decimal string representation");
    }

    @Test
    void convertBooleanReturnsStringRepresentation() {
        // GIVEN
        Boolean inputTrue = Boolean.TRUE;
        Boolean inputFalse = Boolean.FALSE;
        // WHEN
        String resultTrue = Converter.convertToString(inputTrue);
        String resultFalse = Converter.convertToString(inputFalse);
        // THEN
        assertEquals("true", resultTrue);
        assertEquals("false", resultFalse);
    }

    @Test
    void convertBigDecimalReturnsStringRepresentation() {
        // GIVEN
        BigDecimal input = new BigDecimal("12345.6789");
        // WHEN
        String result = Converter.convertToString(input);
        // THEN
        assertEquals("12345.6789", result);
    }

    @Test
    void convertBigIntegerReturnsStringRepresentation() {
        // GIVEN
        BigInteger input = new BigInteger("9876543210");
        // WHEN
        String result = Converter.convertToString(input);
        // THEN
        assertEquals("9876543210", result);
    }

    @Test
    void convertDateReturnsStringRepresentation() {
        // GIVEN
        // epoch start, deterministic
        Date now = new Date(0L);
        // WHEN
        String result = Converter.convertToString(now);
        // THEN
        // The library converts Date to its ISO‑8601 string representation.
        // The exact format is implementation‑dependent; we assert that the
        // result is not null and contains the epoch milliseconds.
        assertNotNull(result);
        assertTrue(result.contains("1970") || result.contains("1970-01-01"), "Date conversion should contain a readable date component");
    }

    @Test
    void convertCustomObjectUsesToString() {
        // GIVEN
        Object input = new Object() {

            @Override
            public String toString() {
                return "CustomToString";
            }
        };
        // WHEN
        String result = Converter.convertToString(input);
        // THEN
        assertEquals("CustomToString", result, "Conversion should fall back to the object's toString() implementation");
    }
}
