package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.AbstractSet;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

/**
 * Tests for {@link ConcurrentSet#equals(Object)}.
 */
public class ConcurrentSet_equals_1_SBTest {

    /**
     * Verifies the contract of {@code ConcurrentSet.equals(Object)} for a variety of
     * comparable and non‑comparable {@link Set} implementations.
     */
    @Test
    public void testEquals() {
        // --------------------------------------------------------------------
        // 1. Reflexive – a set must be equal to itself.
        // --------------------------------------------------------------------
        ConcurrentSet<String> csSelf = new ConcurrentSet<>();
        csSelf.add("a");
        csSelf.add("b");
        assertTrue("A set should be equal to itself", csSelf.equals(csSelf));

        // --------------------------------------------------------------------
        // 2. Equality with another ConcurrentSet containing the same elements.
        // --------------------------------------------------------------------
        ConcurrentSet<String> csOther = new ConcurrentSet<>();
        csOther.add("b");
        csOther.add("a");
        assertTrue("Two ConcurrentSets with identical contents must be equal", csSelf.equals(csOther));
        assertTrue("Equality must be symmetric", csOther.equals(csSelf));

        // --------------------------------------------------------------------
        // 3. Equality with a standard HashSet containing the same elements.
        // --------------------------------------------------------------------
        Set<String> hashSet = new HashSet<>();
        hashSet.add("a");
        hashSet.add("b");
        assertTrue("ConcurrentSet should be equal to a HashSet with the same elements", csSelf.equals(hashSet));
        assertTrue("Equality must be symmetric with a HashSet", hashSet.equals(csSelf));

        // --------------------------------------------------------------------
        // 4. Different size – must return false.
        // --------------------------------------------------------------------
        Set<String> smaller = new HashSet<>();
        smaller.add("a");
        assertFalse("Sets of different sizes must not be equal", csSelf.equals(smaller));

        // --------------------------------------------------------------------
        // 5. Same size but different content – must return false.
        // --------------------------------------------------------------------
        Set<String> different = new HashSet<>();
        different.add("a");
        different.add("c");
        assertFalse("Sets with same size but different elements must not be equal", csSelf.equals(different));

        // --------------------------------------------------------------------
        // 6. Comparison with a non‑Set object – must return false.
        // --------------------------------------------------------------------
        Object notASet = "I am not a set";
        assertFalse("A Set must not be equal to a non‑Set object", csSelf.equals(notASet));

        // --------------------------------------------------------------------
        // 7. Null handling – both contain null.
        // --------------------------------------------------------------------
        ConcurrentSet<String> csWithNull1 = new ConcurrentSet<>();
        csWithNull1.add(null);
        csWithNull1.add("x");

        ConcurrentSet<String> csWithNull2 = new ConcurrentSet<>();
        csWithNull2.add("x");
        csWithNull2.add(null);

        assertTrue("Both sets contain null and the same other element", csWithNull1.equals(csWithNull2));

        // --------------------------------------------------------------------
        // 8. Null handling – only one contains null.
        // --------------------------------------------------------------------
        ConcurrentSet<String> csWithoutNull = new ConcurrentSet<>();
        csWithoutNull.add("x");
        csWithoutNull.add("y");

        assertFalse("Sets differ on null presence must not be equal", csWithNull1.equals(csWithoutNull));

        // --------------------------------------------------------------------
        // 9. Defensive handling of ClassCastException thrown by the other set.
        // --------------------------------------------------------------------
        Set<String> badSet = new BadSet<>(Collections.singleton("a"));
        // BadSet will throw ClassCastException when contains("b") is called.
        csSelf.clear();
        csSelf.add("b"); // element that will trigger the exception in BadSet
        assertFalse("If the other set throws ClassCastException, equals must return false", csSelf.equals(badSet));

        // --------------------------------------------------------------------
        // 10. Defensive handling of NullPointerException thrown by the other set.
        // --------------------------------------------------------------------
        Set<String> nullThrowingSet = new BadSet<>(null) {
            @Override
            public boolean contains(Object o) {
                throw new NullPointerException("simulated NPE");
            }
        };
        csSelf.clear();
        csSelf.add("z");
        assertFalse("If the other set throws NullPointerException, equals must return false", csSelf.equals(nullThrowingSet));
    }

    /**
     * Minimal {@link Set} implementation that can be configured to throw a
     * {@link ClassCastException} (or any other RuntimeException) from {@code contains}.
     */
    private static class BadSet<E> extends AbstractSet<E> {
        private final Set<E> delegate;

        BadSet(Set<E> delegate) {
            this.delegate = delegate != null ? delegate : Collections.emptySet();
        }

        @Override
        public Iterator<E> iterator() {
            return delegate.iterator();
        }

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean contains(Object o) {
            // Simulate a ClassCastException when the element is not present in the delegate.
            if (!delegate.contains(o)) {
                throw new ClassCastException("simulated CCE for element: " + o);
            }
            return true;
        }
    }
}
