package de.enflexit.ea.core.io.api;

/**
 * An energy device's state.
 *
 * @author Oliver Götze - SOFTEC - Paluno - University of Duisburg-Essen
 */
public enum DeviceState {
	
	/** Manager just created, device unknown. */
	UNKNOWN,
	
    /** EEBUS: Device discovered in LAN, SHIP connected. */
	DISCOVERED,
	
	/** EEBUS: Device connected + trusted, but no actors availabe yet. */
	CONNECTED,
	
    /** EEBUS: Actors discovered + we know supported use case scenarios. */
	READY,
	
    /** EEBUS: SHIP lost, device does not answer. */
	DISCONNECTED
}
