package com.cedarsoftware.util;

import com.cedarsoftware.util.Traverser.NodeVisit;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.function.Consumer;

/**
 * Tests for {@link Traverser#traverse(Object, Consumer, Set)}.
 */
public class Traverser_traverse_1_SBDUTest {

    // Simple POJOs used for the traversal test
    public static class Address {
        String city;
        public Address(String city) { this.city = city; }
    }

    public static class Person {
        String name;
        int age;
        Address address;
        List<String> nicknames;

        public Person(String name, int age, Address address, List<String> nicknames) {
            this.name = name;
            this.age = age;
            this.address = address;
            this.nicknames = nicknames;
        }
    }

    @Test
    public void testTraverse() {
        // --------------------------------------------------------------------
        // 1. Verify that a null visitor results in IllegalArgumentException
        // --------------------------------------------------------------------
        boolean illegalArgThrown = false;
        try {
            // Cast nulls to the exact parameter types to avoid overload ambiguity
            Traverser.traverse(new Object(),
                               (Consumer<NodeVisit>) null,
                               (Set<Class<?>>) null);
        } catch (IllegalArgumentException e) {
            illegalArgThrown = true;
        }
        assertTrue("Traverser.traverse should throw IllegalArgumentException when visitor is null",
                   illegalArgThrown);

        // --------------------------------------------------------------------
        // 2. Build a small object graph to traverse
        // --------------------------------------------------------------------
        Address address = new Address("Springfield");
        Person root = new Person("Homer", 39, address,
                                 Arrays.asList("Homer", "Homie"));

        // --------------------------------------------------------------------
        // 3. Prepare a visitor that records visited nodes and their fields
        // --------------------------------------------------------------------
        List<Object> visitedNodes = new ArrayList<>();
        List<Map<String, Object>> visitedFieldMaps = new ArrayList<>();

        Consumer<NodeVisit> visitor = visit -> {
            visitedNodes.add(visit.getNode());

            Map<String, Object> fieldValues = new HashMap<>();
            visit.getFields().forEach((field, value) -> fieldValues.put(field.getName(), value));
            visitedFieldMaps.add(fieldValues);
        };

        // --------------------------------------------------------------------
        // 4. Skip traversal of all String instances (they should never appear as a node)
        // --------------------------------------------------------------------
        Set<Class<?>> skip = new HashSet<>();
        skip.add(String.class);

        // --------------------------------------------------------------------
        // 5. Execute traversal
        // --------------------------------------------------------------------
        Traverser.traverse(root, visitor, skip);

        // --------------------------------------------------------------------
        // 6. Assertions
        // --------------------------------------------------------------------
        // Expect exactly two distinct node objects: the root Person and its Address.
        assertEquals("Exactly two nodes (Person and Address) should be visited",
                     2, visitedNodes.size());

        // Verify that the Person instance is visited first (order is deterministic for this simple graph)
        assertSame("First visited node should be the root Person", root, visitedNodes.get(0));
        // Verify that the Address instance is visited second
        assertSame("Second visited node should be the Address", address, visitedNodes.get(1));

        // ---- Field map for Person ----
        Map<String, Object> personFields = visitedFieldMaps.get(0);
        assertTrue("Person fields should contain 'name'", personFields.containsKey("name"));
        assertTrue("Person fields should contain 'age'", personFields.containsKey("age"));
        assertTrue("Person fields should contain 'address'", personFields.containsKey("address"));
        assertTrue("Person fields should contain 'nicknames'", personFields.containsKey("nicknames"));

        assertEquals("Person.name value should be 'Homer'", "Homer", personFields.get("name"));
        assertEquals("Person.age value should be 39", 39, personFields.get("age"));
        assertSame("Person.address value should be the address object", address, personFields.get("address"));
        assertEquals("Person.nicknames should be the list we supplied",
                     Arrays.asList("Homer", "Homie"), personFields.get("nicknames"));

        // ---- Field map for Address ----
        Map<String, Object> addressFields = visitedFieldMaps.get(1);
        assertTrue("Address fields should contain 'city'", addressFields.containsKey("city"));
        assertEquals("Address.city value should be 'Springfield'", "Springfield", addressFields.get("city"));

        // ---- Ensure no String node was visited ----
        for (Object node : visitedNodes) {
            assertFalse("No visited node should be an instance of String", node instanceof String);
        }
    }
}
