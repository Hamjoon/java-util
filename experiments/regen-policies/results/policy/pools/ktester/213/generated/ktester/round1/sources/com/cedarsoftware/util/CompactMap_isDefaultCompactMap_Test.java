package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CompactMap_isDefaultCompactMap_Test {

    /* -------------------------------------------------------------
     * 11. Backing map is a subclass of HashMap – should be false
     * ------------------------------------------------------------- */
    static class MyHashMap<K, V> extends HashMap<K, V> {
        // No extra behaviour; just a distinct subclass
    }

    private static Stream<Arguments> orderingProvider() {
        return Stream.of(// default
        Arguments.of("unordered", true), Arguments.of("sorted", false), Arguments.of("UNORDERED", false), Arguments.of(null, false));
    }

    /* -------------------------------------------------------------
     *  1. Default configuration – should be true
     * ------------------------------------------------------------- */
    @Test
    void defaultCompactMap_isDefaultCompactMap_returnsTrue() {
        CompactMap<String, Object> map = new CompactMap<>();
        assertTrue(map.isDefaultCompactMap(), "A CompactMap created with the default builder should be recognised as the default configuration");
    }

    /* -------------------------------------------------------------
     *  2. Different compactSize – should be false
     * ------------------------------------------------------------- */
    @Test
    void whenCompactSizeIsNotDefault_isDefaultCompactMap_returnsFalse() {
        CompactMap<String, Object> map = new CompactMap<String, Object>() {

            @Override
            protected int compactSize() {
                // not the default 50
                return 100;
            }
        };
        assertFalse(map.isDefaultCompactMap(), "Changing compactSize() away from the default must cause isDefaultCompactMap() to return false");
    }

    /* -------------------------------------------------------------
     *  3. Case‑insensitive configuration – should be false
     * ------------------------------------------------------------- */
    @Test
    void whenCaseInsensitive_isDefaultCompactMap_returnsFalse() {
        CompactMap<String, Object> map = new CompactMap<String, Object>() {

            @Override
            protected boolean isCaseInsensitive() {
                // default is false (case‑sensitive)
                return true;
            }
        };
        assertFalse(map.isDefaultCompactMap(), "A case‑insensitive map is not the default configuration");
    }

    /* -------------------------------------------------------------
     *  4. Ordering not “unordered” – should be false
     * ------------------------------------------------------------- */
    @Test
    void whenOrderingIsSorted_isDefaultCompactMap_returnsFalse() {
        CompactMap<String, Object> map = new CompactMap<String, Object>() {

            @Override
            protected String getOrdering() {
                // default is "unordered"
                return "sorted";
            }
        };
        assertFalse(map.isDefaultCompactMap(), "A map with ordering other than \"unordered\" must not be considered the default");
    }

    /* -------------------------------------------------------------
     *  5. Different single‑value key – should be false
     * ------------------------------------------------------------- */
    @Test
    void whenSingleValueKeyDiffers_isDefaultCompactMap_returnsFalse() {
        CompactMap<String, Object> map = new CompactMap<String, Object>() {

            @Override
            protected String getSingleValueKey() {
                // default is "id"
                return "uuid";
            }
        };
        assertFalse(map.isDefaultCompactMap(), "A map whose single‑value key differs from the default must return false");
    }

    /* -------------------------------------------------------------
     *  6. Backing map type not HashMap – should be false
     * ------------------------------------------------------------- */
    @Test
    void whenBackingMapIsNotHashMap_isDefaultCompactMap_returnsFalse() {
        CompactMap<String, Object> map = new CompactMap<String, Object>() {

            @Override
            protected Map<String, Object> getNewMap() {
                // Return a LinkedHashMap instead of the default HashMap
                return new LinkedHashMap<>();
            }
        };
        assertFalse(map.isDefaultCompactMap(), "A map that uses a backing map other than HashMap must not be considered the default");
    }

    /* -------------------------------------------------------------
     *  7. Combination of multiple non‑default settings – still false
     * ------------------------------------------------------------- */
    @Test
    void whenMultipleSettingsAreNonDefault_isDefaultCompactMap_returnsFalse() {
        CompactMap<String, Object> map = new CompactMap<String, Object>() {

            @Override
            protected int compactSize() {
                return 75;
            }

            @Override
            protected boolean isCaseInsensitive() {
                return true;
            }

            @Override
            protected String getOrdering() {
                return "sorted";
            }

            @Override
            protected String getSingleValueKey() {
                return "uuid";
            }

            @Override
            protected Map<String, Object> getNewMap() {
                return new LinkedHashMap<>();
            }
        };
        assertFalse(map.isDefaultCompactMap(), "If any configuration deviates from the defaults, isDefaultCompactMap() must return false");
    }

    /* -------------------------------------------------------------
     *  8. Upper‑case ordering string – should be false
     * ------------------------------------------------------------- */
    @Test
    void whenOrderingIsUpperCaseUnordered_isDefaultCompactMap_returnsFalse() {
        CompactMap<String, Object> map = new CompactMap<String, Object>() {

            @Override
            protected String getOrdering() {
                // case‑sensitive check fails
                return "UNORDERED";
            }
        };
        assertFalse(map.isDefaultCompactMap(), "Ordering string \"UNORDERED\" (upper‑case) must not be considered the default \"unordered\"");
    }

    /* -------------------------------------------------------------
     *  9. Null ordering – should be false
     * ------------------------------------------------------------- */
    @Test
    void whenOrderingIsNull_isDefaultCompactMap_returnsFalse() {
        CompactMap<String, Object> map = new CompactMap<String, Object>() {

            @Override
            protected String getOrdering() {
                // null comparison fails
                return null;
            }
        };
        assertFalse(map.isDefaultCompactMap(), "Null ordering should cause isDefaultCompactMap() to return false");
    }

    /* -------------------------------------------------------------
     * 10. Null single‑value key – should be false
     * ------------------------------------------------------------- */
    @Test
    void whenSingleValueKeyIsNull_isDefaultCompactMap_returnsFalse() {
        CompactMap<String, Object> map = new CompactMap<String, Object>() {

            @Override
            protected String getSingleValueKey() {
                // DEFAULT_SINGLE_KEY.equals(null) => false
                return null;
            }
        };
        assertFalse(map.isDefaultCompactMap(), "A null single‑value key must cause isDefaultCompactMap() to return false");
    }

    @Test
    void whenBackingMapIsSubclassOfHashMap_isDefaultCompactMap_returnsFalse() {
        CompactMap<String, Object> map = new CompactMap<String, Object>() {

            @Override
            protected Map<String, Object> getNewMap() {
                return new MyHashMap<>();
            }
        };
        assertFalse(map.isDefaultCompactMap(), "A subclass of HashMap does not satisfy the exact class equality check");
    }

    /* -------------------------------------------------------------
     * 12. Backing map is null – expect NullPointerException
     * ------------------------------------------------------------- */
    @Test
    void whenBackingMapIsNull_isDefaultCompactMap_throwsNPE() {
        CompactMap<String, Object> map = new CompactMap<String, Object>() {

            @Override
            protected Map<String, Object> getNewMap() {
                // will cause NPE on getClass()
                return null;
            }
        };
        assertThrows(NullPointerException.class, map::isDefaultCompactMap, "A null backing map should cause a NullPointerException");
    }

    /* -------------------------------------------------------------
     * 13. Extra unrelated configuration entries – should still be true
     * ------------------------------------------------------------- */
    @Test
    void whenConfigHasExtraEntries_isDefaultCompactMap_returnsTrue() {
        // Start with a default map, then add unrelated config via withConfig()
        CompactMap<String, Object> defaultMap = new CompactMap<>();
        Map<String, Object> extraConfig = new HashMap<>();
        // unrelated entry
        extraConfig.put("foo", "bar");
        CompactMap<String, Object> map = defaultMap.withConfig(extraConfig);
        assertTrue(map.isDefaultCompactMap(), "Extra unrelated configuration entries must not affect the default check");
    }

    /* -------------------------------------------------------------
     * 14. Empty configuration map – should still be true
     * ------------------------------------------------------------- */
    @Test
    void whenConfigIsEmpty_isDefaultCompactMap_returnsTrue() {
        CompactMap<String, Object> defaultMap = new CompactMap<>();
        CompactMap<String, Object> map = defaultMap.withConfig(Collections.emptyMap());
        assertTrue(map.isDefaultCompactMap(), "An empty configuration map should leave the map in its default state");
    }

    /* -------------------------------------------------------------
     * 15. Exceptions thrown by overridden configuration methods
     * ------------------------------------------------------------- */
    @Test
    void whenCompactSizeThrowsException_isDefaultCompactMap_propagatesException() {
        CompactMap<String, Object> map = new CompactMap<String, Object>() {

            @Override
            protected int compactSize() {
                throw new NullPointerException("compactSize failure");
            }
        };
        assertThrows(NullPointerException.class, map::isDefaultCompactMap, "Exception from compactSize() must propagate");
    }

    @Test
    void whenIsCaseInsensitiveThrowsException_isDefaultCompactMap_propagatesException() {
        CompactMap<String, Object> map = new CompactMap<String, Object>() {

            @Override
            protected boolean isCaseInsensitive() {
                throw new NullPointerException("isCaseInsensitive failure");
            }
        };
        assertThrows(NullPointerException.class, map::isDefaultCompactMap, "Exception from isCaseInsensitive() must propagate");
    }

    @Test
    void whenGetOrderingThrowsException_isDefaultCompactMap_propagatesException() {
        CompactMap<String, Object> map = new CompactMap<String, Object>() {

            @Override
            protected String getOrdering() {
                throw new NullPointerException("getOrdering failure");
            }
        };
        assertThrows(NullPointerException.class, map::isDefaultCompactMap, "Exception from getOrdering() must propagate");
    }

    @Test
    void whenGetSingleValueKeyThrowsException_isDefaultCompactMap_propagatesException() {
        CompactMap<String, Object> map = new CompactMap<String, Object>() {

            @Override
            protected String getSingleValueKey() {
                throw new NullPointerException("getSingleValueKey failure");
            }
        };
        assertThrows(NullPointerException.class, map::isDefaultCompactMap, "Exception from getSingleValueKey() must propagate");
    }

    @Test
    void whenGetNewMapThrowsException_isDefaultCompactMap_propagatesException() {
        CompactMap<String, Object> map = new CompactMap<String, Object>() {

            @Override
            protected Map<String, Object> getNewMap() {
                throw new IllegalStateException("getNewMap failure");
            }
        };
        assertThrows(IllegalStateException.class, map::isDefaultCompactMap, "Exception from getNewMap() must propagate");
    }

    /* -------------------------------------------------------------
     * 16. Parameterized test for ordering variations (optional)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] ordering=''{0}'' → expected={1}")
    @MethodSource("orderingProvider")
    void orderingVariations(String ordering, boolean expected) {
        CompactMap<String, Object> map = new CompactMap<String, Object>() {

            @Override
            protected String getOrdering() {
                return ordering;
            }
        };
        assertEquals(expected, map.isDefaultCompactMap(), "Ordering='" + ordering + "' should result in " + expected);
    }
}
