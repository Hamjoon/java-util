package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link CompactMap#hashCode()} covering the different internal
 * representations (empty, single entry, array of entries and delegated Map).
 */
public class CompactMap_hashCode_11_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // ----- empty map ----------------------------------------------------
        CompactMap<Object, Object> cm = new CompactMap<>();
        assertEquals("Empty CompactMap should have hashCode 0", 0, cm.hashCode());

        // ----- single entry ------------------------------------------------
        cm.put("key1", 100);
        int expectedSingle = ("key1".hashCode()) ^ (Integer.valueOf(100).hashCode());
        assertEquals("Single‑entry CompactMap hashCode mismatch", expectedSingle, cm.hashCode());

        // ----- array representation (multiple entries) -----------------------
        cm.put("key2", 200);
        // after the second put the internal representation becomes an Object[]
        int expectedArray = expectedSingle + ("key2".hashCode() ^ Integer.valueOf(200).hashCode());
        assertEquals("Array‑backed CompactMap hashCode mismatch", expectedArray, cm.hashCode());

        // ----- delegated Map representation ---------------------------------
        // Force the internal 'val' field to be a regular Map instance.
        Map<Object, Object> delegate = new HashMap<>();
        delegate.put("alpha", 1);
        delegate.put("beta", 2);
        delegate.put("gamma", 3);

        Field valField = CompactMap.class.getDeclaredField("val");
        valField.setAccessible(true);
        valField.set(cm, delegate);   // replace internal storage with a Map

        int expectedDelegate = delegate.hashCode();
        assertEquals("Delegated Map hashCode should be returned unchanged", expectedDelegate, cm.hashCode());
    }
}
