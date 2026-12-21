
/*
* This file is part of the ISIS IBEX application.
* Copyright (C) 2012-2015 Science & Technology Facilities Council.
* All rights reserved.
*
* This program is distributed in the hope that it will be useful.
* This program and the accompanying materials are made available under the
* terms of the Eclipse Public License v1.0 which accompanies this distribution.
* EXCEPT AS EXPRESSLY SET FORTH IN THE ECLIPSE PUBLIC LICENSE V1.0, THE PROGRAM 
* AND ACCOMPANYING MATERIALS ARE PROVIDED ON AN "AS IS" BASIS, WITHOUT WARRANTIES 
* OR CONDITIONS OF ANY KIND.  See the Eclipse Public License v1.0 for more details.
*
* You should have received a copy of the Eclipse Public License v1.0
* along with this program; if not, you can obtain a copy from
* https://www.eclipse.org/org/documents/epl-v10.php or 
* http://opensource.org/licenses/eclipse-1.0.php
*/

package uk.ac.stfc.isis.ibex.ui.mainmenu.instrument;

import org.eclipse.e4.core.di.annotations.Execute;
import org.eclipse.jface.window.Window;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.ui.PlatformUI;

//import uk.ac.stfc.isis.ibex.alarm.AlarmConnectionCloser;
import uk.ac.stfc.isis.ibex.instrument.InstrumentInfo;
import uk.ac.stfc.isis.ibex.ui.mainmenu.MainMenuUI;

/**
 * Handles the changing of the instrument pointed.
 *
 */
public class InstrumentHandler {

	/**
	 * Handles the execution of this command.
	 * @return null, always.
	 */
    @Execute
    public Object execute() {
        InstrumentInfo selected = getUserSelectedInstrument();
        if (selected == null) {
            return null;
        }

        MainMenuUI.INSTRUMENT.setInstrumentForAllPlugins(selected);
        

        return null;
    }

    /**
     * Get the user to select an instrument.
     *
     * Scripting sessions run in a Jupyter server that is independent of the GUI, so they are
     * not affected by switching instrument.
     * 
     * @return selected instrument; null for do not switch instrument
     */
    private InstrumentInfo getUserSelectedInstrument() {
        Shell shell = PlatformUI.getWorkbench().getActiveWorkbenchWindow().getShell();
        InstrumentDialog dialog = new InstrumentDialog(shell);

        if (dialog.open() == Window.CANCEL) {
            return null;
        }

        return dialog.selectedInstrument();
    }
}
