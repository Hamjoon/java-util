package com.cedarsoftware.util.convert;

import org.junit.Test;

import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.Map;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class BigDecimalConversions_toLocalDateTime_6_STest {

    /**
     * Creates a very small stub implementation of {@link Converter} using a dynamic proxy.
     * The only method that is expected to be called by {@code BigDecimalConversions.toLocalDateTime}
     * is {@code getOptions()}, which we return an empty map for. All other methods simply return {@code null}
     * (or a primitive default) – they will never be invoked in this test.
     */
    private static Converter stubConverter() {
        return (Converter) Proxy.newProxyInstance(
                Converter.class.getClassLoader(),
                new Class[]{Converter.class},
                (proxy, method, args) -> {
                    if ("getOptions".equals(method.getName())) {
                        return Collections.emptyMap();          // safe default
                    }
                    // For any other method just return a sensible default value
                    Class<?> returnType = method.getReturnType();
                    if (returnType.isPrimitive()) {
                        if (returnType == boolean.class) return false;
                        if (returnType == char.class)    return '\0';
                        if (returnType == byte.class)    return (byte) 0;
                        if (returnType == short.class)   return (short) 0;
                        if (returnType == int.class)     return 0;
                        if (returnType == long.class)    return 0L;
                        if (returnType == float.class)   return 0f;
                        if (returnType == double.class)  return 0d;
                    }
                    return null;
                });
    }

    @Test
    public void testToLocalDateTime() {
        // Preserve the original default time‑zone and force UTC for deterministic results
        TimeZone original = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            // 1622505600000 ms = 2021‑06‑01T00:00:00Z
            BigDecimal bd = new BigDecimal("1622505600000");
            LocalDateTime actual = BigDecimalConversions.toLocalDateTime(bd, stubConverter());

            LocalDateTime expected = LocalDateTime.ofInstant(
                    Instant.ofEpochMilli(1622505600000L), ZoneOffset.UTC);

            assertEquals("BigDecimal should be converted to the correct LocalDateTime",
                    expected, actual);

            // Null source should yield null result (converter can still be non‑null)
            assertNull("Null input must return null",
                    BigDecimalConversions.toLocalDateTime(null, stubConverter()));
        } finally {
            // Restore original default time‑zone
            TimeZone.setDefault(original);
        }
    }
}
