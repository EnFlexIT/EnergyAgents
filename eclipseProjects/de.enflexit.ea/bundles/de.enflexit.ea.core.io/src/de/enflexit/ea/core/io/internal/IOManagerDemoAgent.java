package de.enflexit.ea.core.io.internal;

import de.enflexit.ea.core.AbstractEnergyAgent;
import de.enflexit.ea.core.AbstractIOReal;
import de.enflexit.ea.core.AbstractIOSimulated;
import de.enflexit.ea.core.AbstractInternalDataModel;
import de.enflexit.jade.phonebook.AbstractPhoneBookEntry;

/**
 * The Class IOManagerDemoAgent is the minimal {@link AbstractEnergyAgent} that is required to construct an
 * IO manager for the demo UI (see {@link IOManagerDemoPanel}).
 * 
 * <p>It is <b>never</b> started in a JADE container and provides no internal data model. The seam uses an agent
 * only for the thread name and for the shape of the measurement vector (plan D5 of the IO manager plan), and the
 * demo reads no measurements - therefore nothing else has to be implemented here.</p>
 * 
 * <p><b>Note:</b> {@link jade.core.Agent#getLocalName()} is <i>final</i>, so this class can not provide a name. The
 * demo panel renames the thread of the IO manager right after its construction (see {@link IOManagerDemoPanel}).</p>
 * 
 * @author Oliver Götze - SOFTEC - Paluno - University of Duisburg-Essen
 */
public class IOManagerDemoAgent extends AbstractEnergyAgent {

	/** The Constant serialVersionUID. */
	private static final long serialVersionUID = 1L;

	/* (non-Javadoc)
	 * @see de.enflexit.ea.core.AbstractEnergyAgent#getInternalDataModel()
	 */
	@Override
	public AbstractInternalDataModel<? extends AbstractPhoneBookEntry> getInternalDataModel() {
		// no data model on purpose: the demo shows the seam lifecycle, not agent data
		return null;
	}

	/* (non-Javadoc)
	 * @see de.enflexit.ea.core.AbstractEnergyAgent#getIOSimulated()
	 */
	@Override
	public AbstractIOSimulated getIOSimulated() {
		return null;
	}

	/* (non-Javadoc)
	 * @see de.enflexit.ea.core.AbstractEnergyAgent#getIOReal()
	 */
	@Override
	public AbstractIOReal getIOReal() {
		return null;
	}
}
