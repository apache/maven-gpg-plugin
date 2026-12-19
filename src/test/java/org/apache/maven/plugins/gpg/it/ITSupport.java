/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */
package org.apache.maven.plugins.gpg.it;

import java.nio.file.Path;
import java.nio.file.Paths;

import org.junit.jupiter.api.BeforeEach;

public abstract class ITSupport {
    protected Path mavenHome;
    protected Path localRepository;
    protected Path mavenUserSettings;
    protected Path gpgHome;

    @BeforeEach
    public void prepare() throws Exception {
        this.mavenHome = Paths.get(System.getProperty("maven.home"));
        this.localRepository = Paths.get(System.getProperty("localRepositoryPath"));
        this.mavenUserSettings = InvokerTestUtils.getTestResource(System.getProperty("settingsFile"));
        this.gpgHome = Paths.get(System.getProperty("gpg.homedir"));
    }
}
