package de.enflexit.ea.core.io.api;

import java.io.Serializable;

import energy.FixedVariableList;

/**
 * The Class ProtocolMapper.
 *
 * @author Oliver Götze - SOFTEC - Paluno - University of Duisburg-Essen
 */
public abstract class ProtocolMapper implements Serializable {

	/** The Constant serialVersionUID. */
	private static final long serialVersionUID = 3572964175493459997L;
	
	// connection settings	
	// how to map a value from an EnergyAgent (FixedVariable) to a "protocol value interface"?
	
	// mapping config
	// ID of the variable / FixedVariable has an ID => must exist also on protocol layer 
	
	/**
	 * Update measurements.
	 *
	 * @param fixedVariableList the fixed variable list
	 * @return true, if successful
	 */
	public abstract boolean updateMeasurements(FixedVariableList fixedVariableList);
	
	/**
	 * Sets the sets the points.
	 *
	 * @param fixedVariableList the new sets the points
	 */
	public abstract void setSetPoints(FixedVariableList fixedVariableList);
}
