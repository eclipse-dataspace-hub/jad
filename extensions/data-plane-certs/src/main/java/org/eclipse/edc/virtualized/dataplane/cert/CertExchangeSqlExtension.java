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

package org.eclipse.edc.virtualized.dataplane.cert;

import org.eclipse.edc.runtime.metamodel.annotation.Extension;
import org.eclipse.edc.runtime.metamodel.annotation.Inject;
import org.eclipse.edc.runtime.metamodel.annotation.Provider;
import org.eclipse.edc.runtime.metamodel.annotation.Setting;
import org.eclipse.edc.spi.persistence.EdcPersistenceException;
import org.eclipse.edc.spi.system.ServiceExtension;
import org.eclipse.edc.spi.types.TypeManager;
import org.eclipse.edc.sql.QueryExecutor;
import org.eclipse.edc.transaction.datasource.spi.DataSourceRegistry;
import org.eclipse.edc.transaction.spi.TransactionContext;
import org.eclipse.edc.virtualized.dataplane.cert.store.CertStore;
import org.eclipse.edc.virtualized.dataplane.cert.store.sql.SqlCertStore;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;

import static org.eclipse.edc.virtualized.dataplane.cert.CertExchangeSqlExtension.NAME;


@Extension(NAME)
public class CertExchangeSqlExtension implements ServiceExtension {
    public static final String NAME = "Cert Exchange Sql Store Extension";
    private static final String SCHEMA_RESOURCE = "certs-schema.sql";

    @Setting(description = "The datasource to be used", defaultValue = DataSourceRegistry.DEFAULT_DATASOURCE, key = "edc.sql.store.certs.datasource")
    private String dataSourceName;

    @Inject
    private DataSourceRegistry dataSourceRegistry;
    @Inject
    private TransactionContext transactionContext;
    @Inject
    private TypeManager typeManager;
    @Inject
    private QueryExecutor queryExecutor;

    /**
     * Creates the table of the certificate store, if it does not exist yet. EDC creates no tables at runtime anymore
     * (its SQL schemas are applied by migrations), but this store has a single table and no migrations of its own.
     * It runs in prepare(), when the datasources of all extensions are registered.
     */
    @Override
    public void prepare() {
        var schema = loadSchema();
        transactionContext.execute(() -> {
            var dataSource = dataSourceRegistry.resolve(dataSourceName);
            if (dataSource == null) {
                throw new EdcPersistenceException("No datasource found with name '%s'".formatted(dataSourceName));
            }
            try (var connection = dataSource.getConnection()) {
                queryExecutor.execute(connection, schema);
            } catch (SQLException e) {
                throw new EdcPersistenceException("Failed to create the table of the certificate store: " + e.getMessage(), e);
            }
        });
    }

    @Provider
    public CertStore certStore() {
        return new SqlCertStore(dataSourceRegistry, dataSourceName, transactionContext, typeManager.getMapper(), queryExecutor);
    }

    private String loadSchema() {
        try (var stream = getClass().getClassLoader().getResourceAsStream(SCHEMA_RESOURCE)) {
            if (stream == null) {
                throw new EdcPersistenceException("Resource '%s' not found".formatted(SCHEMA_RESOURCE));
            }
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new EdcPersistenceException("Failed to read '%s': %s".formatted(SCHEMA_RESOURCE, e.getMessage()), e);
        }
    }
}
