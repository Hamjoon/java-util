package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.HashSet;
import java.util.AbstractSet;
import java.util.Iterator;
import java.util.Collections;

/**
 * Tests for {@link ConcurrentSet#equals(Object)}.
 */
public class ConcurrentSet_equals_1_SBUTest {

    /**
     * Verifies the contract of {@code ConcurrentSet.equals(Object)}:
     * <ul>
     *   <li>reflexive (a set equals itself)</li>
     *   <li>symmetrical with another {@code Set} containing the same elements</li>
     *   <li>returns {@code false} when the other set differs in size or content</li>
     *   <li>returns {@code false} for {@code null} or non‑{@code Set} arguments</li>
     *   <li>returns {@code false} when the other set throws {@code ClassCastException}
     *       during {@code contains}</li>
     * </ul>
     */
    @Test
    public void testEquals() {
        // Create a ConcurrentSet with two elements
        ConcurrentSet<Integer> cs = new ConcurrentSet<>();
        cs.add(1);
        cs.add(2);

        // 1. Reflexive equality
        assertTrue("ConcurrentSet should be equal to itself", cs.equals(cs));

        // 2. Equality with another Set having the same elements (order irrelevant)
        Set<Integer> sameElements = new HashSet<>();
        sameElements.add(2);
        sameElements.add(1);
        assertTrue("ConcurrentSet should be equal to another Set with same elements", cs.equals(sameElements));

        // 3. Different size -> not equal
        Set<Integer> differentSize = new HashSet<>();
        differentSize.add(1);
        assertFalse("ConcurrentSet should not be equal to a Set of different size", cs.equals(differentSize));

        // 4. Same size but different content -> not equal
        Set<Integer> differentContent = new HashSet<>();
        differentContent.add(1);
        differentContent.add(3);
        assertFalse("ConcurrentSet should not be equal to a Set with different elements", cs.equals(differentContent));

        // 5. Null argument -> not equal
        assertFalse("ConcurrentSet should not be equal to null", cs.equals(null));

        // 6. Non‑Set argument -> not equal
        assertFalse("ConcurrentSet should not be equal to an object that is not a Set", cs.equals("not a set"));

        // 7. Other Set throws ClassCastException during contains -> should return false
        Set<Object> badSet = new BadSet();
        assertFalse("ConcurrentSet should return false when other Set throws ClassCastException", cs.equals(badSet));
    }

    /**
     * A minimal Set implementation that throws {@link ClassCastException}
     * from {@code contains(Object)}. Used to verify that {@code ConcurrentSet.equals}
     * catches the exception and returns {@code false}.
     */
    private static class BadSet extends AbstractSet<Object> {
        @Override
        public Iterator<Object> iterator() {
            return Collections.emptyIterator();
        }

        @Override
        public int size() {
            return 1; // non‑zero size to pass the size check
        }

        @Override
        public boolean contains(Object o) {
            throw new ClassCastException("Intentional for test");
        }
    }
}
