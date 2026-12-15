package de.enflexit.ea.core.io.api;

/**
 * The Interface ProtocolDiscovery.
 *
 * @author Oliver Götze - SOFTEC - Paluno - University of Duisburg-Essen
 */
public interface ProtocolDiscovery {

	/**
	 * Gets the protocol.
	 *
	 * @return the protocol
	 */
	String getProtocol();

	/**
	 * Checks if is discovery complete.
	 *
	 * @return true, if is discovery complete
	 */
	boolean isDiscoveryComplete();
}
