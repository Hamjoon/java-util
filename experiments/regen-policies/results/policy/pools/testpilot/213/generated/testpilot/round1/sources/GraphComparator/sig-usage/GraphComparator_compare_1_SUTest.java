package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.ID;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link GraphComparator#compare(Object, Object, ID)}.
 */
public class GraphComparator_compare_1_SUTest {

    /** Simple POJO used for graph comparison. */
    static class MyNode {
        private final int id;
        private String name;
        private MyNode child;

        MyNode(int id, String name, MyNode child) {
            this.id = id;
            this.name = name;
            this.child = child;
        }

        public int getId() { return id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public MyNode getChild() { return child; }
        public void setChild(MyNode child) { this.child = child; }
    }

    @Test
    public void testCompare() {
        // Build source graph:  A -> B
        MyNode sourceChild = new MyNode(2, "Bob", null);
        MyNode sourceRoot  = new MyNode(1, "Alice", sourceChild);

        // Build target graph:  A (name changed) -> B (name unchanged) -> C (new node)
        MyNode targetChild = new MyNode(2, "Bob", null);
        MyNode newGrandChild = new MyNode(3, "Carol", null);
        targetChild.setChild(newGrandChild);               // add new node under B
        MyNode targetRoot = new MyNode(1, "Alicia", targetChild); // rename root

        // ID fetcher – extracts the integer id from MyNode instances
        ID idFetcher = obj -> {
            if (obj instanceof MyNode) {
                return ((MyNode) obj).getId();
            }
            throw new IllegalArgumentException("Unsupported type: " + obj);
        };

        // Perform the comparison
        List<Delta> deltas = GraphComparator.compare(sourceRoot, targetRoot, idFetcher);

        // ------------------------------------------------------------
        // Expected deltas:
        // 1. UPDATE on root name (Alice -> Alicia)
        // 2. ADD   of node with id 3 (Carol) under node 2
        // ------------------------------------------------------------
        assertThat("Two deltas should be reported", deltas, hasSize(2));

        // Verify the UPDATE delta for the root node
        Delta updateDelta = deltas.stream()
                .filter(d -> d.getCommand() == Delta.Command.UPDATE && d.getId().equals(1))
                .findFirst()
                .orElse(null);
        assertNotNull("Update delta for node id 1 should exist", updateDelta);
        assertThat(updateDelta.getPath(), containsString("name"));
        assertEquals("Alice", updateDelta.getOldValue());
        assertEquals("Alicia", updateDelta.getNewValue());

        // Verify the ADD delta for the new child (id 3)
        Delta addDelta = deltas.stream()
                .filter(d -> d.getCommand() == Delta.Command.ADD && d.getId().equals(3))
                .findFirst()
                .orElse(null);
        assertNotNull("Add delta for node id 3 should exist", addDelta);
        assertThat(addDelta.getPath(), containsString("child"));
        assertNull("Old value for added node should be null", addDelta.getOldValue());
        assertEquals(newGrandChild, addDelta.getNewValue());
    }
}
