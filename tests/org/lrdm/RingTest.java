package org.lrdm;

import org.lrdm.effectors.Action;
import org.lrdm.probes.LinkProbe;
import org.lrdm.probes.MirrorProbe;
import org.lrdm.probes.Probe;
import org.lrdm.topologies.BalancedTreeTopologyStrategy;
import org.lrdm.topologies.FullyConnectedTopology;
import org.junit.jupiter.api.Test;
import org.lrdm.topologies.NConnectedTopology;

import java.io.*;
import java.nio.channels.FileChannel;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.lrdm.TestUtils.loadProperties;
import static org.lrdm.TestUtils.props;
import static org.junit.jupiter.api.Assertions.*;


/* Temporary file to test RingTopology logic */
public class RingTest {
	private TimedRDMSim sim;
    private static final String config = "resources/sim-test-ring.conf";
	// All multi-step events take 2 steps, min = 2, max = 2
	// Start with 10 mirrors
	// Steps 20
	// Filesize 30
	// bandwidth 10, min 10, max 10

    int startup_time_min;
    int startup_time_max;
    int ready_time_min;
    int ready_time_max;
    int link_activation_time_min;
    int link_activation_time_max;
	
	// Test that the initial links are correct after initialisation
	@Test
	void testInitialLinks(){

	}

	// Test that the links are correct after adding a mirror
	@Test
	void testLinksAfterMirror() {

	}

	// Test links are correct for reducing mirrors to 2 mirrors
	@Test
	void testLinksForTwoMirrors() {

	}

	// run a visualisation
	@Test
	void runVisualisation() {

	}

	// test predictions of links are accurate
	@Test
	void testLinkPredAccuracy() {

	}

	// test links are correct after changing to another topology and then changing back
	@Test
	void testLinksTopologyChange() {
		
	}
}
