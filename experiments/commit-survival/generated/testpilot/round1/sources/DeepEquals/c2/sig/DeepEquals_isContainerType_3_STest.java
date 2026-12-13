package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;

/**
 * Tests for {@link DeepEquals#isContainerType(Object)}.
 */
public class DeepEquals_isContainerType_3_STest {

    @Test
    public void testIsContainerType() {
        // Null is not a container
        assertFalse(DeepEquals.isContainerType(null));

        // Primitive arrays are containers
        assertTrue(DeepEquals.isContainerType(new int[]{1, 2, 3}));
        assertTrue(DeepEquals.isContainerType(new String[]{"a", "b"}));

        // Standard collection implementations are containers
        assertTrue(DeepEquals.isContainerType(new ArrayList<>()));
        assertTrue(DeepEquals.isContainerType(Collections.emptyList()));
        assertTrue(DeepEquals.isContainerType(Collections.emptyMap()));
        assertTrue(DeepEquals.isContainerType(new HashMap<>()));

        // Non‑container objects should return false
        assertFalse(DeepEquals.isContainerType("just a string"));
        assertFalse(DeepEquals.isContainerType(Integer.valueOf(42)));
        assertFalse(DeepEquals.isContainerType(new Object()));
    }
}
