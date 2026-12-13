package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.Answers.CALLS_REAL_METHODS;

@ExtendWith(MockitoExtension.class)
class MapUtilities_detectMapOrdering_Test {

    private static class ArgumentsHolder {

        final Map<String, Integer> map;

        final String expected;

        final String description;

        ArgumentsHolder(Map<String, Integer> map, String expected, String description) {
            this.map = map;
            this.expected = expected;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    private static Stream<ArgumentsHolder> unorderedMapProvider() {
        return Stream.of(new ArgumentsHolder(new TreeMap<>(), CompactMap.SORTED, "TreeMap → SORTED"), new ArgumentsHolder(new LinkedHashMap<>(), CompactMap.INSERTION, "LinkedHashMap → INSERTION"), new ArgumentsHolder(new HashMap<>(), CompactMap.UNORDERED, "HashMap → UNORDERED"));
    }

    @Test
    void detectMapOrdering_nullMap_returnsUnordered() {
        String ordering = MapUtilities.detectMapOrdering(null);
        assertEquals(CompactMap.UNORDERED, ordering, "Null map should be reported as UNORDERED");
    }

    @Test
    void detectMapOrdering_sortedMap_returnsSorted() {
        Map<String, Integer> treeMap = new TreeMap<>();
        treeMap.put("a", 1);
        treeMap.put("b", 2);
        String ordering = MapUtilities.detectMapOrdering(treeMap);
        assertEquals(CompactMap.SORTED, ordering, "TreeMap (SortedMap) should be reported as SORTED");
    }

    @Test
    void detectMapOrdering_linkedHashMap_returnsInsertion() {
        Map<String, Integer> linkedHashMap = new LinkedHashMap<>();
        linkedHashMap.put("first", 1);
        linkedHashMap.put("second", 2);
        String ordering = MapUtilities.detectMapOrdering(linkedHashMap);
        assertEquals(CompactMap.INSERTION, ordering, "LinkedHashMap should be reported as INSERTION");
    }

//     @Test
//     void detectMapOrdering_enumMap_returnsInsertion() {
//         EnumMap<Color, String> enumMap = new EnumMap<>(Color.class);
//         enumMap.put(Color.RED, "r");
//         enumMap.put(Color.GREEN, "g");
//         String ordering = MapUtilities.detectMapOrdering(enumMap);
//         assertEquals(CompactMap.INSERTION, ordering, "EnumMap should be reported as INSERTION");
//     }

    @Test
    void detectMapOrdering_hashMap_returnsUnordered() {
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("x", 10);
        hashMap.put("y", 20);
        String ordering = MapUtilities.detectMapOrdering(hashMap);
        assertEquals(CompactMap.UNORDERED, ordering, "HashMap should be reported as UNORDERED");
    }

    @Test
    void detectMapOrdering_unknownMapImplementation_returnsUnordered() {
        Map<String, String> customMap = new AbstractMap<>() {

            private final Map<String, String> delegate = new HashMap<>();

            @Override
            public Set<Entry<String, String>> entrySet() {
                return delegate.entrySet();
            }

            @Override
            public String put(String key, String value) {
                return delegate.put(key, value);
            }
        };
        customMap.put("a", "alpha");
        String ordering = MapUtilities.detectMapOrdering(customMap);
        assertEquals(CompactMap.UNORDERED, ordering, "Custom Map implementation should be reported as UNORDERED");
    }

//     @Test
//     void detectMapOrdering_propagatesIllegalArgumentExceptionMessage() {
//         // The test simply ensures that no unexpected exception is thrown for a normal map.
//         Map<Object, Object> badMap = mock(Map.class);
//         assertDoesNotThrow(() -> MapUtilities.detectMapOrdering(new HashMap<>()));
//     }

//     @Test
//     void detectMapOrdering_directCompactMap_returnsItsOrdering() {
//         CompactMap<?, ?> compactMap = mock(CompactMap.class);
//         when(compactMap.getOrdering()).thenReturn(CompactMap.INSERTION);
//         String ordering = MapUtilities.detectMapOrdering(compactMap);
//         assertEquals(CompactMap.INSERTION, ordering, "Direct CompactMap should return its own ordering");
//     }

//     @Test
//     void detectMapOrdering_underlyingCompactMap_returnsItsOrdering() throws Exception {
//         Map<String, String> dummyMap = new HashMap<>();
//         CompactMap<?, ?> underlyingCompact = mock(CompactMap.class);
//         when(underlyingCompact.getOrdering()).thenReturn(CompactMap.SORTED);
//         Method getUnderlyingMapMethod = MapUtilities.class.getDeclaredMethod("getUnderlyingMap", Map.class);
//         getUnderlyingMapMethod.setAccessible(true);
//         try (MockedStatic<MapUtilities> mocked = Mockito.mockStatic(MapUtilities.class, CALLS_REAL_METHODS)) {
//             mocked.when(() -> (Map) getUnderlyingMapMethod.invoke(null, dummyMap)).thenReturn(underlyingCompact);
//             String ordering = MapUtilities.detectMapOrdering(dummyMap);
//             assertEquals(CompactMap.SORTED, ordering, "When the underlying map is a CompactMap, its ordering should be returned");
//         }
//     }

    @Test
    void detectMapOrdering_customMap_returnsUnordered() {
        Map<String, String> customMap = new AbstractMap<>() {

            private final Map<String, String> delegate = new HashMap<>();

            @Override
            public Set<Entry<String, String>> entrySet() {
                return delegate.entrySet();
            }

            @Override
            public String put(String key, String value) {
                return delegate.put(key, value);
            }
        };
        customMap.put("a", "alpha");
        String ordering = MapUtilities.detectMapOrdering(customMap);
        assertEquals(CompactMap.UNORDERED, ordering, "Custom Map implementation should be reported as UNORDERED");
    }

//     @Test
//     void detectMapOrdering_directCompactMapThrowsIllegalArgumentException_wrapsIt() {
//         CompactMap<?, ?> badCompact = mock(CompactMap.class);
//         when(badCompact.getOrdering()).thenThrow(new IllegalArgumentException("bad ordering"));
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapUtilities.detectMapOrdering(badCompact));
//         assertTrue(ex.getMessage().startsWith("Cannot determine map ordering:"), "Exception message should be prefixed");
//         assertTrue(ex.getMessage().contains("bad ordering"), "Original exception message should be preserved");
//     }

//     @Test
//     void detectMapOrdering_underlyingCompactMapThrowsIllegalArgumentException_wrapsIt() throws Exception {
//         Map<String, String> dummyMap = new HashMap<>();
//         CompactMap<?, ?> badUnderlying = mock(CompactMap.class);
//         when(badUnderlying.getOrdering()).thenThrow(new IllegalArgumentException("invalid ordering"));
//         Method getUnderlyingMapMethod = MapUtilities.class.getDeclaredMethod("getUnderlyingMap", Map.class);
//         getUnderlyingMapMethod.setAccessible(true);
//         try (MockedStatic<MapUtilities> mocked = Mockito.mockStatic(MapUtilities.class, CALLS_REAL_METHODS)) {
//             mocked.when(() -> (Map) getUnderlyingMapMethod.invoke(null, dummyMap)).thenReturn(badUnderlying);
//             IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapUtilities.detectMapOrdering(dummyMap));
//             assertTrue(ex.getMessage().startsWith("Cannot determine map ordering:"), "Exception message should be prefixed");
//             assertTrue(ex.getMessage().contains("invalid ordering"), "Original exception message should be preserved");
//         }
//     }

//     @Test
//     void detectMapOrdering_underlyingMapThrowsNonIllegalArgumentException_propagates() throws Exception {
//         Map<String, String> dummyMap = new HashMap<>();
//         Method getUnderlyingMapMethod = MapUtilities.class.getDeclaredMethod("getUnderlyingMap", Map.class);
//         getUnderlyingMapMethod.setAccessible(true);
//         try (MockedStatic<MapUtilities> mocked = Mockito.mockStatic(MapUtilities.class, CALLS_REAL_METHODS)) {
//             mocked.when(() -> (Map) getUnderlyingMapMethod.invoke(null, dummyMap)).thenThrow(new NullPointerException("null underlying"));
//             NullPointerException ex = assertThrows(NullPointerException.class, () -> MapUtilities.detectMapOrdering(dummyMap));
//             assertEquals("null underlying", ex.getMessage(), "Original NullPointerException should propagate unchanged");
//         }
//     }

    @ParameterizedTest(name = "{2}")
    @MethodSource("unorderedMapProvider")
    void detectMapOrdering_variousMaps(ArgumentsHolder holder) {
        holder.map.put("k1", 1);
        holder.map.put("k2", 2);
        String ordering = MapUtilities.detectMapOrdering(holder.map);
        assertEquals(holder.expected, ordering);
    }
}