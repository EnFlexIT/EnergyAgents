package de.enflexit.ea.core.io.api;

/**
 * The Class ProtocolMessage.
 * Used inside ProtocolManagerMessageQueue.
 *
 * @author Oliver Götze - SOFTEC - Paluno - University of Duisburg-Essen
 */
public class ProtocolMessage {
	
	/**
	 * The kinds of messages a protocol manager can report.
	 *
	 * @author Oliver Götze - SOFTEC - Paluno - University of Duisburg-Essen
	 */
	public enum Type {
		
		/** The device added. */
		DEVICE_ADDED,
		
		/** The device removed. */
		DEVICE_REMOVED,
		
		/** The device state changed. */
		DEVICE_STATE_CHANGED,
		
		/** The value changed. */
		VALUE_CHANGED,
		
		/** The setpoint applied. */
		SETPOINT_APPLIED,
		
		/** The setpoint rejected. */
		SETPOINT_REJECTED,
		
		/** The error. */
		ERROR
	}
	
	/** The type. */
	private Type type;
	
	/** The protocol name. */
	private String protocolName;
	
	/** The device ID, e.g. actorID (EEBUS) */
	private String deviceID; 
	
	/** The data point ID, e.g. LPC (EEBUS) */
	private String dataPointID;
	
	/** measurement/setpoint value. */
	private DataPointValue value;   
	
	/** The device. */
	private Device device;
	
	/** The device state. */
	private DeviceState deviceState;
	
	/** The timestamp millis, created at */
	private long timestampMillis;
	
	/**
	 * Instantiates a new protocol message.
	 *
	 * @param type the type
	 * @param protocolName the protocol name
	 * @param deviceID the device ID
	 * @param dataPointID the data point ID
	 * @param value the value
	 * @param device the device
	 * @param deviceState the device state
	 * @param timestampMillis the timestamp millis
	 */
	public ProtocolMessage(Type type, String protocolName, String deviceID, String dataPointID, DataPointValue value,
			Device device, DeviceState deviceState, long timestampMillis) {
		this.type = type;
		this.protocolName = protocolName;
		this.deviceID = deviceID;
		this.dataPointID = dataPointID;
		this.value = value;
		this.device = device;
		this.deviceState = deviceState;
		this.timestampMillis = timestampMillis;
	}
	
	// TODO: add factory for all needed messages
}
