package com.cedarsoftware.util;

import com.cedarsoftware.util.Traverser;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class Traverser_walk_3_SBTest {

    @Test
    public void testWalk() {
        // ----- Helper classes for the object graph -----
        class B {
            int v = 1;
        }
        class A {
            B b;
            B[] arr;
            List<B> list;
            Map<String, B> map;
            A self;          // creates a cycle back to the root
        }
        class C { }          // a class that we will *not* skip (just to have another type)

        // ----- Build a rich object graph -----
        A root = new A();
        root.b = new B();
        root.arr = new B[]{ new B(), null };
        root.list = new ArrayList<>();
        root.list.add(new B());
        root.list.add(new B());
        root.map = new HashMap<>();
        root.map.put("one", new B());
        root.self = root;    // cycle

        // ----- Define the skip list (skip all B instances) -----
        Class<?>[] skip = new Class<?>[]{ B.class };

        // ----- Visitor that records every processed object -----
        class RecordingVisitor implements Traverser.Visitor {
            final List<Object> visited = new ArrayList<>();
            @Override
            public void process(Object o) {
                visited.add(o);
            }
        }
        RecordingVisitor visitor = new RecordingVisitor();

        // ----- Execute the traversal -----
        Traverser traverser = new Traverser();
        traverser.walk(root, skip, visitor);

        // ----- Assertions -----
        // Root object must be visited
        assertTrue("Root object should be visited", visitor.visited.contains(root));

        // No B instances should be visited because they are in the skip list
        for (Object o : visitor.visited) {
            assertFalse("Skipped class B should not be visited", o instanceof B);
        }

        // The collection and map themselves (which are not B) should be visited
        assertTrue("List should be visited", visitor.visited.stream().anyMatch(o -> o instanceof List));
        assertTrue("Map should be visited", visitor.visited.stream().anyMatch(o -> o instanceof Map));

        // The array object (B[]) should be visited (array class is not B)
        assertTrue("Array should be visited", visitor.visited.stream().anyMatch(o -> o != null && o.getClass().isArray()));

        // No duplicate visits – the cycle should not cause an extra entry
        // Expected distinct non‑skipped objects: root, root.arr (B[]), root.list (ArrayList),
        // root.map (HashMap) and the internal array used by the ArrayList.
        int expectedDistinct = 5;
        assertEquals("Visited count should match expected distinct non‑skipped objects",
                expectedDistinct, visitor.visited.size());
    }
}
