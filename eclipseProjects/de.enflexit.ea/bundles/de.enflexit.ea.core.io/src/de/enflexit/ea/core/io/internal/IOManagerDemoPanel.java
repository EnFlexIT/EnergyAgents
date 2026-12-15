package de.enflexit.ea.core.io.internal;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.Timer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import de.enflexit.ea.core.io.IOManager;
import de.enflexit.ea.core.io.api.Device;
import de.enflexit.ea.core.io.api.SingleDeviceManager;

/**
 * The Class IOManagerDemoPanel is the content of the IO manager demo dialog.
 * 
 * <p>It provides <b>one</b> action - the JButton to create (or replace) an {@link IOManager} - and a read-only
 * status area that shows what the seam instance is currently doing. The status is refreshed by a Swing timer.</p>
 * 
 * <p>The panel is a <b>harness</b>: it only uses the public API of the seam and may show less than the seam
 * offers. Missing seam capabilities (e.g. a configurable protocol priority, device state reporting, value
 * cycling) will be added to this panel as soon as the corresponding seam step is implemented.</p>
 * 
 * @author Oliver Götze - SOFTEC - Paluno - University of Duisburg-Essen
 */
public class IOManagerDemoPanel extends JPanel implements ActionListener {

	/** The Constant serialVersionUID. */
	private static final long serialVersionUID = 1L;

	/** The Constant log. */
	private static final Logger log = LoggerFactory.getLogger(IOManagerDemoPanel.class);

	/** The status refresh interval in milliseconds. */
	private static final int STATUS_REFRESH_MILLIS = 500;

	/** The update interval that is used for the demo IO manager, in milliseconds. */
	private static final long DEMO_UPDATE_INTERVAL_MILLIS = 1000L;

	/** The name that is used for the IO manager thread (a JADE agent name is not available here). */
	private static final String DEMO_THREAD_NAME = "io-demo";

	private JButton createButton;
	private JTextArea statusArea;
	private Timer statusTimer;

	private IOManager ioManager;

	/**
	 * Instantiates a new IO manager demo panel.
	 */
	public IOManagerDemoPanel() {
		super();
		this.initialize();
	}

	/**
	 * Initializes this panel.
	 */
	private void initialize() {

		this.setLayout(new BorderLayout(6, 6));
		this.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

		// --- The only action of this panel --------------------------------
		this.add(this.getCreateButton(), BorderLayout.NORTH);
		// --- Read-only status, no interaction -----------------------------
		this.add(new JScrollPane(this.getStatusArea()), BorderLayout.CENTER);

		this.refreshStatus();
	}

	/* (non-Javadoc)
	 * @see java.awt.event.ActionListener#actionPerformed(java.awt.event.ActionEvent)
	 */
	@Override
	public void actionPerformed(ActionEvent event) {
		if (event.getSource() == this.getCreateButton()) {
			this.createIOManager();
		} else if (event.getSource() == this.getStatusTimer()) {
			this.refreshStatus();
		}
	}

	/**
	 * Creates (or replaces) the IO manager of this panel.
	 */
	private void createIOManager() {

		// --- One seam per panel: a second click replaces the running instance
		this.shutdownIOManager();

		// --- The seam needs an agent instance - for the demo a minimal one -----
		this.ioManager = new IOManager(new IOManagerDemoAgent(), DEMO_UPDATE_INTERVAL_MILLIS);
		// --- The demo agent has no JADE name, so give the thread a readable name
		this.ioManager.setName(DEMO_THREAD_NAME);
		this.ioManager.start();

		this.getStatusTimer().start();
		this.refreshStatus();

		log.info("Demo IOManager '{}' created", this.ioManager.getName());
	}

	/**
	 * Stops the status timer and the IO manager (if any). Safe to call more than once.
	 */
	public void shutdownIOManager() {

		this.getStatusTimer().stop();
		if (this.ioManager != null) {
			this.ioManager.shutdown();
			log.info("Demo IOManager '{}' shut down", this.ioManager.getName());
		}
		this.ioManager = null;
		this.refreshStatus();
	}

	/**
	 * Writes the current state of the IO manager into the status area.
	 */
	private void refreshStatus() {

		StringBuilder sb = new StringBuilder();
		IOManager ioManager = this.ioManager;
		if (ioManager == null) {
			sb.append("No IOManager created yet.\n\n");
			sb.append("Press \"Create IOManager\" to start one.");
		} else {
			sb.append("thread name      : ").append(ioManager.getName()).append("\n");
			sb.append("thread state     : ").append(ioManager.getState()).append("\n");
			sb.append("running          : ").append(ioManager.isRunning()).append("\n");
			sb.append("update interval  : ").append(DEMO_UPDATE_INTERVAL_MILLIS).append(" ms\n");
			sb.append("candidates       : ").append(ioManager.getDeviceController().getAllCandidates().size()).append("\n");
			sb.append("bound devices    : ").append(ioManager.getDeviceController().getActiveManagers().size()).append("\n");
			sb.append("protocol priority: ").append(ioManager.getProtocolPriority()).append("\n\n");

			// --- One block per device - empty as long as no protocol can register a Device
			for (String deviceID : ioManager.getDeviceController().getDeviceIDs()) {
				sb.append("- ").append(deviceID).append("\n");
				for (SingleDeviceManager deviceManager : ioManager.getDeviceController().getCandidates(deviceID)) {
					Device device = deviceManager.getDevice();
					boolean isBound = ioManager.getDeviceController().getActive(deviceID) == deviceManager;
					sb.append("    ").append(deviceManager.getProtocol())
							.append(" -> state ").append(device == null ? "?" : device.getState())
							.append(isBound ? "  [bound]" : "").append("\n");
				}
			}
			sb.append("\n");

			// --- The vector can only be read if the agent really has an internal data model
			boolean hasModel = (ioManager.getEnergyAgent() != null && ioManager.getEnergyAgent().getInternalDataModel() != null);
			String measurementText = (hasModel ? String.valueOf(ioManager.getMeasurementsFromSystem()) : "n/a (demo agent has no InternalDataModel)");
			sb.append("measurements     : ").append(measurementText).append("\n");

			// --- Development note - remove it when the seam is complete ---------
			sb.append("\nNote: this seam state has no Device constructor and no discovery gate yet,\n");
			sb.append("so no device can be registered and nothing can be bound.\n");
		}
		this.getStatusArea().setText(sb.toString());
		// --- Keep the first line visible --------------------------------------
		this.getStatusArea().setCaretPosition(0);
	}

	/**
	 * Returns the button to create an IO manager, creating it on first access.
	 *
	 * @return the create button
	 */
	private JButton getCreateButton() {
		if (this.createButton == null) {
			this.createButton = new JButton("Create IOManager");
			this.createButton.setToolTipText("Create (or replace) a demo IOManager");
			this.createButton.addActionListener(this);
		}
		return this.createButton;
	}

	/**
	 * Returns the status area, creating it on first access.
	 *
	 * @return the status area
	 */
	private JTextArea getStatusArea() {
		if (this.statusArea == null) {
			this.statusArea = new JTextArea();
			this.statusArea.setEditable(false);
			this.statusArea.setLineWrap(false);
			this.statusArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
		}
		return this.statusArea;
	}

	/**
	 * Returns the status timer, creating it on first access.
	 *
	 * @return the status timer
	 */
	private Timer getStatusTimer() {
		if (this.statusTimer == null) {
			this.statusTimer = new Timer(STATUS_REFRESH_MILLIS, this);
		}
		return this.statusTimer;
	}
}
