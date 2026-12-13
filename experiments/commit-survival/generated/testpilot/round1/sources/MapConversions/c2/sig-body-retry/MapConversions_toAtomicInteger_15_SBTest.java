package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

/**
 * Tests for {@link MapConversions#toAtomicInteger(Object, Converter)}.
 *
 * The original test passed a plain {@code Integer} (or {@code String}) directly to
 * {@code MapConversions.toAtomicInteger}.  The implementation of {@code toAtomicInteger}
 * expects the source object to be a {@link Map} containing a key named {@code "value"}
 * (the property name used by the conversion logic).  Supplying a non‑map caused a
 * {@code ClassCastException}.  This fixed test supplies a proper map and verifies
 * that the conversion works for {@code Integer}, {@code String} and {@code Long}
 * values.
 */
public class MapConversions_toAtomicInteger_15_SBTest {

    private static final String VALUE_KEY = "value";

    @Test
    public void testToAtomicInteger() {
        // Arrange – a mock Converter that simply wraps any Number (or numeric String) into an AtomicInteger
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(any(), eq(AtomicInteger.class))).thenAnswer(new Answer<AtomicInteger>() {
            @Override
            public AtomicInteger answer(InvocationOnMock invocation) {
                Object arg = invocation.getArgument(0);
                if (arg instanceof Number) {
                    return new AtomicInteger(((Number) arg).intValue());
                }
                if (arg instanceof String) {
                    return new AtomicInteger(Integer.parseInt((String) arg));
                }
                throw new IllegalArgumentException("Unsupported conversion source: " + arg);
            }
        });

        // 1. Direct Integer wrapped in a map
        Map<String, Object> intMap = new HashMap<>();
        intMap.put(VALUE_KEY, 123);
        AtomicInteger fromInt = MapConversions.toAtomicInteger(intMap, mockConverter);
        assertNotNull("Result should not be null for Integer input", fromInt);
        assertEquals(123, fromInt.get());

        // 2. String that can be parsed as an int, wrapped in a map
        Map<String, Object> stringMap = new HashMap<>();
        stringMap.put(VALUE_KEY, "456");
        AtomicInteger fromString = MapConversions.toAtomicInteger(stringMap, mockConverter);
        assertNotNull("Result should not be null for String input", fromString);
        assertEquals(456, fromString.get());

        // 3. Long value – should be down‑cast to int, wrapped in a map
        Map<String, Object> longMap = new HashMap<>();
        longMap.put(VALUE_KEY, 789L);
        AtomicInteger fromLong = MapConversions.toAtomicInteger(longMap, mockConverter);
        assertNotNull("Result should not be null for Long input", fromLong);
        assertEquals(789, fromLong.get());

        // Verify that the mock converter was invoked exactly three times (once per map entry)
        verify(mockConverter, times(3)).convert(any(), eq(AtomicInteger.class));
    }
}
