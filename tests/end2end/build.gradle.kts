/*
 *  Copyright (c) 2025 Metaform Systems, Inc.
 *
 *  This program and the accompanying materials are made available under the
 *  terms of the Apache License, Version 2.0 which is available at
 *  https://www.apache.org/licenses/LICENSE-2.0
 *
 *  SPDX-License-Identifier: Apache-2.0
 *
 *  Contributors:
 *       Metaform Systems, Inc. - initial API and implementation
 *
 */

plugins {
    java
}

dependencies {
    runtimeOnly(libs.jackson.databind)
    testImplementation(libs.edc.spi.controlplane)
    testImplementation(libs.edc.ih.spi.credentials)
    testImplementation(libs.edc.ih.spi.participantcontext)
    testImplementation(libs.edc.junit)
    testImplementation(libs.edc.spi.keypair)
    testImplementation(libs.jackson.annotations)
    testImplementation(libs.awaitility)
    testImplementation(libs.restAssured)
    testImplementation(libs.restAssured.jsonPath)
    testImplementation(testFixtures(libs.edc.fixtures.mgmtapi))
    testImplementation(testFixtures(libs.edc.lib.core))

}

edcBuild {
    publish.set(false)
}
