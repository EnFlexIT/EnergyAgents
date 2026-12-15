package de.enflexit.ea.core.io.api;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * The Class ProtocolManagerMessageQueue.
 *
 * @author Oliver Götze - SOFTEC - Paluno - University of Duisburg-Essen
 */
public class ProtocolManagerMessageQueue {
	
	/** The Constant DEFAULT_CAPACITY. */
	public static final int DEFAULT_CAPACITY = 10000;

	/** The queue. */
	private final Queue<ProtocolMessage> queue = new ConcurrentLinkedQueue<>();
	
	/** The size. */
	private final AtomicInteger size = new AtomicInteger(0);
	
	/** The capacity. */
	private final int capacity;
	
	/**
	 * Instantiates a new protocol manager message queue.
	 */
	public ProtocolManagerMessageQueue() {
		this(DEFAULT_CAPACITY);
	}


	/**
	 * Instantiates a new protocol manager message queue.
	 *
	 * @param capacity the capacity
	 */
	public ProtocolManagerMessageQueue(int capacity) {
		if (capacity <= 0) {
			throw new IllegalArgumentException("The capacity must be positive");
		}
		this.capacity = capacity;
	}
	
	// TODO: add message, poll, clear, ...?

}
