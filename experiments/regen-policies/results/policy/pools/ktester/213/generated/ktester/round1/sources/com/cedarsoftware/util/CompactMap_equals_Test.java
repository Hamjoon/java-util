package com.cedarsoftware.util;

import org.junit.jupiter.api.*;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class CompactMap_equals_Test{

    /* ---------------------------------------------------------------------- */
    /*  No special global or per‑test resources are required for these tests. */
    /* ---------------------------------------------------------------------- */

    @BeforeAll
    static void setupBeforeAll() {
        // No global fixtures needed
    }

    @BeforeEach
    void setupBeforeEach() {
        // No per‑test fixtures needed
    }

    @AfterEach
    void teardownAfterEach() {
        // No cleanup required
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup required
    }

    /* ---------------------------------------------------------------------- */
    /*  1. Reflexive equality – same instance                                            */
    /* ---------------------------------------------------------------------- */
    @Test
    void equalsSameInstance() {
        CompactMap<String, Integer> map = new CompactMap<>() {
            @Override
            protected int compactSize() { return 3; }
            @Override
            protected Map<String, Integer> getNewMap() { return new LinkedHashMap<>(); }
        };
        map.put("a", 1);
        assertTrue(map.equals(map), "Map should be equal to itself");
    }

    /* ---------------------------------------------------------------------- */
    /*  2. Non‑Map argument                                                          */
    /* ---------------------------------------------------------------------- */
    @Test
    void equalsNonMapArgument() {
        CompactMap<String, Integer> map = new CompactMap<>() {
            @Override
            protected int compactSize() { return 3; }
            @Override
            protected Map<String, Integer> getNewMap() { return new LinkedHashMap<>(); }
        };
        map.put("x", 42);
        assertFalse(map.equals("not a map"), "Equality with a non‑Map must be false");
    }

    /* ---------------------------------------------------------------------- */
    /*  3. Empty maps (both empty)                                                  */
    /* ---------------------------------------------------------------------- */
    @Test
    void equalsBothEmpty() {
        CompactMap<String, String> compact = new CompactMap<>() {
            @Override
            protected int compactSize() { return 4; }
            @Override
            protected Map<String, String> getNewMap() { return new LinkedHashMap<>(); }
        };
        Map<String, String> javaMap = new HashMap<>();
        assertTrue(compact.equals(javaMap), "Two empty maps must be equal");
    }

    /* ---------------------------------------------------------------------- */
    /*  4. Size mismatch – one map empty, the other not                              */
    /* ---------------------------------------------------------------------- */
    @Test
    void equalsSizeMismatch() {
        CompactMap<String, Integer> compact = new CompactMap<>() {
            @Override
            protected int compactSize() { return 4; }
            @Override
            protected Map<String, Integer> getNewMap() { return new LinkedHashMap<>(); }
        };
        compact.put("k", 1);
        Map<String, Integer> empty = new HashMap<>();
        assertFalse(compact.equals(empty), "Maps with different sizes must not be equal");
    }

    /* ---------------------------------------------------------------------- */
    /*  5. Compact array storage (size 2‑compactSize) – equal content               */
    /* ---------------------------------------------------------------------- */
    @Test
    void equalsCompactArrayStorage() {
        // compactSize = 5, we will add 2 entries → internal val is Object[]
        CompactMap<String, String> compact = new CompactMap<>() {
            @Override
            protected int compactSize() { return 5; }
            @Override
            protected Map<String, String> getNewMap() { return new LinkedHashMap<>(); }
        };
        compact.put("one", "1");
        compact.put("two", "2");

        Map<String, String> other = new HashMap<>();
        other.put("one", "1");
        other.put("two", "2");

        assertTrue(compact.equals(other), "Compact array storage should compare equal to a regular map with same entries");
    }

    @Test
    void equalsCompactArrayStorageDifferentValue() {
        CompactMap<String, String> compact = new CompactMap<>() {
            @Override
            protected int compactSize() { return 5; }
            @Override
            protected Map<String, String> getNewMap() { return new LinkedHashMap<>(); }
        };
        compact.put("one", "1");
        compact.put("two", "2");

        Map<String, String> other = new HashMap<>();
        other.put("one", "1");
        other.put("two", "DIFFERENT");

        assertFalse(compact.equals(other), "Maps with differing values must not be equal");
    }

    @Test
    void equalsCompactArrayStorageNullValues() {
        CompactMap<String, String> compact = new CompactMap<>() {
            @Override
            protected int compactSize() { return 5; }
            @Override
            protected Map<String, String> getNewMap() { return new LinkedHashMap<>(); }
        };
        compact.put("k1", null);
        compact.put("k2", "v2");

        Map<String, String> other = new HashMap<>();
        other.put("k1", null);
        other.put("k2", "v2");

        assertTrue(compact.equals(other), "Null values should be handled correctly");
    }

    /* ---------------------------------------------------------------------- */
    /*  6. Backing map storage (size > compactSize) – equal content                 */
    /* ---------------------------------------------------------------------- */
    @Test
    void equalsBackingMapStorage() {
        // compactSize = 2, we will add 3 entries → internal val becomes a Map
        CompactMap<String, Integer> compact = new CompactMap<>() {
            @Override
            protected int compactSize() { return 2; }
            @Override
            protected Map<String, Integer> getNewMap() { return new LinkedHashMap<>(); }
        };
        compact.put("a", 1);
        compact.put("b", 2);
        compact.put("c", 3);

        Map<String, Integer> other = new HashMap<>();
        other.put("a", 1);
        other.put("b", 2);
        other.put("c", 3);

        assertTrue(compact.equals(other), "Backing map storage should compare equal to a regular map with same entries");
    }

    @Test
    void equalsBackingMapStorageMissingKey() {
        CompactMap<String, Integer> compact = new CompactMap<>() {
            @Override
            protected int compactSize() { return 2; }
            @Override
            protected Map<String, Integer> getNewMap() { return new LinkedHashMap<>(); }
        };
        compact.put("x", 10);
        compact.put("y", 20);
        compact.put("z", 30);

        Map<String, Integer> other = new HashMap<>();
        other.put("x", 10);
        other.put("y", 20); // missing "z"

        assertFalse(compact.equals(other), "Maps with missing keys must not be equal");
    }

    /* ---------------------------------------------------------------------- */
    /*  7. Single‑entry case – falls back to entrySet comparison                  */
    /* ---------------------------------------------------------------------- */
    @Test
    void equalsSingleEntry() {
        CompactMap<String, String> compact = new CompactMap<>() {
            @Override
            protected int compactSize() { return 4; }
            @Override
            protected Map<String, String> getNewMap() { return new LinkedHashMap<>(); }
        };
        compact.put("only", "value");

        Map<String, String> other = new HashMap<>();
        other.put("only", "value");

        assertTrue(compact.equals(other), "Single‑entry maps should be equal when entry sets match");
    }

    @Test
    void equalsSingleEntryDifferentKey() {
        CompactMap<String, String> compact = new CompactMap<>() {
            @Override
            protected int compactSize() { return 4; }
            @Override
            protected Map<String, String> getNewMap() { return new LinkedHashMap<>(); }
        };
        compact.put("k1", "v1");

        Map<String, String> other = new HashMap<>();
        other.put("k2", "v1");

        assertFalse(compact.equals(other), "Single‑entry maps with different keys must not be equal");
    }
}