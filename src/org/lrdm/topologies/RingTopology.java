package org.lrdm.topologies;


import org.lrdm.Link;
import org.lrdm.Mirror;
import org.lrdm.Network;
import org.lrdm.effectors.Action;
import org.lrdm.effectors.MirrorChange;
import org.lrdm.util.IDGenerator;

import java.util.*;

/** A {@link TopologyStrategy} which links all {@link Mirros} in the {@link Network} in a single closed cycle.
 * There will only be one {@link Link} between any two mirrors.
 * 
*/
public class RingTopology extends TopologyStrategy {
	
	/* This initialises the network by connecting each mirror to the next until the final connection
		is made, forming a ring. */
	@Override
	public Set<Link> initNetwork(Network n, Properties props) {
		// Create an empty hashset for all the links
		Set<Link> ret = new HashSet<>();

		// ret = connectRing(n)
		ret = connectRing(n, 0, props);

		// return the set of links created
		return ret;
	}

	public void modifyNetworkAfterLinkRemove(Network n, Properties props, int simTime) {
		// TODO
	}


	/**
	 * This fucntion should only add one link if there are only two mirror.
	 * If there are more it shutsdown the link between the final mirror and the root.
	 * Creates all the new mirrors.
	 * Adds a link between the old final Mirror and the start of the new Mirrors
	 * Adds links between all the new mirrors.
	 * Adds a link between the final new mirror and the root, reconnecting the cycle
	 * Adds links to mirrors along the way.
	 * Adds the final list of mirrors and links to the network
	 * 
	 * Limitation -> Raw link count is 1 out until cleanup removes CLOSED link
	 */
	public void handleAddNewMirrors(Network n, int newMirrors, Properties props, int simTime) {
		// If there are only 2 mirrors
		List<Mirror> addedMirrors = createMirrors(newMirrors, simTime, props);
		if ((n.getNumMirrors() + newMirrors) == 2) {
			Mirror m = n.getMirrors().get(0);
			Mirror newM = addedMirrors.get(0);
			Link l0 = new Link(IDGenerator.getInstance().getNextID(), m, newM, simTime, props);

			n.getLinks().add(l0);
			n.getMirrors().add(newM);
			return;
		}

		// Handle for 3 or more links
		Set<Link> links = new HashSet<>();
        Mirror finalM = n.getMirrorsSortedById().get(n.getNumMirrors()-1);
		Mirror root = n.getMirrorsSortedById().get(0);

		List<Mirror> sortedAddedMirrors = addedMirrors.stream().sorted(Comparator.comparingInt(Mirror::getID)).toList();
		// shutdown the unwanted link -> to be handled by handleLinks
		for (Link l : finalM.getLinks()) {
			if (l.getTarget() == root) {
				l.shutdown();
			}
		}

		// link up new mirrors from the final until root

		// Add a link between the old final mirror and the new next mirror
		Link l = new Link(IDGenerator.getInstance().getNextID(), finalM, sortedAddedMirrors.get(0), simTime, props);
		finalM.addLink(l);
		sortedAddedMirrors.get(0).addLink(l);
		links.add(l);

		// Add links between new mirrors
		int i;
		for (i = 0; i < newMirrors-1; i++) {
			Mirror sm = sortedAddedMirrors.get(i); // source mirror
			Mirror tm = sortedAddedMirrors.get(i+1); // target mirror
			Link li = new Link(IDGenerator.getInstance().getNextID(), sm, tm, simTime, props);
			
			links.add(li);
		}

		// add link to new final and root
		Mirror sm = sortedAddedMirrors.get(newMirrors-1); // source mirror
		Mirror tm = root; // target -> Root mirror
		Link li = new Link(IDGenerator.getInstance().getNextID(), sm, tm, simTime, props);
		
		links.add(li);

		// Add mirror and links to the network
		n.getMirrors().addAll(addedMirrors); // Add the relevant mirrors 
		n.getLinks().addAll(links);
	}

	/** This handles the relinking of the final to root mirrors after mirror removal.
	 */
	@Override
	public void handleRemoveMirrors(Network n, int removeMirrors, Properties props, int simTime) {
		super.handleRemoveMirrors(n, removeMirrors, props, simTime);
		// Problem - Relinking the cycle when mirrors are removed
		// - Removal of STOPPED mirrors happens at the beginning of the next time step before the affector is called
		// - STOPPING mirrors may still be in the network when the effector is called to remove mirrors
		// - To avoid linking the cycle to a STOPPING mirrors (which would result in a broken cycle) additional steps are taken
		// - This is because the remove-mirrors call does not distinguish between already STOPPING mirrors
		// and so if new mirrors are stopped they may be contained within the already STOPPING mirrors



		List<Mirror> mirrors = n.getMirrorsSortedById();
		int valid = countValidMirrors(mirrors);
		// Handle case when there are only two mirrors left
		if (valid <= 2) {
			return; // stops adding additional link, this is to exclude STOPPIMG mirrors
		}

		/// Relink new final and root to maintain cycle
		// Find the new final
		
		// Assign final mirror -> this would work for stopping which distinguishes stopping mirrors
		// e.g. numMirror = 9, remove = 3, new final index = 9 - 3 - 1 = 5
		// [0,1,2,3,4,*5*, 6X, 7X. 8X]
		// Problem
		// e.g. mirror = 9, remove 3.
		// step
		// Mirror finalM = mirrors.get(index);
		
		// Get the last valid mirror, assuming STOPPED mirrors are at the end of the list
		Mirror finalM = mirrors.get(valid - 1);
		
		// add the new link from that mirror to the root and add it to the network
		Link l = new Link(IDGenerator.getInstance().getNextID(), finalM, mirrors.get(0), simTime, props);

		n.getLinks().add(l);
		// Old links remain in the system until cleared in the next time step meaning the count is wrong for 
	}


	/* This function checks if the intended final index is  */
	// This is not necassary as every mirror removed is in order and crashing does not remove mirrors
	private Mirror checkFinal(int i, List<Mirror> mirrors) {
		Mirror m = mirrors.get(i);
		if (i == 0) {
			return null;
		}
		if (m.getState() == Mirror.State.STOPPING) {
			checkFinal(i-1, mirrors);
		} else {
			return m;
		}
	}

	// Find the index of the last mirror in the list which is not STOPPING or STOPPED
	// This assumes that all STOPPING or STOPPED mirrors are at the en
	private int countValidMirrors(List<Mirror> mirrors) {
		int count = 0;
		for (Mirror m : mirrors) {
			if ((m.getState() != Mirror.State.STOPPING ) || (m.getState() != Mirror.State.STOPPED)) {
				count =+ 1;
			} else {
				continue;
			}
		}

		return count;
	}

	// Not implemented by fully connected
	public void modifyNetworkAfterAddMirror(Network n,int newMirrors, Properties props, int simTime) {
		//TODO - See if this needs implmenting
	}
	public void modifyNetworkAfterRemoveMirror(Network n, int removeMirrors, Properties props, int simTime) {
		//TODO - Ditto
	}

	/**
	 * This goes through the list of {@link Mirror}s in the {@link Network} and
	 * links each mirror to the next, finally linking the last mirror to the "root".
	 **/
	public Set<Link> connectRing(Network n, int simTime, Properties props) {
		List<Mirror> mirrors = n.getMirrorsSortedById();
		Set<Link> links = new HashSet<>();

		// If there are only two mirrors create one link between them
		int len = mirrors.size();
		if (len == 2) {
			Mirror sm = mirrors.get(0); // source mirror
			Mirror tm = mirrors.get(1); // target mirror
			Link l = new Link(IDGenerator.getInstance().getNextID(), sm, tm, simTime, props);
			
			sm.addLink(l);
			tm.addLink(l);
			links.add(l);
			return links;
		}

		// If there are more than two mirrors then create a ring
		int i;
		for (i = 0; i < len-1; i++) {
			Mirror sm = mirrors.get(i); // source mirror
			Mirror tm = mirrors.get(i+1); // target mirror
			Link l = new Link(IDGenerator.getInstance().getNextID(), sm, tm, simTime, props);
			
			sm.addLink(l);
			tm.addLink(l);
			links.add(l);
		}
		// Add final connection from the ending mirror to the starting mirror
		Mirror sm = mirrors.get(len-1); // source mirror
		Mirror tm = mirrors.get(0); // target -> Root mirror
		Link l = new Link(IDGenerator.getInstance().getNextID(), sm, tm, simTime, props);
				
		sm.addLink(l);
		tm.addLink(l);
		links.add(l);
		
		return links;
	}

    /**Returns the number of links expected for the network.
	 * For one mirror there is no link.
	 * For two mirrors there is one link.
	 * For any other number of mirrors the number of links is equal to that number of mirrors.
	 * As there is one between each mirror and the next and also one between the final mirror and the first.
     *
     * @param n the {@link Network}
     * @return the number of links the network is expected to have
     */
    @Override
	public int getNumTargetLinks(Network n) {
		int m = n.getNumMirrors();

		// If there is 1 mirror then it is zero
		if (m == 1) {return 0;}
		// If there are 2 mirrors then there is one limk between them
		if (m == 2) {return 1;}

		// For any other number of mirrors it is equal to the number of mirrors
		return m;
	}

	/**Is meant to return the expected number of total links in the network if the action would be executed.
	 *
	 * @param a the {@link Action} which might be executed
	 * @return number of predicted total links
	 */
	public abstract int getPredictedNumTargetLinks(Action a) {

	}

	public abstract void modifyNetworkAfterAddLink(Network network, Properties props, int timeStep);
}
