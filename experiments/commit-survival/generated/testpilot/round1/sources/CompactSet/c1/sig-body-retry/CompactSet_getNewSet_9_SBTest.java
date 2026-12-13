package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.HashSet;

/**
 * Tests the protected {@code getNewSet(int)} method of {@link CompactSet}.
 * The test uses two concrete subclasses that expose the protected method
 * and provide custom {@code getNewSet()} implementations to verify both
 * the successful reflective construction path (when an int‑arg constructor
 * exists) and the fallback path (when it does not).
 */
public class CompactSet_getNewSet_9_SBTest {

    /** Simple Set implementation that records the size passed to its int‑arg constructor. */
    private static class MySet<E> extends HashSet<E> {
        private static final long serialVersionUID = 1L;
        private final int ctorSize;

        MySet() {
            super();
            this.ctorSize = -1;               // indicates default ctor used
        }

        /** Must be public so that {@link CompactSet#getNewSet(int)} can discover it via reflection. */
        public MySet(int size) {
            super(size);
            this.ctorSize = size;            // record the size supplied
        }

        int getCtorSize() {
            return ctorSize;
        }
    }

    /** CompactSet subclass that returns a {@link MySet} from {@code getNewSet()}. */
    private static class TestCompactSet extends CompactSet<Object> {
        private static final long serialVersionUID = 1L;

        @Override
        @SuppressWarnings("unchecked")
        protected Set<Object> getNewSet() {
            // Return a MySet instance so that the reflective path can find the (int) constructor.
            return new MySet<>();
        }

        /** Exposes the protected {@code getNewSet(int)} for testing. */
        public Set<Object> callGetNewSet(int size) {
            return super.getNewSet(size);
        }
    }

    /** CompactSet subclass that returns a plain {@link HashSet} (no int‑arg ctor). */
    private static class TestCompactSetNoIntCtor extends CompactSet<Object> {
        private static final long serialVersionUID = 1L;

        @Override
        @SuppressWarnings("unchecked")
        protected Set<Object> getNewSet() {
            // HashSet has a constructor with int, but we deliberately return an anonymous subclass
            // that does NOT expose a public (int) constructor to force the fallback.
            return new HashSet<Object>() {
                private static final long serialVersionUID = 1L;
            };
        }

        public Set<Object> callGetNewSet(int size) {
            return super.getNewSet(size);
        }
    }

    @Test
    public void testGetNewSet() {
        // ---- Success path: MySet has an (int) constructor ----
        TestCompactSet withIntCtor = new TestCompactSet();
        Set<Object> resultWithCtor = withIntCtor.callGetNewSet(42);
        assertTrue("Result should be an instance of MySet", resultWithCtor instanceof MySet);
        MySet<?> mySet = (MySet<?>) resultWithCtor;
        assertEquals("MySet should have recorded the constructor size", 42, mySet.getCtorSize());

        // ---- Fallback path: returned Set type lacks an (int) constructor ----
        TestCompactSetNoIntCtor withoutIntCtor = new TestCompactSetNoIntCtor();
        Set<Object> resultFallback = withoutIntCtor.callGetNewSet(10);
        // The fallback should be the same instance type that getNewSet() returned (anonymous HashSet)
        assertTrue("Result should be a HashSet (fallback)", resultFallback instanceof HashSet);
        // Ensure it is NOT a MySet, confirming the reflective path was not taken.
        assertFalse("Result must not be a MySet", resultFallback instanceof MySet);
    }
}
