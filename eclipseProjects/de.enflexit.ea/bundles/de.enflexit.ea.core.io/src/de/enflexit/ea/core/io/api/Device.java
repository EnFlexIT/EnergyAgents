package de.enflexit.ea.core.io.api;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


/**
 * The immutable description of one energy device.
 *
 * @author Oliver Götze - SOFTEC - Paluno - University of Duisburg-Essen
 */
public class Device {
	
	/** The device ID. */
	private String deviceID;
	
	/** The network ID. */
	private String networkID;
	
	/** The device type. */
	private String deviceType;
	
	/** The device state. */
	// the only mutable runtime field: set by IOManager (never by a protocol), read by everyone
	private DeviceState deviceState = DeviceState.UNKNOWN;
	
	// TODO: herstellerID? ...	
	// TODO: list of supported protcols?
	
	/** The protocol name. */
	private String protocolName;
	
	/** The mapper, key: protocol(name) */
	private final Map<String, ProtocolMapper> mapper = new ConcurrentHashMap<>();


	/**
	 * Gets the device ID.
	 *
	 * @return the device ID
	 */
	public String getDeviceID() {
		return this.deviceID;
	}

	/**
	 * Gets the protocol name.
	 *
	 * @return the protocol name
	 */
	public String getProtocolName() {
		return this.protocolName;
	}

	/**
	 * Gets the state.
	 *
	 * @return the state
	 */
	public DeviceState getState() {
		return this.deviceState;
	}
	
	/**
	 * Sets the state.
	 * 
	 * A protocol manager, e.g. EebusManager reports state as ProtocolMessage.deviceStateChanged(...)
	 *
	 * @param deviceState the new state
	 */
	public void setState(DeviceState deviceState) {
		if (deviceState != null) {
			this.deviceState = deviceState;
		}
	}

	/**
	 * Gets the network ID.
	 *
	 * @return the network ID
	 */
	public String getNetworkID() {
		return this.networkID;
	}
}
