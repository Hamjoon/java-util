package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.ID;
import com.cedarsoftware.util.GraphComparator.DeltaProcessor;
import com.cedarsoftware.util.GraphComparator.DeltaError;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.util.ArrayList;

/**
 * Tests the {@link GraphComparator#applyDelta(Object, List, ID, DeltaProcessor, boolean[])} method.
 */
public class GraphComparator_applyDelta_2_SUTest {

    /** Simple POJO used for the graph comparison test. */
    public static class MyClass {
        private final int id;
        private String name;

        public MyClass(int id, String name) {
            this.id = id;
            this.name = name;
        }

        public int getId() { return id; }

        public String getName() { return name; }

        public void setName(String name) { this.name = name; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof MyClass)) return false;
            MyClass other = (MyClass) o;
            return id == other.id && ((name == null && other.name == null) || (name != null && name.equals(other.name)));
        }

        @Override
        public int hashCode() {
            int result = Integer.hashCode(id);
            result = 31 * result + (name != null ? name.hashCode() : 0);
            return result;
        }

        @Override
        public String toString() {
            return "MyClass{id=" + id + ", name='" + name + '\'' + '}';
        }
    }

    @Test
    public void testApplyDelta() {
        // -----------------------------------------------------------------
        // 1. Build source and target graphs (simple objects with the same ID)
        // -----------------------------------------------------------------
        MyClass source = new MyClass(1, "Alice");
        MyClass target = new MyClass(1, "Bob");

        // -----------------------------------------------------------------
        // 2. Define the ID fetcher required by GraphComparator
        // -----------------------------------------------------------------
        ID idFetcher = obj -> {
            if (obj instanceof MyClass) {
                return ((MyClass) obj).getId();
            }
            throw new IllegalArgumentException("Unsupported type for ID fetching");
        };

        // -----------------------------------------------------------------
        // 3. Produce the delta list that would transform source -> target
        // -----------------------------------------------------------------
        List<Delta> deltas = GraphComparator.compare(source, target, idFetcher);
        assertNotNull("Delta list must not be null", deltas);
        assertFalse("There should be at least one delta (the name change)", deltas.isEmpty());

        // -----------------------------------------------------------------
        // 4. Apply the deltas to a fresh copy of the source graph
        // -----------------------------------------------------------------
        MyClass copy = new MyClass(source.getId(), source.getName()); // deep copy for safety
        DeltaProcessor processor = GraphComparator.getJavaDeltaProcessor();

        // Use failFast = true (the var‑args boolean array is interpreted as a single flag)
        List<DeltaError> errors = GraphComparator.applyDelta(copy, deltas, idFetcher, processor, true);

        // -----------------------------------------------------------------
        // 5. Verify that no errors were reported and the copy now equals target
        // -----------------------------------------------------------------
        assertTrue("applyDelta should return an empty error list when successful", errors.isEmpty());
        assertEquals("After applying deltas, the object should match the target", target, copy);
        assertEquals("The name field must have been updated to the target value", "Bob", copy.getName());

        // -----------------------------------------------------------------
        // 6. Re‑apply the same deltas with failFast = false to prove idempotence
        // -----------------------------------------------------------------
        MyClass secondCopy = new MyClass(source.getId(), source.getName());
        List<DeltaError> errorsNoFailFast = GraphComparator.applyDelta(secondCopy, deltas, idFetcher, processor, false);
        assertTrue("applyDelta with failFast=false should also succeed", errorsNoFailFast.isEmpty());
        assertEquals("Object after second applyDelta must still equal target", target, secondCopy);
    }
}
