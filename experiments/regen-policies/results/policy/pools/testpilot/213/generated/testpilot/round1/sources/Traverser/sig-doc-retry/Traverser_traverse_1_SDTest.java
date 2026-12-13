package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.Traverser;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Unit test for {@link Traverser#traverse(Object, Consumer, Set)}.
 */
public class Traverser_traverse_1_SDTest {

    /** Simple POJO used for the traversal test. */
    public static class SimpleNode {
        public String name;
        public SimpleNode child;

        public SimpleNode(String name) {
            this.name = name;
        }
    }

    @Test
    public void testTraverse() {
        // Build a tiny object graph:
        // root -> child
        SimpleNode root = new SimpleNode("root");
        SimpleNode child = new SimpleNode("child");
        root.child = child;

        // Capture the NodeVisit objects that Traverser produces.
        List<Traverser.NodeVisit> visits = new ArrayList<>();
        Consumer<Traverser.NodeVisit> collector = visits::add;

        // -----------------------------------------------------------------
        // 1) Traverse without any class‑skip set – we expect the String fields
        //    (the "name" properties) to be visited as well as the SimpleNode
        //    objects themselves.
        // -----------------------------------------------------------------
        Traverser.traverse(root, collector, null);

        // Verify that we have visited at least the two SimpleNode instances.
        assertThat("At least two node visits expected (root and child)",
                visits.size(), Matchers.greaterThanOrEqualTo(2));

        // Extract the actual objects visited.
        Set<Object> visitedObjects = new HashSet<>();
        for (Traverser.NodeVisit nv : visits) {
            // Traverser.NodeVisit exposes the visited object via a public field named 'object'.
            // If the implementation changes to a getter, adjust this line accordingly.
            visitedObjects.add(nv.object);
        }

        // Both SimpleNode instances must be present.
        assertTrue("Root node should be visited", visitedObjects.contains(root));
        assertTrue("Child node should be visited", visitedObjects.contains(child));

        // -----------------------------------------------------------------
        // 2) Traverse again, this time skipping String.class – the "name"
        //    fields should no longer appear in the visitation list.
        // -----------------------------------------------------------------
        visits.clear();
        Set<Class<?>> skip = new HashSet<>();
        skip.add(String.class);

        Traverser.traverse(root, collector, skip);

        // Collect visited objects again.
        visitedObjects.clear();
        for (Traverser.NodeVisit nv : visits) {
            visitedObjects.add(nv.object);
        }

        // The SimpleNode objects must still be visited.
        assertTrue("Root node should still be visited when skipping String", visitedObjects.contains(root));
        assertTrue("Child node should still be visited when skipping String", visitedObjects.contains(child));

        // No String instance should be present.
        for (Object o : visitedObjects) {
            assertFalse("String instances must be skipped", o instanceof String);
        }

        // Finally, ensure that the total number of visits equals exactly the two
        // SimpleNode objects (no extra nulls or other types).
        assertThat("Only the two SimpleNode objects should be visited when skipping String",
                visitedObjects.size(), Matchers.is(2));
    }
}
