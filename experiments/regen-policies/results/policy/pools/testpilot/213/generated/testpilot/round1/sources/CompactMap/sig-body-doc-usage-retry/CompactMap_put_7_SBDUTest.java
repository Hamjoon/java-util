package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code put(K,V)} method of {@link CompactMap}.
 * The test covers:
 * <ul>
 *   <li>Insertion into an empty map (returns {@code null})</li>
 *   <li>Overwrite of an existing key (returns the previous value)</li>
 *   <li>Insertion of a second key (size grows)</li>
 *   <li>Storing a {@code Map} as a value (ensures no internal exception)</li>
 *   <li>Null‑key handling (CompactMap permits null keys)</li>
 * </ul>
 */
public class CompactMap_put_7_SBDUTest {

    @Test
    public void testPut() {
        // 1. Empty map insertion
        CompactMap<String, Object> map = new CompactMap<>();
        assertEquals("Map should be empty initially", 0, map.size());

        Object firstReturn = map.put("alpha", "first");
        assertNull("First put should return null (no previous mapping)", firstReturn);
        assertEquals("Map size should be 1 after first insertion", 1, map.size());
        assertEquals("Value for 'alpha' should be 'first'", "first", map.get("alpha"));

        // 2. Overwrite existing key
        Object overwriteReturn = map.put("alpha", "second");
        assertEquals("Overwrite should return previous value 'first'", "first", overwriteReturn);
        assertEquals("Map size should remain 1 after overwrite", 1, map.size());
        assertEquals("Value for 'alpha' should now be 'second'", "second", map.get("alpha"));

        // 3. Insert a second distinct key
        Object secondReturn = map.put("beta", 42);
        assertNull("Inserting a new key should return null", secondReturn);
        assertEquals("Map size should be 2 after adding second key", 2, map.size());
        assertEquals("Value for 'beta' should be 42", 42, map.get("beta"));

        // 4. Store a Map as a value – this exercises the branch that disallows compact array storage for Map values
        Map<String, String> innerMap = new HashMap<>();
        innerMap.put("innerKey", "innerValue");
        Object mapValueReturn = map.put("gamma", innerMap);
        assertNull("Putting a Map as a value should return null (no previous mapping)", mapValueReturn);
        assertEquals("Map size should be 3 after adding third key", 3, map.size());
        assertSame("Stored value for 'gamma' should be the same Map instance", innerMap, map.get("gamma"));

        // 5. Null key handling – CompactMap permits null keys, so we verify correct storage
        Object nullKeyReturn = map.put(null, "nullKey");
        assertNull("Putting a null key for the first time should return null", nullKeyReturn);
        assertEquals("Map size should be 4 after adding null key", 4, map.size());
        assertEquals("Value for null key should be 'nullKey'", "nullKey", map.get(null));
    }
}
