package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.Delta.Command;
import org.junit.Test;

import java.util.List;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class GraphComparator_compare_1_SBDTest {

    /** Simple POJO used as a graph node. */
    public static class Node {
        public final int id;
        public String name;
        public Node child;

        public Node(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override public String toString() {
            return "Node{id=" + id + ", name='" + name + '\'' + '}';
        }
    }

    @Test
    public void testCompare() {
        // Build source graph: A -> B -> C
        Node sourceA = new Node(1, "A");
        Node sourceB = new Node(2, "B");
        Node sourceC = new Node(3, "C");
        sourceA.child = sourceB;
        sourceB.child = sourceC;

        // Build target graph: A (name changed) -> B (no child C)
        Node targetA = new Node(1, "A-modified");
        Node targetB = new Node(2, "B");
        targetA.child = targetB;
        // targetB.child stays null – sourceC becomes an orphan

        // ID fetcher that returns the 'id' field of a Node
        GraphComparator.ID idFetcher = new GraphComparator.ID() {
            @Override public Object getId(Object o) {
                return ((Node) o).id;
            }
        };

        // Run the comparison
        List<Delta> deltas = GraphComparator.compare(sourceA, targetA, idFetcher);

        // --------------------------------------------------------------------
        // Verify that a field‑change delta for the 'name' field of node 1
        // --------------------------------------------------------------------
        boolean nameChangedDeltaFound = false;
        for (Delta d : deltas) {
            Command cmd = getCommand(d);
            Object field = getFieldName(d);
            Object id = getId(d);
            if (cmd == Command.OBJECT_ASSIGN_FIELD && Objects.equals(id, 1) && Objects.equals(field, "name")) {
                nameChangedDeltaFound = true;
                break;
            }
        }
        assertTrue("Expected OBJECT_ASSIGN_FIELD delta for field 'name' on node id=1", nameChangedDeltaFound);

        // --------------------------------------------------------------------
        // Verify that an orphan delta is produced for node 3 (present only in source)
        // --------------------------------------------------------------------
        boolean orphanDeltaFound = false;
        for (Delta d : deltas) {
            Command cmd = getCommand(d);
            Object id = getId(d);
            if (cmd == Command.OBJECT_ORPHAN && Objects.equals(id, 3)) {
                orphanDeltaFound = true;
                break;
            }
        }
        assertTrue("Expected OBJECT_ORPHAN delta for node id=3", orphanDeltaFound);
    }

    // ------------------------------------------------------------------------
    // Helper reflection methods – GraphComparator.Delta does not expose a public API
    // for its internal fields, so we reach in via reflection.  This keeps the test
    // independent of the exact accessor names used by the library.
    // ------------------------------------------------------------------------
    private static Command getCommand(Delta delta) {
        try {
            java.lang.reflect.Field f = delta.getClass().getDeclaredField("cmd");
            f.setAccessible(true);
            return (Command) f.get(delta);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Object getFieldName(Delta delta) {
        try {
            java.lang.reflect.Field f = delta.getClass().getDeclaredField("fieldName");
            f.setAccessible(true);
            return f.get(delta);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Object getId(Delta delta) {
        try {
            java.lang.reflect.Field f = delta.getClass().getDeclaredField("id");
            f.setAccessible(true);
            return f.get(delta);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
