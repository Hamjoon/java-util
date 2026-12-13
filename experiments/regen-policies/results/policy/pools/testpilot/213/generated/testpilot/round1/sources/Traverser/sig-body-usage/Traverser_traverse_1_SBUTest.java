package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.Traverser;
import com.cedarsoftware.util.Traverser.NodeVisit;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.*;
import java.util.function.Consumer;

/**
 * Tests for {@link Traverser#traverse(Object, Consumer, Set)}.
 */
public class Traverser_traverse_1_SBUTest {

    /** Simple POJO used for traversal testing. */
    public static class Person {
        int id;
        String name;
        Person friend;
    }

    @Test
    public void testTraverse() {
        // Build a small object graph: Alice -> Bob
        Person alice = new Person();
        alice.id = 1;
        alice.name = "Alice";

        Person bob = new Person();
        bob.id = 2;
        bob.name = "Bob";

        alice.friend = bob;

        // Skip visiting String instances – we expect the visitor not to be called for the name fields.
        Set<Class<?>> skip = new HashSet<>();
        skip.add(String.class);

        // Capture visited nodes.
        List<Object> visited = new ArrayList<>();
        Consumer<NodeVisit> visitor = visit -> visited.add(visit.getNode());

        // Perform traversal.
        Traverser.traverse(alice, visitor, skip);

        // Verify that both Person objects were visited.
        assertThat("Both Person instances should be visited",
                visited, containsInAnyOrder(alice, bob));

        // Verify that no String objects were visited.
        assertThat("String values should be skipped", visited, not(hasItem("Alice")));
        assertThat("String values should be skipped", visited, not(hasItem("Bob")));

        // The total number of visited nodes should be exactly 2 (the two Person objects).
        assertEquals("Exactly two nodes should be visited", 2, visited.size());
    }
}
