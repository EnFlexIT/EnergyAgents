package de.enflexit.ea.core.io.internal;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Window;

import javax.swing.JDialog;

import de.enflexit.common.swing.WindowSizeAndPostionController;
import de.enflexit.common.swing.WindowSizeAndPostionController.JDialogPosition;

/**
 * The Class IOManagerDemoDialog is the window of the IO manager demo; it contains the
 * {@link IOManagerDemoPanel}.
 * 
 * <p>The dialog is modeless, so the IO manager can be observed while working in Agent.Workbench. Closing the
 * dialog only hides it - the IO manager keeps running until it is replaced by a new one or until
 * Agent.Workbench is stopped.</p>
 * 
 * @author Oliver Götze - SOFTEC - Paluno - University of Duisburg-Essen
 */
public class IOManagerDemoDialog extends JDialog {

	/** The Constant serialVersionUID. */
	private static final long serialVersionUID = 1L;

	private IOManagerDemoPanel demoPanel;

	/**
	 * Instantiates a new IO manager demo dialog.
	 *
	 * @param owner the owner window (may be null)
	 */
	public IOManagerDemoDialog(Window owner) {
		super(owner);
		this.initialize();
	}

	/**
	 * Initializes this dialog.
	 */
	private void initialize() {

		this.setTitle("IO Manager Demo");
		// --- Modeless: the user can keep working in AWB while the seam runs --
		this.setModal(false);
		// --- Closing hides the dialog, the IO manager keeps running ---------
		this.setDefaultCloseOperation(JDialog.HIDE_ON_CLOSE);
		this.setLayout(new BorderLayout());
		this.add(this.getDemoPanel(), BorderLayout.CENTER);
		this.setSize(new Dimension(620, 400));
		this.setMinimumSize(new Dimension(480, 280));
		// --- Same placement handling as the other AWB dialogs ---------------
		WindowSizeAndPostionController.setJDialogPositionOnScreen(this, JDialogPosition.ParentCenter);
	}

	/**
	 * Returns the demo panel, creating it on first access.
	 *
	 * @return the demo panel
	 */
	public IOManagerDemoPanel getDemoPanel() {
		if (this.demoPanel == null) {
			this.demoPanel = new IOManagerDemoPanel();
		}
		return this.demoPanel;
	}

	/**
	 * Shuts down the IO manager of the demo panel (if any).
	 */
	public void shutdownIOManager() {
		this.getDemoPanel().shutdownIOManager();
	}
}
