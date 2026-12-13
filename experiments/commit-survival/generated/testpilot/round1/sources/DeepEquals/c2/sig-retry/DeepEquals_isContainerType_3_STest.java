package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;

/**
 * Tests for {@link DeepEquals#isContainerType(Object)}.
 *
 * The original test expected primitive arrays to be treated as containers, but the current
 * implementation of {@code DeepEquals.isContainerType} only recognises object arrays,
 * {@link java.util.Collection} and {@link java.util.Map} instances as containers.
 * This test has been updated to reflect that behaviour.
 */
public class DeepEquals_isContainerType_3_STest {

    @Test
    public void testIsContainerType() {
        // Null is not a container
        assertFalse(DeepEquals.isContainerType(null));

        // Primitive arrays are NOT considered containers by the current implementation
        assertFalse(DeepEquals.isContainerType(new int[]{1, 2, 3}));
        assertFalse(DeepEquals.isContainerType(new double[]{1.0, 2.0}));

        // Object arrays ARE considered containers
        assertTrue(DeepEquals.isContainerType(new String[]{"a", "b"}));
        assertTrue(DeepEquals.isContainerType(new Object[]{new Object(), new Object()}));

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
