package de.enflexit.ea.core.io;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import de.enflexit.ea.core.io.api.SingleDeviceManager;
import energy.FixedVariableList;

/**
 * Handles connections to energy devices and how to communicate (protocol) in a 1:1
 * relationsship. 
 *
 * @author Oliver Götze - SOFTEC - Paluno - University of Duisburg-Essen
 */
public class DeviceController { 

	/** The logger. */
	private static final Logger log = LoggerFactory.getLogger(DeviceController.class);

	/**
	 * The manager candidates per energy device. 
	 * one deviceID => all single managers that can talk to that device.
	 * 
	 * E.g. EEBUS + Modbus is supported by an energy device with deviceID "heatpump-1",
	 * candidates would look like:
	 * 
	 * "heatpump-1" => [ SingleDeviceManager (getProtocol() = "eebus") ,
                         SingleDeviceManager (getProtocol() = "modbus") ]
	 * 
	 * where 
	 * EebusManager (implements SingleDeviceManager) and  
	 * ModbusManager (implements SingleDeviceManager) will be loaded dynamically at runtime.
	 */
	private final Map<String, List<SingleDeviceManager>> candidates = new ConcurrentHashMap<>();

	/** 
	 * The active manager (device => protocol) per energy device. 
	 * 
	 * One deviceID => the single manager that currently talks to that one device (1:1).
	 * 
	 * E.g.: 
	 * heatpump-1 => SingleDeviceManager.getProtocol() equals "eebus"
	 * wallbox-1  => SingleDeviceManager.getProtocol() equals "eebus"
	 * pv-1       => SingleDeviceManager.getProtocol() equals "modbus"
	 * ...  
	 */ 
	private final Map<String, SingleDeviceManager> active = new ConcurrentHashMap<>();

	/**
	 * Adds a manager candidate for an energy device.
	 *
	 * @param deviceID the device ID
	 * @param deviceManager the device manager
	 */
	public void addCandidate(String deviceID, SingleDeviceManager deviceManager) {
		
		if (deviceID == null || deviceManager == null) {
			return;
		}
		// This list is shared => must be thread-safe => CopyOnWriteArrayList
		// The first candidate of a device creates its list, later ones are appended 
		// (list insertion order matters, see priorityOf)
		this.candidates.computeIfAbsent(deviceID, id -> new CopyOnWriteArrayList<>()).add(deviceManager);
	}

	/**
	 * Removes exactly ONE candidate of a device, the other candidates and the binding are 
	 * left untouched: the caller (IOManager.releaseCandidate) must still be able to see 
	 * whether the removed one was the bound manager.
	 *
	 * @param deviceID the device ID
	 * @param deviceManager the device manager
	 * @return true, if successful
	 */
	public boolean removeCandidate(String deviceID, SingleDeviceManager deviceManager) {
		
		List<SingleDeviceManager> list = (deviceID == null ? null : this.candidates.get(deviceID));
		if (list == null) {
			return false;
		}
		boolean wasRemoved = list.remove(deviceManager);
		if (list.isEmpty() == true) {
			this.candidates.remove(deviceID);
		}
		return wasRemoved;
	}

	/**
	 * Removes ALL candidates of a device in one step, INCLUDING its binding.
	 * 
	 * The device itself is gone (ProtocolMessage.DEVICE_REMOVED, operator/UI removal).
	 * Returns them so the caller can stop() and log each.
	 *
	 * @param deviceID the device ID
	 * @return the list
	 */
	public List<SingleDeviceManager> removeCandidates(String deviceID) {
		
		List<SingleDeviceManager> list = (deviceID == null ? null : this.candidates.remove(deviceID));
		this.active.remove(deviceID);
		return (list == null ? List.of() : new ArrayList<>(list));
	}

	/**
	 * Always a fresh, mutable snapshot: callers may sort it (IOManager.sortedByPriority) and must 
	 * never touch the shared list (values() of candidates) directly. 
	 * 
	 * Callers may also sort/iterate it, and mutating the copy never changes the controller,
	 * the real candidate list is only changed by addCandidate/removeCandidate.
	 * 
	 * @param deviceID the device ID
	 * @return the existing candidates of a device with deviceID
	 */
	public List<SingleDeviceManager> getCandidates(String deviceID) {
		
		List<SingleDeviceManager> list = (deviceID == null ? null : this.candidates.get(deviceID));
		return (list == null ? List.of() : new ArrayList<>(list));
	}

	/**
	 * Gets the all candidates.
	 *
	 * @return the all candidates
	 */
	public Collection<SingleDeviceManager> getAllCandidates() {
		
		List<SingleDeviceManager> all = new ArrayList<>();
		for (List<SingleDeviceManager> list : this.candidates.values()) {
			all.addAll(list);
		}
		return all;
	}

	/**
	 * Gets the device Ids.
	 *
	 * @return the device I ds
	 */
	public Collection<String> getDeviceIDs() {
		return new ArrayList<>(this.candidates.keySet());
	}

	/**
	 * Gets the active manager for a device with deviceID.
	 *
	 * @param deviceID the device ID
	 * @return the active
	 */
	public SingleDeviceManager getActive(String deviceID) {
		return (deviceID == null ? null : this.active.get(deviceID));
	}

	/**
	 * Activate (put it into the map) a manager for a device with deviceID.
	 *
	 * @param deviceID the device ID
	 * @param deviceManager the device manager
	 */
	public void activate(String deviceID, SingleDeviceManager deviceManager) {		
		if (deviceID == null || deviceManager == null) {
			return;
		}
		this.active.put(deviceID, deviceManager);
	}
	
	/**
	 * Deactivate (remove it from the map) a manager for a device with deviceID.
	 *
	 * @param deviceID the device ID
	 */
	public void deactivate(String deviceID) {
		if (deviceID == null) {
			return;
		}		
		this.active.remove(deviceID);		
	}	

	/**
	 * Gets all active managers.
	 *
	 * @return the active managers
	 */
	public Collection<SingleDeviceManager> getActiveManagers() {
		return new ArrayList<>(this.active.values());
	}

	/**
	 * Returns candidates' size (how many candidates we have over all devices).
	 *
	 * @return the int
	 */
	public int size() {
		return this.candidates.size();
	}

	/**
	 * Delegates update measurements.
	 *
	 * @param deviceID the device ID
	 * @param fixedVariableList the fixed variable list
	 * @return true, if successful
	 */
	public boolean updateMeasurements(String deviceID, FixedVariableList fixedVariableList) {
		
		SingleDeviceManager deviceManager = this.getActive(deviceID);
		return deviceManager != null && deviceManager.updateMeasurements(fixedVariableList);
	}

	/**
	 * Delegates the setting of the set points.
	 *
	 * @param deviceID the device ID
	 * @param fixedVariableList the fixed variable list
	 */
	public void setSetPoints(String deviceID, FixedVariableList fixedVariableList) {
		
		SingleDeviceManager deviceManager = this.getActive(deviceID);
		if (deviceManager != null) {
			deviceManager.setSetPoints(fixedVariableList);
		}
	}

	/**
	 * Stops all manager candidates.
	 * Called by IOManager's run loop.
	 */
	public void stopAll() {
		
		for (SingleDeviceManager deviceManager : this.getAllCandidates()) {
			try {
				deviceManager.stop();
			} catch (RuntimeException ex) {
				log.error("Stopping device manager candidate failed!");
			}
		}
		this.candidates.clear();
		
		// Only releases references, do not stop active managers 
		// => an agent could fail while it is reading measurements or setting setpoints using
		//    the active manager => let a little more time to finish read/write...
		this.active.clear(); 
	}
}
