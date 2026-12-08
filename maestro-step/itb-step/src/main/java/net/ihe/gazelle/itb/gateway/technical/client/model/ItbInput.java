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

package net.ihe.gazelle.itb.gateway.technical.client.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

/**
 * ITB input descriptor sent in start payload.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ItbInput {

    private String name;
    private String type;
    private String embeddingMethod;
    private String value;
    private List<ItbInput> item;

    /**
     * Default constructor.
     */
    public ItbInput() {
        // Default constructor
    }

    /**
     * Gets the name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name.
     *
     * @param name the name to set
     * @return this instance for method chaining
     */
    public ItbInput setName(String name) {
        this.name = name;
        return this;
    }

    /**
     * Gets the input type.
     *
     * @return the input type
     */
    public String getType() {
        return type;
    }

    /**
     * Sets the input type.
     *
     * @param type the input type to set
     * @return this instance for method chaining
     */
    public ItbInput setType(String type) {
        this.type = type;
        return this;
    }

    /**
     * Gets the embedding method.
     *
     * @return the embedding method
     */
    public String getEmbeddingMethod() {
        return embeddingMethod;
    }

    /**
     * Sets the embedding method.
     *
     * @param embeddingMethod the embedding method to set
     * @return this instance for method chaining
     */
    public ItbInput setEmbeddingMethod(String embeddingMethod) {
        this.embeddingMethod = embeddingMethod;
        return this;
    }

    /**
     * Gets the input value.
     *
     * @return the input value
     */
    public String getValue() {
        return value;
    }

    /**
     * Sets the input value.
     *
     * @param value the input value to set
     * @return this instance for method chaining
     */
    public ItbInput setValue(String value) {
        this.value = value;
        return this;
    }

    /**
     * Gets the nested input items.
     *
     * @return the nested input items
     */
    public List<ItbInput> getItem() {
        return item;
    }

    /**
     * Sets the nested input items.
     *
     * @param item the nested input items to set
     * @return this instance for method chaining
     */
    public ItbInput setItem(List<ItbInput> item) {
        this.item = item;
        return this;
    }
}
