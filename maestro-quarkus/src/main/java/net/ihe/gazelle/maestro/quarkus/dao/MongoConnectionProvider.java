/*
 * Copyright 2026 IHE International.
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package net.ihe.gazelle.maestro.quarkus.dao;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoDatabase;

/**
 * Provides access to MongoDB connection.
 */
public interface MongoConnectionProvider {

    /**
     * Opens a MongoDB connection.
     *
     * @return MongoDB database associated with this service
     * @throws ConnectionException when the connection cannot be established
     */
    MongoDatabase getMongoConnection() throws ConnectionException;

    /**
     * Opens a MongoDB client.
     *
     * @return MongoDB client associated with this service
     * @throws ConnectionException when the connection cannot be established
     */
    MongoClient getMongoClient() throws ConnectionException;
}
