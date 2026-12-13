package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class MapConversions_toInt_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        converter = null;
    }

    /**
     * Simple var‑args helper to create a {@code Map<String,Object>}
     */
    private static Map<String, Object> mapOf(Object... keyValues) {
        Map<String, Object> map = new HashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            // The test data guarantee an even number of arguments.
            map.put((String) keyValues[i], keyValues[i + 1]);
        }
        return map;
    }

    @Test
    void toInt_fromMapWithVKey_returnsInteger() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.V, "123");
        // WHEN
        Integer result = MapConversions.toInt(map, converter);
        // THEN
        assertNotNull(result);
        assertEquals(123, result.intValue());
    }

    @Test
    void toInt_fromMapWithValueKey_returnsInteger() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.VALUE, 456);
        // WHEN
        Integer result = MapConversions.toInt(map, converter);
        // THEN
        assertNotNull(result);
        assertEquals(456, result.intValue());
    }

    @Test
    void toInt_whenSourceIsAlreadyInteger_returnsSameInstance() {
        // GIVEN
        Integer source = 789;
        // WHEN
        Integer result = MapConversions.toInt(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(source, result);
    }

    @Test
    void toInt_whenSourceIsNull_returnsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        Integer result = MapConversions.toInt(source, converter);
        // THEN
        assertNull(result);
    }

    /**
     * Returns a raw {@code HashMap} whose key type is {@code Integer} – used to provoke a {@code ClassCastException}.
     */
    @SuppressWarnings("unchecked")
    private static Map<?, ?> nonStringKeyMap() {
        Map<Integer, Integer> raw = new HashMap<>();
        raw.put(1, 42);
        return (Map<?, ?>) raw;
    }

    @Test
    void toInt_whenSourceIsAlreadyInteger_throwsClassCastException() {
        // GIVEN
        Integer source = 789;
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> MapConversions.toInt(source, converter), "Calling toInt with a plain Integer should result in a ClassCastException " + "because the current MapConversions implementation expects a Map.");
    }

    @Test
    void toInt_whenSourceIsNull_throwsNullPointerException() {
        // GIVEN
        Object source = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> MapConversions.toInt(source, converter), "Calling toInt with a null source currently throws NullPointerException.");
    }
}