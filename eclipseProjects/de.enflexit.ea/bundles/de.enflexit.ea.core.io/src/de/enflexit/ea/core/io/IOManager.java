package de.enflexit.ea.core.io;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import de.enflexit.ea.core.AbstractEnergyAgent;
import de.enflexit.ea.core.EnergyAgentIO;
import de.enflexit.ea.core.io.api.Device;
import de.enflexit.ea.core.io.api.DeviceState;
import de.enflexit.ea.core.io.api.ProtocolManagerMessageQueue;
import de.enflexit.ea.core.io.api.SingleDeviceManager;
import energy.FixedVariableList;
import energy.FixedVariableListForAggregation;
import energy.optionModel.TechnicalSystem;
import energy.optionModel.TechnicalSystemGroup;


/**
 * A generic IO manager to handle connections / inbound traffic / oubound
 * traffic to technical systems via pluggable protocols of your choice, e.g.
 * EEBUS, modbus, etc..
 *
 * @author Oliver Götze - SOFTEC - Paluno - University of Duisburg-Essen
 */
public class IOManager extends Thread implements EnergyAgentIO {

	/** The Constant log. */
	private static final Logger log = LoggerFactory.getLogger(IOManager.class);

	/** How long the run loop waits by default. */
	private static final long DEFAULT_UPDATE_INTERVAL_MILLIS = 1000L;
	
	/** The device controller. */
	private final DeviceController deviceController = new DeviceController();
	
	/** The message queue. */
	private final ProtocolManagerMessageQueue messageQueue = new ProtocolManagerMessageQueue();

	/** The service managers. */
	private final Set<SingleDeviceManager> serviceManagers = ConcurrentHashMap.newKeySet(); // Thread-safe Set
	
	/** Protocol preference for devices with several candidates (index 0 = highest priority). */
	private final List<String> protocolPriority = new CopyOnWriteArrayList<>(); // Thread-safe ArrayList

	/** The energy agent. */
	private AbstractEnergyAgent energyAgent;

	/** The fixed variable list. */
	private volatile FixedVariableList fixedVariableList;

	/** How long the run loop waits. */
	private volatile long updateIntervalMillis = DEFAULT_UPDATE_INTERVAL_MILLIS;

	/** The time offset. */
	private volatile long timeOffset;

	/** The wake up monitor. */
	private final Object wakeUpMonitor = new Object();

	/** The loop flag. */
	private volatile boolean running;

	/** The shutdown requested. */
	private volatile boolean shutdownRequested;
	
	/** The binding decided. */
	// per device: the protocol binding is decided - it is never re-evaluated at runtime
	private final Set<String> bindingDecided = ConcurrentHashMap.newKeySet();
	

	/**
	 * Instantiates a new IO manager.
	 *
	 * @param energyAgent the energy agent
	 * @param updateIntervalMillis the update interval millis
	 */
	public IOManager(AbstractEnergyAgent energyAgent, long updateIntervalMillis) {
		super(energyAgent.getLocalName() + "-" + IOManager.class.getSimpleName());
		this.energyAgent = energyAgent;
		this.updateIntervalMillis = updateIntervalMillis;
		this.setDaemon(true);
	}


	/**
	 * Gets the device controller.
	 *
	 * @return the device controller
	 */
	public DeviceController getDeviceController() {
		return this.deviceController;
	}	

	/**
	 * Gets the protocol manager message queue.
	 *
	 * @return the protocol manager message queue
	 */
	public ProtocolManagerMessageQueue getProtocolManagerMessageQueue() {
		return this.messageQueue;
	}

	/* (non-Javadoc)
	 * @see java.lang.Thread#run()
	 */
	@Override
	public void run() {
		
		this.running = true;
		log.info("IOManager '{}' started (interval {} ms)", this.getName(), this.updateIntervalMillis);
		try {
			while (this.shutdownRequested == false) {
				try {
					// TODO: refresh device managers
					// TODO: process messages (from message queue)
					// TODO: refresh measurements
				} catch (RuntimeException ex) {
					log.error("IOManager run() failed", ex);
				}				 				
				this.awaitWork();				
			}
		} finally {
			this.deviceController.stopAll();
			this.running = false;
			log.info("IOManager '{}' stopped", this.getName());
		}
	}

	/**
	 * Let this (Thread) wait until some work is to do.
	 */
	private void awaitWork() {
		
		synchronized (this.wakeUpMonitor) {
			if (this.shutdownRequested == true) { // TODO: must also not wait if setpoints must be written or we getting measurements => add condition
				return;
			}
			try {
				this.wakeUpMonitor.wait(this.updateIntervalMillis);
			} catch (InterruptedException ex) {
				// do nothing! only shutdown() interrupts on purpose
			}
		}
	}

	/**
	 * Wake up this (Thread); time to get up and work.
	 */
	public void wakeUp() {
		
		synchronized (this.wakeUpMonitor) {
			this.wakeUpMonitor.notifyAll();
		}
	}

	/**
	 * Shutdown the run loop.
	 */
	public void shutdown() {
		
		// stops the run loop
		this.shutdownRequested = true;
		
		// handles normal case (this thread is waiting. which it does most of the time)
		this.wakeUp(); 
		
		// handles abnormal case (this thread is doing something, updateMeasurements, ... must be stopped at shutdown)
		this.interrupt(); 
	}

	/**
	 * Checks if this (Thread) is running.
	 *
	 * @return true, if is running
	 */
	public boolean isRunning() {
		return this.running;
	}

	/**
	 * Returns the current instance of the energy agent, if needed.
	 * 
	 * @return the energy agent
	 */
	public AbstractEnergyAgent getEnergyAgent() {
		return this.energyAgent;
	}

	/**
	 * Sets the time offset. 
	 * 
	 * @param timeOffset the new time offset
	 */
	public void setTimeOffset(long timeOffset) {
		log.debug(energyAgent.getLocalName() + ": Time offset set to " + timeOffset);
		this.timeOffset = timeOffset;
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see de.enflexit.energyAgent.core.EnergyAgentIO#getTime()
	 */
	@Override
	public Long getTime() {
		return System.currentTimeMillis() - this.timeOffset;
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see de.enflexit.ea.core.EnergyAgentIO#getMeasurementsFromSystem()
	 */
	@Override
	public FixedVariableList getMeasurementsFromSystem() {

		switch (this.energyAgent.getInternalDataModel().getTypeOfControlledSystem()) {
		case None:

			break;
		case TechnicalSystem:
			// TODO: remove somewhen, it's only to demonstrate what a EA can offer
			TechnicalSystem ts = this.energyAgent.getInternalDataModel().getOptionModelController().getTechnicalSystem();

			fixedVariableList = new FixedVariableList();
			break;
		case TechnicalSystemGroup:
			TechnicalSystemGroup tsg = this.energyAgent.getInternalDataModel().getGroupController().getTechnicalSystemGroup();

			fixedVariableList = new FixedVariableListForAggregation();
			break;
		}
		return fixedVariableList;
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see de.enflexit.ea.core.EnergyAgentIO#setMeasurementsFromSystem(energy.
	 * FixedVariableList)
	 */
	@Override
	public void setMeasurementsFromSystem(FixedVariableList newmeasurements) {
		this.fixedVariableList = newmeasurements;
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see de.enflexit.ea.core.EnergyAgentIO#setSetPointsToSystem(energy.
	 * FixedVariableList)
	 */
	@Override
	public void setSetPointsToSystem(FixedVariableList newSetPointSettings) {
		this.fixedVariableList = newSetPointSettings;

	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see de.enflexit.ea.core.EnergyAgentIO#getSetPointsToSystem()
	 */
	@Override
	public FixedVariableList getSetPointsToSystem() {
		// TODO Auto-generated method stub
		return null;
	}

	// SingeDeviceManager
	// ---------------------------------------------------------------------------------------------
	
	/**
	 * Adds the given device manager candidate.
	 *
	 * @param deviceManager the device manager
	 */
	public void addDeviceManager(SingleDeviceManager deviceManager) {
		
		if (deviceManager == null) {
			return;
		}
		Device device = deviceManager.getDevice();
		if (device == null || device.getDeviceID() == null) {
			log.warn("Ignoring a device manager without device/deviceID ({})", deviceManager.getProtocol());
			return;
		}
		String deviceID = device.getDeviceID();

		// one protocol per device for the whole runtime: a bound device ignores further candidates
		SingleDeviceManager bound = this.deviceController.getActive(deviceID);
		if (bound != null && bound != deviceManager) {
			log.warn("Device '{}' is already bound to protocol '{}' - ignoring '{}'", deviceID, bound.getProtocol(), deviceManager.getProtocol());
			this.stop(deviceManager);
			return;
		}

		// same instance already known
		if (this.deviceController.getCandidates(deviceID).contains(deviceManager)) {
			return;
		}

		// same protocol known -> that candidate is replaced (e.g. re-created by the protocol)
		for (SingleDeviceManager candidate : this.deviceController.getCandidates(deviceID)) {
			if (isSameProtocol(candidate, deviceManager)) {
				log.info("Releasing the replaced '{}' candidate of '{}'", candidate.getProtocol(), deviceID);
				this.releaseCandidate(deviceID, candidate);
				break;
			}
		}

		// from here on the candidate takes part in the binding decision
		this.deviceController.addCandidate(deviceID, deviceManager);
		if (device.getProtocolName() != null && !device.getProtocolName().equals(deviceManager.getProtocol())) {
			log.warn("Device '{}' states protocol '{}' but its manager uses '{}'", deviceID,
					device.getProtocolName(), deviceManager.getProtocol());
		}
		try {
			deviceManager.start();
			
			// optimistic default only: the protocol may already have reported CONNECTED/READY during start()
			if (device.getState() == DeviceState.UNKNOWN || device.getState() == DeviceState.DISCOVERED) {
				device.setState(DeviceState.CONNECTED);
			}
			
			// a binding is attempted immediately: all device sets may already be known
			log.info("Device manager added: {} ({}) - {} candidate(s)", deviceID, deviceManager.getProtocol(), this.deviceController.getCandidates(deviceID).size());
		} catch (RuntimeException ex) {
			device.setState(DeviceState.DISCONNECTED);
			log.error("Starting the device manager of '{}' failed", deviceID, ex);
		}
		this.tryBind(deviceID);
		this.wakeUp();
	}
	
	/**
	 * Removes the given device manager by its device's deviceID as key.
	 *
	 * @param deviceManager the device manager
	 */
	public void removeDeviceManager(SingleDeviceManager deviceManager) {
		
		Device device = (deviceManager == null ? null : deviceManager.getDevice());
		if (device == null || device.getDeviceID() == null) {
			return;
		}
		this.releaseCandidate(device.getDeviceID(), deviceManager);
	}

	// private helpers
	// ---------------------------------------------------------------------------------------------
		
	/**
	 * Checks if two given manager are having same protocol.
	 *
	 * @param deviceManager the one device manager 
	 * @param other the other device manager
	 * @return true, if both have the same protocol
	 */
	private static boolean isSameProtocol(SingleDeviceManager deviceManager, SingleDeviceManager other) {
		
		return deviceManager.getProtocol() != null && deviceManager.getProtocol().equals(other.getProtocol()) == true;
	}
	
	/**
	 * Release a manager candidate.
	 * 
	 * Policy for one candidate: stop it, forget it, then retry the binding; it only proceeds 
	 * while the device's binding is not decided yet (see Set bindingDecided), so a removal 
	 * after the decision never rebinds.
	 *
	 * @param deviceID the device ID
	 * @param deviceManager the device manager
	 */
	private void releaseCandidate(String deviceID, SingleDeviceManager deviceManager) {
		
		// remember whether this candidate was the bound one
		boolean wasBound = this.deviceController.getActive(deviceID) == deviceManager;
		if (this.deviceController.removeCandidate(deviceID, deviceManager) == false) {
			return;
		}
		
		// a manually added (test/HEMS) manager is not in the set, remove() is a no-op then
		this.serviceManagers.remove(deviceManager);
		this.stop(deviceManager);
		if (wasBound == true) {
			this.deviceController.deactivate(deviceID);
			log.error("The bound protocol '{}' of device '{}' was removed - the device stays without protocol until the "
					+ "application restarts (no runtime fallback)", deviceManager.getProtocol(), deviceID);
		}
		if (this.deviceController.getCandidates(deviceID).isEmpty()) {
			// the whole device is gone: a later registration is a new device start-up, not a runtime fallback
			this.bindingDecided.remove(deviceID);
		}
		
		// a candidate changed => re-check whether the device can be bound now. 
		// It has an effect only while the one-shot decision is still pending.
		this.tryBind(deviceID);
		this.wakeUp();
	}

	/**
	 * Stop a given manager.
	 *
	 * @param deviceManager the device manager
	 */
	private void stop(SingleDeviceManager deviceManager) {
		try {
			deviceManager.stop();
		} catch (RuntimeException e) {
			log.warn("Stopping the device manager '{}' failed", deviceManager.getProtocol(), e);
		}
	}	
	 
	/**
	 * One-shot protocol binding: as soon as every protocol has reported its complete device set,
	 * the highest-priority READY candidate of the device is bound and used until the 
	 * application stops.
	 * 
	 * There is no re-selection and no fallback at runtime (as required by the team).
	 *
	 * @param deviceID the device ID
	 */
	private void tryBind(String deviceID) {
		
		// decided once: every later call returns here => no re-selection, no fallback
		if (this.bindingDecided.contains(deviceID)) {
			return;
		}
		
		List<SingleDeviceManager> candidates = this.deviceController.getCandidates(deviceID);
		if (candidates.isEmpty() == true) {
			return;
		}
		if (this.areAllDiscoveriesComplete() == false) {
			return; // still discovering: a higher-priority candidate could still appear
		}
		
		// first READY candidate in priority order wins (equal priority keeps the list's order)
		SingleDeviceManager selected = null;
		for (SingleDeviceManager candidate : this.sortedByPriority(deviceID)) {
			if (this.isReady(candidate) == true) {
				selected = candidate;
				break;
			}
		}
		if (selected == null) {
			// nothing usable although all device sets are known: bind the first candidate that becomes READY
			return;
		}
		
		this.bindingDecided.add(deviceID);
		this.deviceController.activate(deviceID, selected);
		log.info("Bound device '{}' to protocol '{}' ({} candidate(s))", deviceID, selected.getProtocol(), candidates.size());
		
		// the remaining candidates are not selected and are never used in this runtime - stop them
		for (SingleDeviceManager candidate : candidates) {
			if (candidate != selected) {
				log.info("Stopping the '{}' candidate of '{}' (device is bound to '{}')", candidate.getProtocol(), deviceID, selected.getProtocol());
				this.stop(candidate);
			}
		}
	}
	
	
	/**
	 * Are all discoveries complete, so a device can be ready to communicate over a selected
	 * protocol?
	 * 
	 * @return true, if all discoveries are complete
	 */
	private boolean areAllDiscoveriesComplete() {
		// TODO: implement
		return false;
	}
	
	
	/**
	 * Returns a list of managers sorted by protocol priority.
	 *
	 * @param deviceID the device ID
	 * @return the list
	 */
	private List<SingleDeviceManager> sortedByPriority(String deviceID) {	
		
		List<SingleDeviceManager> candidates = this.deviceController.getCandidates(deviceID);
		candidates.sort(Comparator.comparingInt((SingleDeviceManager candidate) -> this.priorityOf(candidate.getProtocol())));
		return candidates;
	}

	/**
	 * Priority of a given protocol.
	 *
	 * @param protocol the protocol
	 * @return the priority as int (0 is highest priority) 
	 */
	private int priorityOf(String protocol) {
		
		// not configured => lowest priority (Integer.MAX_VALUE), so configured protocols always win
		int index = (protocol == null ? -1 : this.protocolPriority.indexOf(protocol));
		return (index < 0 ? Integer.MAX_VALUE : index);
	}

	/**
	 * Checks if given deviceManager is ready.
	 * 
	 * Only READY binds: the transport is up and the device is addressable (EEBUS: actorId known)
	 *
	 * @param deviceManager the device manager
	 * @return true, if deviceManager is ready
	 */
	private boolean isReady(SingleDeviceManager deviceManager) {
		
		Device device = deviceManager.getDevice();
		return device != null && device.getState() == DeviceState.READY;
	}
	
	// misc, not sorted yet ------------------------------------------------------------------------
	
	/**
	 * Sets the protocol priority.
	 *
	 * @param protocolOrder the new protocol priority
	 */
	public void setProtocolPriority(String... protocolOrder) {
		
		if (protocolOrder == null) {
			return;
		}
		
		// index 0 = highest priority; duplicates and blanks are dropped
		this.protocolPriority.clear();		
		for (String protocol : protocolOrder) {
			if (protocol != null 
					&& protocol.isBlank() == false 
					&& this.protocolPriority.contains(protocol) == false) {
				this.protocolPriority.add(protocol);
			}
		}
	}

	/**
	 * Gets the protocol priority.
	 *
	 * @return the protocol priority
	 */
	public List<String> getProtocolPriority() {
		
		// Defensive copying (prevent unauthorized modification => setter must be used!)
		return List.copyOf(this.protocolPriority); 
	}	
}