package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.Delta.Command;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class GraphComparator_compare_1_SBUTest {

    /** Simple POJO used for the test – it has an ID and a mutable field. */
    private static class Node {
        final Long id;
        String name;

        Node(Long id, String name) {
            this.id = id;
            this.name = name;
        }

        Long getId() {
            return id;
        }
    }

    @Test
    public void testCompare() {
        // ---------- build source graph ----------
        Node srcA = new Node(1L, "Alice");
        Node srcB = new Node(2L, "Bob");
        Node srcC = new Node(3L, "Charlie");          // will become an orphan
        List<Node> source = new ArrayList<>(Arrays.asList(srcA, srcB, srcC));

        // ---------- build target graph ----------
        Node tgtA = new Node(1L, "Alice");            // unchanged
        Node tgtB = new Node(2L, "Robert");           // name changed
        List<Node> target = new ArrayList<>(Arrays.asList(tgtA, tgtB));

        // ---------- ID fetcher ----------
        GraphComparator.ID idFetcher = obj -> {
            if (obj instanceof Node) {
                return ((Node) obj).getId();
            }
            throw new IllegalArgumentException("Unsupported type");
        };

        // ---------- invoke compare ----------
        List<Delta> deltas = GraphComparator.compare(source, target, idFetcher);

        // ---------- assertions ----------
        // Expect exactly two deltas: one field change on id=2, one orphan for id=3
        assertThat("Exactly two deltas should be produced", deltas, hasSize(2));

        // Find the delta that represents the changed 'name' field
        Delta nameChange = deltas.stream()
                .filter(d -> d.getCmd() == Command.OBJECT_ASSIGN_FIELD && d.getId().equals(2L))
                .findFirst()
                .orElse(null);
        assertNotNull("A delta for the changed name field should exist", nameChange);
        assertEquals("The field name should be 'name'", "name", nameChange.getFieldName());
        assertEquals("Source value should be 'Bob'", "Bob", nameChange.getSourceValue());
        assertEquals("Target value should be 'Robert'", "Robert", nameChange.getTargetValue());

        // Find the orphan delta for the node that disappeared (id=3)
        Delta orphan = deltas.stream()
                .filter(d -> d.getCmd() == Command.OBJECT_ORPHAN && d.getId().equals(3L))
                .findFirst()
                .orElse(null);
        assertNotNull("An orphan delta for id=3 should be present", orphan);
        // For an orphan, sourceValue and targetValue are null
        assertNull("Orphan delta sourceValue must be null", orphan.getSourceValue());
        assertNull("Orphan delta targetValue must be null", orphan.getTargetValue());
    }
}
