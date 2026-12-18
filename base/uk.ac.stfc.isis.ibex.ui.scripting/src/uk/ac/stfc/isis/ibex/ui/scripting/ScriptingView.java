/*
 * This file is part of the ISIS IBEX application. Copyright (C) 2012-2026
 * Science & Technology Facilities Council. All rights reserved.
 *
 * This program is distributed in the hope that it will be useful. This program
 * and the accompanying materials are made available under the terms of the
 * Eclipse Public License v1.0 which accompanies this distribution. EXCEPT AS
 * EXPRESSLY SET FORTH IN THE ECLIPSE PUBLIC LICENSE V1.0, THE PROGRAM AND
 * ACCOMPANYING MATERIALS ARE PROVIDED ON AN "AS IS" BASIS, WITHOUT WARRANTIES
 * OR CONDITIONS OF ANY KIND. See the Eclipse Public License v1.0 for more
 * details.
 *
 * You should have received a copy of the Eclipse Public License v1.0 along with
 * this program; if not, you can obtain a copy from
 * https://www.eclipse.org/org/documents/epl-v10.php or
 * http://opensource.org/licenses/eclipse-1.0.php
 */

package uk.ac.stfc.isis.ibex.ui.scripting;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import javax.annotation.PostConstruct;

import org.eclipse.swt.SWT;
import org.eclipse.swt.browser.Browser;
import org.eclipse.swt.browser.LocationListener;
import org.eclipse.swt.program.Program;
import org.eclipse.swt.widgets.Composite;

import com.google.gson.JsonParser;

/**
 * The scripting view: an embedded browser showing the scripting server on this machine. The server
 * publishes the URL to show in %LOCALAPPDATA%\IBEX\scripting_server.json (see ibex_jupyter).
 */
public class ScriptingView {

    /**
     * Shown until the server responds, then loads it.
     */
    private static final String WAITING_PAGE = "<html><body style=\"font-family: sans-serif\">"
            + "<p>Waiting for the scripting server...</p><script>(function check() {"
            + "fetch('%1$s', {mode: 'no-cors'}).then(() => location.href = '%1$s', () => setTimeout(check, 3000));"
            + "})();</script></body></html>";

    /**
     * Create the view.
     *
     * @param parent the parent composite
     */
    @PostConstruct
    public void createPartControl(Composite parent) {
        Browser browser = new Browser(parent, "win32".equals(SWT.getPlatform()) ? SWT.EDGE : SWT.NONE);
        Path file = Paths.get(System.getenv().getOrDefault("LOCALAPPDATA", System.getProperty("user.home") + "/.local/share"),
                "IBEX", "scripting_server.json");
        try {
            String url = JsonParser.parseString(Files.readString(file)).getAsJsonObject().get("url").getAsString();
            String server = URI.create(url).resolve("/").toString();
            // Anything not on the server (e.g. documentation) opens in the system web browser
            browser.addLocationListener(LocationListener.changingAdapter(event -> {
                if (event.top && event.location.matches("(?i)^https?:.*") && !event.location.startsWith(server)) {
                    event.doit = false;
                    Program.launch(event.location);
                }
            }));
            browser.setText(String.format(WAITING_PAGE, url));
        } catch (IOException | RuntimeException e) {
            browser.setText("<p style=\"font-family: sans-serif\">There is no scripting server on this machine ("
                    + file + " not found).</p>");
        }
    }
}
