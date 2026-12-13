package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_add_9_SDUTest {

    @Test
    public void testAdd() {
        // 1. Verify case‑insensitive handling for String elements
        CaseInsensitiveSet<String> stringSet = new CaseInsensitiveSet<>();
        assertTrue("First addition of \"Hello\" should return true", stringSet.add("Hello"));
        assertFalse("Adding \"HELLO\" (different case) should return false", stringSet.add("HELLO"));
        assertEquals("Set size should be 1 after duplicate case‑insensitive add", 1, stringSet.size());
        assertTrue("Set should contain the original element \"Hello\"", stringSet.contains("Hello"));
        assertTrue("Set should also contain \"hello\" when queried case‑insensitively", stringSet.contains("hello"));

        // 2. Verify handling of null values
        assertTrue("First addition of null should return true", stringSet.add(null));
        assertFalse("Second addition of null should return false", stringSet.add(null));
        assertEquals("Set size should be 2 after adding null", 2, stringSet.size());
        assertTrue("Set should contain null", stringSet.contains(null));

        // 3. Verify mixed‑type behavior (String case‑insensitivity should not affect other types)
        CaseInsensitiveSet<Object> mixedSet = new CaseInsensitiveSet<>();
        assertTrue("Adding a String \"Apple\" should return true", mixedSet.add("Apple"));
        assertTrue("Adding an Integer 123 should return true", mixedSet.add(123));
        assertFalse("Adding \"apple\" (case‑insensitive duplicate) should return false", mixedSet.add("apple"));
        assertEquals("Mixed set size should be 2 (Apple and 123)", 2, mixedSet.size());
        assertTrue("Mixed set should contain \"Apple\"", mixedSet.contains("Apple"));
        assertTrue("Mixed set should contain the Integer 123", mixedSet.contains(123));
    }
}
