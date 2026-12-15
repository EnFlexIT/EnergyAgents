package de.enflexit.ea.core.io.internal;

import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;

import de.enflexit.awb.baseUI.mainWindow.MainWindowExtension;
import de.enflexit.awb.core.Application;
import de.enflexit.awb.core.ApplicationListener;
import de.enflexit.awb.core.ui.AwbMainWindowToolBarGroup;

/**
 * The Class IOManagerDemoUiIntegration integrates the IO manager demo into the main window of
 * Agent.Workbench.
 * 
 * <p>It contributes a toolbar button (text only, no icon) to the extra tools group; pressing it opens the
 * {@link IOManagerDemoDialog}. Additionally it stops the demo IO manager when Agent.Workbench is going down.</p>
 * 
 * @author Oliver Götze - SOFTEC - Paluno - University of Duisburg-Essen
 */
public class IOManagerDemoUiIntegration extends MainWindowExtension implements ActionListener, ApplicationListener {

	private JButton toolbarButton;
	private IOManagerDemoDialog demoDialog;

	/* (non-Javadoc)
	 * @see de.enflexit.awb.baseUI.mainWindow.MainWindowExtension#initialize()
	 */
	@Override
	public void initialize() {
		// --- Text-only button (no icon, by design) next to the other extra tools
		this.addToolbarComponent(this.getToolbarButton(), null, false, AwbMainWindowToolBarGroup.ExtraTools);
		// --- The demo seam must not outlive the application --------------------
		Application.addApplicationListener(this);
	}

	/* (non-Javadoc)
	 * @see java.awt.event.ActionListener#actionPerformed(java.awt.event.ActionEvent)
	 */
	@Override
	public void actionPerformed(ActionEvent event) {
		// --- One dialog per AWB session - created lazily, reused afterwards ---
		this.getDemoDialog().setVisible(true);
	}

	/* (non-Javadoc)
	 * @see de.enflexit.awb.core.ApplicationListener#onApplicationEvent(de.enflexit.awb.core.ApplicationListener.ApplicationEvent)
	 */
	@Override
	public void onApplicationEvent(ApplicationListener.ApplicationEvent event) {
		// --- AWB is going down: stop the demo IO manager ----------------------
		if (ApplicationListener.ApplicationEvent.AWB_STOP.equals(event.getApplicationEvent())) {
			if (this.demoDialog != null) {
				this.demoDialog.shutdownIOManager();
			}
		}
	}

	/**
	 * Returns the toolbar button, creating it on first access.
	 *
	 * @return the toolbar button
	 */
	private JButton getToolbarButton() {
		if (this.toolbarButton == null) {
			this.toolbarButton = new JButton("IO");
			this.toolbarButton.setToolTipText("IO Manager demo - create and inspect an IOManager ...");
			// --- A toolbar button must not take the keyboard focus -------------
			this.toolbarButton.setFocusable(false);
			this.toolbarButton.addActionListener(this);
		}
		return this.toolbarButton;
	}

	/**
	 * Returns the demo dialog, creating it on first access.
	 *
	 * @return the demo dialog
	 */
	private IOManagerDemoDialog getDemoDialog() {
		if (this.demoDialog == null) {
			// --- Owner = AWB main window, so the dialog stays in front of it (may be null very early)
			this.demoDialog = new IOManagerDemoDialog((Window) Application.getMainWindow());
		}
		return this.demoDialog;
	}
}
