package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_containsValue_4_SBTest {

    @Test
    public void testContainsValue() {
        // ----- 1. Empty map -----
        CompactMap<String, String> empty = new CompactMap<>();
        assertFalse("Empty map should not contain any value", empty.containsValue(null));
        assertFalse("Empty map should not contain any value", empty.containsValue("anything"));

        // ----- 2. Single entry (size == 1) -----
        CompactMap<String, String> single = new CompactMap<>();
        single.put("key1", "value1");
        assertTrue("Map with one entry should contain its value", single.containsValue("value1"));
        assertFalse("Map with one entry should not contain a different value", single.containsValue("value2"));
        // also test null value handling
        single.put("key2", null);
        assertTrue("Map should report containing null after a null value is added", single.containsValue(null));
        assertFalse("Map should not report containing a non‑null value that is not present", single.containsValue("value1"));

        // ----- 3. Array representation (size between 2 and compactSize) -----
        CompactMap<String, String> arrayRep = new CompactMap<>();
        arrayRep.put("a", "alpha");
        arrayRep.put("b", "beta");
        // At this point the internal representation should be an Object[] (2 entries)
        assertTrue("Array‑backed map should contain an existing value", arrayRep.containsValue("alpha"));
        assertTrue("Array‑backed map should contain another existing value", arrayRep.containsValue("beta"));
        assertFalse("Array‑backed map should not contain a missing value", arrayRep.containsValue("gamma"));
        // add a third entry to stay within the array representation range
        arrayRep.put("c", "gamma");
        assertTrue("Array‑backed map should contain newly added value", arrayRep.containsValue("gamma"));
        assertFalse("Array‑backed map should still not contain a missing value", arrayRep.containsValue("delta"));

        // ----- 4. Map representation (size > compactSize) -----
        CompactMap<Integer, String> mapRep = new CompactMap<>();
        // CompactMap switches to a real Map when the number of entries exceeds its internal compactSize.
        // The default compactSize is 8 in the library; we add more than that to force the switch.
        for (int i = 0```java
package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_containsValue_4_SBTest {

    @Test
    public void testContainsValue() {
        // ----- 1. Empty map -----
        CompactMap<String, String> empty = new CompactMap<>();
        assertFalse("Empty map should not contain any value", empty.containsValue(null));
        assertFalse("Empty map should not contain any value", empty.containsValue("anything"));

        // ----- 2. Single entry (size == 1) -----
        CompactMap<String, String> single = new CompactMap<>();
        single.put("key1", "value1");
        assertTrue("Map with one entry should contain its value", single.containsValue("value1"));
        assertFalse("Map with one entry should not contain a different value", single.containsValue("value2"));
        // also test null value handling
        single.put("key2", null);
        assertTrue("Map should report containing null after a null value is added", single.containsValue(null));
        assertFalse("Map should not report containing a non‑null value that is not present", single.containsValue("value1"));

        // ----- 3. Array representation (size between 2 and compactSize) -----
        CompactMap<String, String> arrayRep = new CompactMap<>();
        arrayRep.put("a", "alpha");
        arrayRep.put("b", "beta");
        // At this point the internal representation should be an Object[] (2 entries)
        assertTrue("Array‑backed map should contain an existing value", arrayRep.containsValue("alpha"));
        assertTrue("Array‑backed map should contain another existing value", arrayRep.containsValue("beta"));
        assertFalse("Array‑backed map should not contain a missing value", arrayRep.containsValue("gamma"));
        // add a third entry to stay within the array representation range
        arrayRep.put("c", "gamma");
        assertTrue("Array‑backed map should contain newly added value", arrayRep.containsValue("gamma"));
        assertFalse("Array‑backed map should still not contain a missing value", arrayRep.containsValue("delta"));

        // ----- 4. Map representation (size > compactSize) -----
        CompactMap<Integer, String> mapRep = new CompactMap<>();
        // CompactMap switches to a real Map when the number of entries exceeds its internal compactSize.
        // The default compactSize is 8 in the library; we add more than that to force the switch.
        for (int i = 0; i < 12; i++) {
            mapRep.put(i, "val" + i);
        }
        assertTrue("Map‑backed representation should contain an existing value", mapRep.containsValue("val5"));
        assertFalse("Map‑backed representation should not contain a missing value", mapRep.containsValue("notThere"));
        // also verify that a null value works when the map is in the large‑size mode
        mapRep.put(99, null);
        assertTrue("Map‑backed representation should report containing null after insertion", mapRep.containsValue(null));
    }
}
