package com.cedarsoftware.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import static com.cedarsoftware.util.CompactMap.CASE_SENSITIVE;
import static com.cedarsoftware.util.CompactMap.COMPACT_SIZE;
import static com.cedarsoftware.util.CompactMap.MAP_TYPE;
import static com.cedarsoftware.util.CompactMap.ORDERING;
import static com.cedarsoftware.util.CompactMap.SINGLE_KEY;
import static com.cedarsoftware.util.CompactMap.UNORDERED;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CompactMap_getConfig_Test {

    /**
     * Helper subclass that pretends to be a {@code CaseInsensitiveMap}
     * but returns {@code null} from {@code getWrappedMap()}.
     */
    private static class NullWrappedCaseInsensitiveMap<K, V> extends CaseInsensitiveMap<K, V> {

        public NullWrappedCaseInsensitiveMap() {
            super(new HashMap<>());
        }

        @Override
        public Map<K, V> getWrappedMap() {
            // force the NPE path in CompactMap#getConfig()
            return null;
        }
    }

    @Test
    void defaultConfigurationIsReportedCorrectly() {
        // CompactMap with all defaults (no overrides)
        CompactMap<String, Object> map = new CompactMap<>();
        Map<String, Object> cfg = map.getConfig();
        // Verify the map is unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> cfg.put("any", "value"));
        // Expected defaults
        assertEquals(CompactMap.DEFAULT_COMPACT_SIZE, cfg.get(COMPACT_SIZE));
        // default is case‑sensitive
        assertEquals(true, cfg.get(CASE_SENSITIVE));
        // default ordering
        assertEquals(UNORDERED, cfg.get(ORDERING));
        assertEquals(CompactMap.DEFAULT_SINGLE_KEY, cfg.get(SINGLE_KEY));
        assertEquals(CompactMap.DEFAULT_MAP_TYPE, cfg.get(MAP_TYPE));
    }

    @Test
    void customConfigurationIsReflectedInConfigMap() {
        // Create an anonymous subclass that changes all configurable aspects
        CompactMap<String, Object> map = new CompactMap<String, Object>() {

            @Override
            protected int compactSize() {
                return 7;
            }

            @Override
            protected boolean isCaseInsensitive() {
                // makes CASE_SENSITIVE false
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
                // Return a TreeMap to exercise MAP_TYPE detection
                return new TreeMap<>();
            }
        };
        Map<String, Object> cfg = map.getConfig();
        // Verify unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> cfg.remove(CASE_SENSITIVE));
        // Verify each entry matches the overridden values
        assertEquals(7, cfg.get(COMPACT_SIZE));
        // because we are case‑insensitive
        assertEquals(false, cfg.get(CASE_SENSITIVE));
        assertEquals("sorted", cfg.get(ORDERING));
        assertEquals("uuid", cfg.get(SINGLE_KEY));
        assertEquals(TreeMap.class, cfg.get(MAP_TYPE));
    }

    @Test
    void configMapIsUnmodifiableEvenWhenUnderlyingMapIsCaseInsensitive() {
        // Use a CaseInsensitiveMap as the backing map (wrapped by CompactMap)
        CompactMap<String, Object> map = new CompactMap<String, Object>() {

            @Override
            protected Map<String, Object> getNewMap() {
                // Simulate the generated case‑insensitive map wrapper
                return new CaseInsensitiveMap<>(new LinkedHashMap<>());
            }
        };
        Map<String, Object> cfg = map.getConfig();
        // The MAP_TYPE entry should be the class of the wrapped map, not the wrapper
        assertEquals(LinkedHashMap.class, cfg.get(MAP_TYPE));
        // Ensure the config map cannot be altered
        assertThrows(UnsupportedOperationException.class, () -> cfg.clear());
    }

    // -----------------------------------------------------------------
    @Test
    void standardMapConfigurationValues() {
        CompactMap<String, Object> map = new CompactMap<String, Object>() {

            @Override
            protected int compactSize() {
                return 10;
            }

            @Override
            protected boolean isCaseInsensitive() {
                return false;
            }

            @Override
            protected String getOrdering() {
                return "insertion";
            }

            @Override
            protected String getSingleValueKey() {
                return "uid";
            }

            @Override
            protected Map<String, Object> getNewMap() {
                return new HashMap<>();
            }
        };
        Map<String, Object> cfg = map.getConfig();
        assertEquals(10, cfg.get(COMPACT_SIZE));
        assertEquals(true, cfg.get(CASE_SENSITIVE));
        assertEquals("insertion", cfg.get(ORDERING));
        assertEquals("uid", cfg.get(SINGLE_KEY));
        assertEquals(HashMap.class, cfg.get(MAP_TYPE));
    }

    @Test
    void standardMapConfigurationIsUnmodifiable() {
        CompactMap<String, Object> map = new CompactMap<String, Object>() {

            @Override
            protected Map<String, Object> getNewMap() {
                return new HashMap<>();
            }
        };
        Map<String, Object> cfg = map.getConfig();
        assertThrows(UnsupportedOperationException.class, () -> cfg.put("x", "y"));
    }

    // -----------------------------------------------------------------
    @Test
    void caseInsensitiveMapConfigurationValues() {
        CompactMap<String, Object> map = new CompactMap<String, Object>() {

            @Override
            protected int compactSize() {
                return 25;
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
                return "key";
            }

            @Override
            protected Map<String, Object> getNewMap() {
                return new CaseInsensitiveMap<>(new LinkedHashMap<>());
            }
        };
        Map<String, Object> cfg = map.getConfig();
        assertEquals(25, cfg.get(COMPACT_SIZE));
        assertEquals(false, cfg.get(CASE_SENSITIVE));
        assertEquals("sorted", cfg.get(ORDERING));
        assertEquals("key", cfg.get(SINGLE_KEY));
        assertEquals(LinkedHashMap.class, cfg.get(MAP_TYPE));
    }

    @Test
    void caseInsensitiveMapConfigurationIsUnmodifiable() {
        CompactMap<String, Object> map = new CompactMap<String, Object>() {

            @Override
            protected Map<String, Object> getNewMap() {
                return new CaseInsensitiveMap<>(new LinkedHashMap<>());
            }
        };
        Map<String, Object> cfg = map.getConfig();
        assertThrows(UnsupportedOperationException.class, () -> cfg.put("any", "value"));
    }

    // -----------------------------------------------------------------
    @Test
    void reverseOrderingConfigurationValues() {
        CompactMap<String, Object> map = new CompactMap<String, Object>() {

            @Override
            protected int compactSize() {
                return 15;
            }

            @Override
            protected boolean isCaseInsensitive() {
                return false;
            }

            @Override
            protected String getOrdering() {
                return "reverse";
            }

            @Override
            protected String getSingleValueKey() {
                return "uid";
            }

            @Override
            protected Map<String, Object> getNewMap() {
                return new LinkedHashMap<>();
            }
        };
        Map<String, Object> cfg = map.getConfig();
        assertEquals(15, cfg.get(COMPACT_SIZE));
        assertEquals(true, cfg.get(CASE_SENSITIVE));
        assertEquals("reverse", cfg.get(ORDERING));
        assertEquals("uid", cfg.get(SINGLE_KEY));
        assertEquals(LinkedHashMap.class, cfg.get(MAP_TYPE));
    }

    @Test
    void reverseOrderingConfigurationIsUnmodifiable() {
        CompactMap<String, Object> map = new CompactMap<String, Object>() {

            @Override
            protected Map<String, Object> getNewMap() {
                return new LinkedHashMap<>();
            }
        };
        Map<String, Object> cfg = map.getConfig();
        assertThrows(UnsupportedOperationException.class, () -> cfg.put("k", "v"));
    }

    // -----------------------------------------------------------------
    @Test
    void treeMapSortedConfigurationValues() {
        CompactMap<String, Object> map = new CompactMap<String, Object>() {

            @Override
            protected int compactSize() {
                return 30;
            }

            @Override
            protected boolean isCaseInsensitive() {
                return false;
            }

            @Override
            protected String getOrdering() {
                return "sorted";
            }

            @Override
            protected String getSingleValueKey() {
                return "key";
            }

            @Override
            protected Map<String, Object> getNewMap() {
                return new TreeMap<>();
            }
        };
        Map<String, Object> cfg = map.getConfig();
        assertEquals(30, cfg.get(COMPACT_SIZE));
        assertEquals(true, cfg.get(CASE_SENSITIVE));
        assertEquals("sorted", cfg.get(ORDERING));
        assertEquals("key", cfg.get(SINGLE_KEY));
        assertEquals(TreeMap.class, cfg.get(MAP_TYPE));
    }

    @Test
    void treeMapSortedConfigurationIsUnmodifiable() {
        CompactMap<String, Object> map = new CompactMap<String, Object>() {

            @Override
            protected Map<String, Object> getNewMap() {
                return new TreeMap<>();
            }
        };
        Map<String, Object> cfg = map.getConfig();
        assertThrows(UnsupportedOperationException.class, () -> cfg.put("a", "b"));
    }

    // -----------------------------------------------------------------
    @Test
    void concurrentHashMapConfigurationValues() {
        CompactMap<String, Object> map = new CompactMap<String, Object>() {

            @Override
            protected int compactSize() {
                return 40;
            }

            @Override
            protected boolean isCaseInsensitive() {
                return false;
            }

            @Override
            protected String getOrdering() {
                return "insertion";
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }

            @Override
            protected Map<String, Object> getNewMap() {
                return new ConcurrentHashMap<>();
            }
        };
        Map<String, Object> cfg = map.getConfig();
        assertEquals(40, cfg.get(COMPACT_SIZE));
        assertEquals(true, cfg.get(CASE_SENSITIVE));
        assertEquals("insertion", cfg.get(ORDERING));
        assertEquals("id", cfg.get(SINGLE_KEY));
        assertEquals(ConcurrentHashMap.class, cfg.get(MAP_TYPE));
    }

    @Test
    void concurrentHashMapConfigurationIsUnmodifiable() {
        CompactMap<String, Object> map = new CompactMap<String, Object>() {

            @Override
            protected Map<String, Object> getNewMap() {
                return new ConcurrentHashMap<>();
            }
        };
        Map<String, Object> cfg = map.getConfig();
        assertThrows(UnsupportedOperationException.class, () -> cfg.put("x", "y"));
    }

//     @Test
//     void enumMapConfigurationValues() {
//         CompactMap<String, Object> map = new CompactMap<String, Object>() {
// 
//             @Override
//             protected int compactSize() {
//                 return 20;
//             }
// 
//             @Override
//             protected boolean isCaseInsensitive() {
//                 return false;
//             }
// 
//             @Override
//             protected String getOrdering() {
//                 return "insertion";
//             }
// 
//             @Override
//             protected String getSingleValueKey() {
//                 return "enumKey";
//             }
// 
//             @Override
//             protected Map<String, Object> getNewMap() {
//                 return new EnumMap<>(Day.class);
//             }
//         };
//         Map<String, Object> cfg = map.getConfig();
//         assertEquals(20, cfg.get(COMPACT_SIZE));
//         assertEquals(true, cfg.get(CASE_SENSITIVE));
//         assertEquals("insertion", cfg.get(ORDERING));
//         assertEquals("enumKey", cfg.get(SINGLE_KEY));
//         assertEquals(EnumMap.class, cfg.get(MAP_TYPE));
//     }

//     @Test
//     void enumMapConfigurationIsUnmodifiable() {
//         CompactMap<String, Object> map = new CompactMap<String, Object>() {
// 
//             @Override
//             protected Map<String, Object> getNewMap() {
//                 return new EnumMap<>(Day.class);
//             }
//         };
//         Map<String, Object> cfg = map.getConfig();
//         assertThrows(UnsupportedOperationException.class, () -> cfg.put("k", "v"));
//     }

    // -----------------------------------------------------------------
    @Test
    void nullSingleKeyConfigurationValues() {
        CompactMap<String, Object> map = new CompactMap<String, Object>() {

            @Override
            protected int compactSize() {
                return 12;
            }

            @Override
            protected boolean isCaseInsensitive() {
                return false;
            }

            @Override
            protected String getOrdering() {
                return "insertion";
            }

            @Override
            protected String getSingleValueKey() {
                return null;
            }

            @Override
            protected Map<String, Object> getNewMap() {
                return new HashMap<>();
            }
        };
        Map<String, Object> cfg = map.getConfig();
        assertEquals(12, cfg.get(COMPACT_SIZE));
        assertEquals(true, cfg.get(CASE_SENSITIVE));
        assertEquals("insertion", cfg.get(ORDERING));
        assertNull(cfg.get(SINGLE_KEY));
        assertEquals(HashMap.class, cfg.get(MAP_TYPE));
    }

    @Test
    void nullSingleKeyConfigurationIsUnmodifiable() {
        CompactMap<String, Object> map = new CompactMap<String, Object>() {

            @Override
            protected Map<String, Object> getNewMap() {
                return new HashMap<>();
            }
        };
        Map<String, Object> cfg = map.getConfig();
        assertThrows(UnsupportedOperationException.class, () -> cfg.put("any", "value"));
    }

    // -----------------------------------------------------------------
    @Test
    void caseInsensitiveMapWrappingTreeMapConfigurationValues() {
        CompactMap<String, Object> map = new CompactMap<String, Object>() {

            @Override
            protected int compactSize() {
                return 25;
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
                return "key";
            }

            @Override
            protected Map<String, Object> getNewMap() {
                return new CaseInsensitiveMap<>(new TreeMap<>());
            }
        };
        Map<String, Object> cfg = map.getConfig();
        assertEquals(25, cfg.get(COMPACT_SIZE));
        assertEquals(false, cfg.get(CASE_SENSITIVE));
        assertEquals("sorted", cfg.get(ORDERING));
        assertEquals("key", cfg.get(SINGLE_KEY));
        assertEquals(TreeMap.class, cfg.get(MAP_TYPE));
    }

    @Test
    void caseInsensitiveMapWrappingTreeMapIsUnmodifiable() {
        CompactMap<String, Object> map = new CompactMap<String, Object>() {

            @Override
            protected Map<String, Object> getNewMap() {
                return new CaseInsensitiveMap<>(new TreeMap<>());
            }
        };
        Map<String, Object> cfg = map.getConfig();
        assertThrows(UnsupportedOperationException.class, () -> cfg.put("x", "y"));
    }

    @Test
    void caseInsensitiveMapWithNullWrappedMapThrowsNPE() {
        CompactMap<String, Object> map = new CompactMap<String, Object>() {

            @Override
            protected Map<String, Object> getNewMap() {
                return new NullWrappedCaseInsensitiveMap<>();
            }
        };
        assertThrows(NullPointerException.class, map::getConfig);
    }
}