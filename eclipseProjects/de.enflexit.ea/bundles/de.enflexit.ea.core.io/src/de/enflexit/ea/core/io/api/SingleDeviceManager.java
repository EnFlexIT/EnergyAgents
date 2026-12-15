package de.enflexit.ea.core.io.api;

import energy.FixedVariableList;

/**
 * The Interface SingleDeviceManager; handles a single (energy) device.
 * Links the device to a protocol, we want to use for communication. 
 *
 * @author Oliver Götze - SOFTEC - Paluno - University of Duisburg-Essen
 */
public interface SingleDeviceManager {

	/**
	 * Returns the protocol.
	 * Return a String because OSGi ServiceTracker's filters are Strings...
	 * 
	 * @return the protocol
	 */
	String getProtocol();
	
	/**
	 * Gets the device.
	 *
	 * @return the device
	 */
	Device getDevice();

	/** 
	 * Starts the protocol.
	 * 
	 * => connect, discover, validate, then report state
     * => ProtocolMessage.deviceStateChanged(id, proto, READY) can only come from here
	 */
	void start();

	/**
	 * Stops the protocol and its threads.
	 */
	void stop();

	/**
	 * Returns true if the protocol is started and able to serve values.
	 *
	 * @return true, if is started
	 */
	boolean isStarted();
	
	/**
	 * Update measurements.
	 *
	 * @param fixedVariableList the fixed variable list
	 * @return true, if successful
	 */
	public boolean updateMeasurements(FixedVariableList fixedVariableList);
	
	/**
	 * Sets the sets the points.
	 *
	 * @param fixedVariableList the new sets the points
	 */
	public void setSetPoints(FixedVariableList fixedVariableList);
}
