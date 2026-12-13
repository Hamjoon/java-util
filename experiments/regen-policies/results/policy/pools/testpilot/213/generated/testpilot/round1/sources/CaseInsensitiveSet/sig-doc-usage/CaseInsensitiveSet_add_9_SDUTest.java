package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_add_9_SDUTest {

    @Test
    public void testAdd() {
        // ---- String specific, case‑insensitive behavior ----
        CaseInsensitiveSet<String> stringSet = new CaseInsensitiveSet<>();

        // first insertion should succeed
        assertTrue("Adding a new string should return true", stringSet.add("Hello"));
        assertEquals("Set size should be 1 after first add", 1, stringSet.size());

        // adding same value with different case must be ignored
        assertFalse("Adding a duplicate string with different case should return false", stringSet.add("HELLO"));
        assertEquals("Set size must remain 1 after duplicate add", 1, stringSet.size());

        // the original element should be retained
        assertTrue("Set should contain the original case version", stringSet.contains("Hello"));
        // case‑insensitive contains should also succeed
        assertTrue("Set should contain the value irrespective of case", stringSet.contains("hello"));
        assertTrue("Set should contain the value irrespective of case", stringSet.contains("HeLLo"));

        // ---- Mixed‑type behavior (non‑String elements) ----
        CaseInsensitiveSet<Object> mixedSet = new CaseInsensitiveSet<>();

        assertTrue("Adding a new non‑string element should return true", mixedSet.add(123));
        assertTrue("Adding a new string element should return true", mixedSet.add("Apple"));
        assertEquals("Mixed set size should be 2 after two distinct adds", 2, mixedSet.size());

        // duplicate string differing only by case must be ignored
        assertFalse("Adding duplicate string with different case should return false", mixedSet.add("apple"));
        assertEquals("Mixed set size must stay 2 after duplicate string add", 2, mixedSet.size());

        // duplicate non‑string element
        assertFalse("Adding duplicate non‑string element should return false", mixedSet.add(123));
        assertEquals("Mixed set size must stay 2 after duplicate non‑string add", 2, mixedSet.size());

        // ---- Null handling ----
        CaseInsensitiveSet<String> nullSet = new CaseInsensitiveSet<>();

        assertTrue("Adding null for the first time should return true", nullSet.add(null));
        assertEquals("Set size should be 1 after adding null", 1, nullSet.size());

        // second null add must be ignored
        assertFalse("Adding null a second time should return false", nullSet.add(null));
        assertEquals("Set size must remain 1 after duplicate null add", 1, nullSet.size());

        // contains should recognise null
        assertTrue("Set should contain null after it has been added", nullSet.contains(null));
    }
}
