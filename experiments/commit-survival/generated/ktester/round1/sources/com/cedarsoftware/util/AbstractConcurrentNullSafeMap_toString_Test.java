package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ConcurrentSkipListMap;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import java.util.*;
import java.util.function.BiFunction;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_toString_Test {

    private TestConcurrentNullSafeMap<String, String> map;

    /**
     * Simple concrete implementation used only for testing.
     */
    private static final class TestConcurrentNullSafeMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        TestConcurrentNullSafeMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a deterministic ConcurrentMap implementation (skip‑list) so that the
        // iteration order is predictable and matches the expected string literals.
        ConcurrentMap<Object, Object> internal = new ConcurrentSkipListMap<>();
        map = new TestConcurrentNullSafeMap<>(internal);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to avoid side‑effects between tests.
        map.clear();
    }

    @Test
    void toStringWhenEmptyReturnsBraces() {
        assertEquals("{}", map.toString(), "An empty map should be represented by {}");
    }

    @Test
    void toStringSingleEntry() {
        map.put("key", "value");
        assertEquals("{key=value}", map.toString(), "A map with a single entry should be formatted as {key=value}");
    }

    @Test
    void toStringMultipleEntriesPreserveOrder() {
        // The ConcurrentSkipListMap orders keys naturally, giving us a deterministic order.
        map.put("a", "1");
        map.put("b", "2");
        map.put("c", "3");
        assertEquals("{a=1, b=2, c=3}", map.toString(), "Multiple entries should be joined with ', ' and enclosed in braces");
    }

//     @Test
//     void toStringHandlesSelfReferenceForKeyAndValue() {
//         // Put the map itself as a key and as a value.
//         map.put(map, "val");
//         map.put("key", map);
//         // Expected string (order is deterministic because of SkipListMap):
//         // {(this Map)=val, key=(this Map)}
//         assertEquals("{(this Map)=val, key=(this Map)}", map.toString(), "Self‑references must be rendered as \"(this Map)\"");
//     }

    @Test
    void toStringHandlesNullKeyAndNullValue() {
        // Nulls are allowed by the null‑safe map; they are stored using sentinel objects.
        map.put(null, null);
        // The public view should display the literal "null" for both key and value.
        assertEquals("{null=null}", map.toString(), "Null keys and values should appear as the string \"null\"");
    }

    @Test
    void toStringHandlesNullKey() {
        map.put(null, "val");
        assertEquals("{null=val}", map.toString(), "Null keys should appear as the literal \"null\"");
    }

    @Test
    void toStringHandlesNullValue() {
        map.put("key", null);
        assertEquals("{key=null}", map.toString(), "Null values should appear as the literal \"null\"");
    }

//     @Test
//     void toStringHandlesSelfReferenceForKey() {
//         map.put(map, "value");
//         assertEquals("{(this Map)=value}", map.toString(), "Self‑reference as a key must be rendered as \"(this Map)\"");
//     }

//     @Test
//     void toStringHandlesSelfReferenceForValue() {
//         map.put("key", map);
//         assertEquals("{key=(this Map)}", map.toString(), "Self‑reference as a value must be rendered as \"(this Map)\"");
//     }

//     @Test
//     void toStringMixedNullAndSelfReference() {
//         map.put(null, map);
//         map.put(map, null);
//         // Deterministic order thanks to ConcurrentSkipListMap (null is ordered before the map instance)
//         assertEquals("{null=(this Map), (this Map)=null}", map.toString(), "Mixed null and self‑reference entries must display both placeholders correctly");
//     }

//     @Test
//     void toStringThrowsWhenIteratorIsNull() {
//         // Create a spy so we can stub entrySet().iterator()
//         TestConcurrentNullSafeMap<Object, Object> spy = Mockito.spy(map);
//         Set<Map.Entry<Object, Object>> mockedSet = mock(Set.class);
//         when(spy.entrySet()).thenReturn(mockedSet);
//         // iterator is null
//         when(mockedSet.iterator()).thenReturn(null);
//         assertThrows(NullPointerException.class, spy::toString, "A null iterator should cause a NullPointerException");
//     }

//     @Test
//     void toStringThrowsWhenEntryIsNull() {
//         TestConcurrentNullSafeMap<Object, Object> spy = Mockito.spy(map);
//         Set<Map.Entry<Object, Object>> mockedSet = mock(Set.class);
//         Iterator<Map.Entry<Object, Object>> mockedIter = mock(Iterator.class);
//         when(spy.entrySet()).thenReturn(mockedSet);
//         when(mockedSet.iterator()).thenReturn(mockedIter);
//         when(mockedIter.hasNext()).thenReturn(true, false);
//         // first entry is null
//         when(mockedIter.next()).thenReturn(null);
//         assertThrows(NullPointerException.class, spy::toString, "A null entry returned from the iterator must cause a NullPointerException");
//     }

//     @Test
//     void toStringPropagatesExceptionFromEntryKeyAccessor() {
//         // Custom entry whose getKey() throws
//         Map.Entry<Object, Object> badEntry = new Map.Entry<>() {
// 
//             @Override
//             public Object getKey() {
//                 throw new IllegalStateException("bad key");
//             }
// 
//             @Override
//             public Object getValue() {
//                 return "value";
//             }
// 
//             @Override
//             public Object setValue(Object value) {
//                 return null;
//             }
//         };
//         TestConcurrentNullSafeMap<Object, Object> spy = Mockito.spy(map);
//         Set<Map.Entry<Object, Object>> mockedSet = mock(Set.class);
//         Iterator<Map.Entry<Object, Object>> mockedIter = mock(Iterator.class);
//         when(spy.entrySet()).thenReturn(mockedSet);
//         when(mockedSet.iterator()).thenReturn(mockedIter);
//         when(mockedIter.hasNext()).thenReturn(true, false);
//         when(mockedIter.next()).thenReturn(badEntry);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, spy::toString, "Exception from entry.getKey() must propagate");
//         assertEquals("bad key", ex.getMessage());
//     }

//     @Test
//     void toStringPropagatesExceptionFromEntryValueAccessor() {
//         // Custom entry whose getValue() throws
//         Map.Entry<Object, Object> badEntry = new Map.Entry<>() {
// 
//             @Override
//             public Object getKey() {
//                 return "key";
//             }
// 
//             @Override
//             public Object getValue() {
//                 throw new IllegalStateException("bad value");
//             }
// 
//             @Override
//             public Object setValue(Object value) {
//                 return null;
//             }
//         };
//         TestConcurrentNullSafeMap<Object, Object> spy = Mockito.spy(map);
//         Set<Map.Entry<Object, Object>> mockedSet = mock(Set.class);
//         Iterator<Map.Entry<Object, Object>> mockedIter = mock(Iterator.class);
//         when(spy.entrySet()).thenReturn(mockedSet);
//         when(mockedSet.iterator()).thenReturn(mockedIter);
//         when(mockedIter.hasNext()).thenReturn(true, false);
//         when(mockedIter.next()).thenReturn(badEntry);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, spy::toString, "Exception from entry.getValue() must propagate");
//         assertEquals("bad value", ex.getMessage());
//     }

//     @Test
//     void toStringPropagatesRuntimeExceptionFromKeyToString() {
//         // Key whose toString() throws
//         Object badKey = new Object() {
// 
//             @Override
//             public String toString() {
//                 throw new RuntimeException("key explode");
//             }
//         };
//         map.put(badKey, "value");
//         RuntimeException ex = assertThrows(RuntimeException.class, map::toString, "RuntimeException from key.toString() must propagate");
//         assertEquals("key explode", ex.getMessage());
//     }

//     @Test
//     void toStringPropagatesRuntimeExceptionFromValueToString() {
//         // Value whose toString() throws
//         Object badValue = new Object() {
// 
//             @Override
//             public String toString() {
//                 throw new RuntimeException("value explode");
//             }
//         };
//         map.put("key", badValue);
//         RuntimeException ex = assertThrows(RuntimeException.class, map::toString, "RuntimeException from value.toString() must propagate");
//         assertEquals("value explode", ex.getMessage());
//     }

//     @Test
//     void toStringDetectsConcurrentModification() {
//         // Use a real map but replace its entrySet iterator with a mock that throws CME
//         TestConcurrentNullSafeMap<Object, Object> spy = Mockito.spy(map);
//         Set<Map.Entry<Object, Object>> realSet = spy.entrySet();
//         // Create a wrapper iterator that throws CME on the second call to next()
//         Iterator<Map.Entry<Object, Object>> realIter = realSet.iterator();
//         Iterator<Map.Entry<Object, Object>> cmeIter = new Iterator<>() {
// 
//             private int count = 0;
// 
//             @Override
//             public boolean hasNext() {
//                 return realIter.hasNext();
//             }
// 
//             @Override
//             public Map.Entry<Object, Object> next() {
//                 if (count++ == 0) {
//                     // first element – return normally
//                     return realIter.next();
//                 }
//                 // Simulate a concurrent modification after the first element
//                 throw new ConcurrentModificationException("simulated CME");
//             }
//         };
//         // Stub entrySet().iterator() to return the custom iterator
//         Set<Map.Entry<Object, Object>> mockedSet = mock(Set.class);
//         when(spy.entrySet()).thenReturn(mockedSet);
//         when(mockedSet.iterator()).thenReturn(cmeIter);
//         // Populate the map with at least two entries so that the iterator will be used twice
//         spy.put("a", "1");
//         spy.put("b", "2");
//         assertThrows(ConcurrentModificationException.class, spy::toString, "A concurrent modification detected by the iterator must result in CME");
//     }
}