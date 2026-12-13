package com.cedarsoftware.util;

import com.cedarsoftware.util.Traverser;
import com.cedarsoftware.util.Traverser.NodeVisit;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.function.Consumer;
import java.lang.reflect.Field;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Traverser_traverse_1_SBUTest {

    /** Simple object graph used for the test. */
    static class TestRoot {
        TestChild child;
        String name;
    }

    static class TestChild {
        int number = 42;
    }

    @Test
    public void testTraverse() {
        // ------------------------------------------------------------
        // 1️⃣  Build a small object graph
        // ------------------------------------------------------------
        TestRoot root = new TestRoot();
        root.child = new TestChild();
        root.name = "root";

        // ------------------------------------------------------------
        // 2️⃣  Prepare data‑capture structures for the visitor
        // ------------------------------------------------------------
        List<Class<?>> visitedClasses = new ArrayList<>();
        Map<Field, Object> rootFields = new HashMap<>();

        Consumer<NodeVisit> visitor = visit -> {
            // Record the runtime class of each visited node
            visitedClasses.add(visit.getNode().getClass());

            // Keep the field map for the root node so we can assert its content
            if (visit.getNode() == root) {
                rootFields.putAll(visit.getFields());
            }
        };

        // ------------------------------------------------------------
        // 3️⃣  Define a class‑skip set – we want to skip TestChild
        // ------------------------------------------------------------
        Set<Class<?>> classesToSkip = new HashSet<>();
        classesToSkip.add(TestChild.class);

        // ------------------------------------------------------------
        // 4️⃣  Execute the traversal
        // ------------------------------------------------------------
        Traverser.traverse(root, visitor, classesToSkip);

        // ------------------------------------------------------------
        // 5️⃣  Assertions
        // ------------------------------------------------------------
        // Root must have been visited
        assertTrue("Root class should be visited", visitedClasses.contains(TestRoot.class));

        // TestChild must NOT appear because it was in the skip set
        assertFalse("TestChild class should be skipped", visitedClasses.contains(TestChild.class));

        // The root's field map should contain exactly the two declared fields
        assertThat(rootFields.keySet(), Matchers.hasSize(2));
        Set<String> fieldNames = new HashSet<>();
        for (Field f : rootFields.keySet()) {
            fieldNames.add(f.getName());
        }
        assertThat(fieldNames, Matchers.containsInAnyOrder("child", "name"));

        // ------------------------------------------------------------
        // 6️⃣  Verify that a null visitor triggers the documented exception
        // ------------------------------------------------------------
        try {
            // Cast null to the specific Consumer<NodeVisit> type to avoid overload ambiguity
            Traverser.traverse(root, (Consumer<NodeVisit>) null, null);
            fail("Expected IllegalArgumentException when visitor is null");
        } catch (IllegalArgumentException e) {
            assertEquals("visitor cannot be null", e.getMessage());
        }
    }
}
