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

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collection;

import org.apache.maven.executor.ExecutorRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GpgSignArtifactIT extends ITSupport {
    public static Collection<Object[]> data() {
        return Arrays.asList(new Object[][] {
            {
                "/it/sign-release-in-default-dir/pom.xml",
                "/target/gpg/tarballs/",
                new String[] {"sign-release-in-default-dir-1.0.jar.asc"}
            },
            {
                "/it/sign-release-in-output-dir/pom.xml",
                "/target/signed-files/tarballs/",
                new String[] {"sign-release-in-output-dir-1.0.jar.asc"}
            },
            {
                "/it/sign-release-in-root-dir/pom.xml",
                "/signed-files/tarballs/",
                new String[] {"sign-release-in-root-dir-1.0.jar.asc"}
            },
            {
                "/it/sign-release-in-same-dir/pom.xml",
                "/target/tarballs/",
                new String[] {"sign-release-in-same-dir-1.0.jar", "sign-release-in-same-dir-1.0.jar.asc"}
            },
        });
    }

    @MethodSource("data")
    @ParameterizedTest
    void placementOfArtifactInOutputDirectory(String pomPath, String expectedFileLocation, String[] expectedFiles)
            throws Exception {
        // given
        final Path pomFile = InvokerTestUtils.getTestResource(pomPath);
        final ExecutorRequest.Builder request =
                InvokerTestUtils.createRequest(pomFile, mavenUserSettings, gpgHome, "gpg", true);
        final Path integrationTestRootDirectory = pomFile.getParent();
        final Path expectedOutputDirectory = Paths.get(integrationTestRootDirectory + expectedFileLocation);

        // when
        InvokerTestUtils.executeRequest(request, mavenHome, localRepository);

        // then
        assertTrue(Files.isDirectory(expectedOutputDirectory));

        String[] outputFiles = InvokerTestUtils.listNames(expectedOutputDirectory);

        Arrays.sort(outputFiles);
        Arrays.sort(expectedFiles);
        assertEquals(Arrays.toString(expectedFiles), Arrays.toString(outputFiles));
    }

    @Test
    void worstPracticesStillWork() throws Exception {
        // given
        final Path pomFile = InvokerTestUtils.getTestResource("/it/sign-release-in-same-dir/pom.xml");
        final ExecutorRequest.Builder request =
                InvokerTestUtils.createRequest(pomFile, mavenUserSettings, gpgHome, "gpg", false);
        request.argument("-Dgpg.bestPractices=false");
        request.argument("-Dgpg.passphrase=TEST");

        final Path integrationTestRootDirectory = pomFile.getParent();
        final Path expectedOutputDirectory = Paths.get(integrationTestRootDirectory + "/target/tarballs/");

        // when
        InvokerTestUtils.executeRequest(request, mavenHome, localRepository);

        // then
        assertTrue(Files.isDirectory(expectedOutputDirectory));

        String[] outputFiles = InvokerTestUtils.listNames(expectedOutputDirectory);

        String[] expectedFiles =
                new String[] {"sign-release-in-same-dir-1.0.jar", "sign-release-in-same-dir-1.0.jar.asc"};
        Arrays.sort(outputFiles);
        Arrays.sort(expectedFiles);
        assertEquals(Arrays.toString(expectedFiles), Arrays.toString(outputFiles));
    }
}
