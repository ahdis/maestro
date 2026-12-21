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

package net.ihe.gazelle.maestro.api.technical.dto.step;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeName;
import net.ihe.gazelle.maestro.api.business.property.*;
import net.ihe.gazelle.maestro.api.business.test.Step;
import net.ihe.gazelle.maestro.api.technical.dto.property.*;
import net.ihe.gazelle.maestro.api.technical.dto.test.SupportedInputDTO;

import java.io.Serializable;
import java.util.List;

@JsonTypeName(MockStepDTO.TYPE)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class MockStepDTO extends StepDTO {

    public static final String TYPE = "MOCK";
    private static final String STRING_PROPERTY = "stringProperty";
    private static final String INTEGER_PROPERTY = "integerProperty";
    private static final String BOOLEAN_PROPERTY = "booleanProperty";
    private static final String FLOAT_PROPERTY = "floatProperty";
    private static final String BYTE_ARRAY_PROPERTY = "byteArrayProperty";
    private static final String DATE_PROPERTY = "dateProperty";
    private static final String LINK_PROPERTY = "linkProperty";
    private static final String STRING_LIST_PROPERTY = "stringListProperty";
    private static final String SUPPORTED_INPUT_PROPERTY = "supportedInputProperty";

    public MockStepDTO() {
        super(new Step().setType(TYPE));
    }

    @SuppressWarnings("rawtypes")
    @JsonCreator
    public MockStepDTO(
            @JsonProperty(value = STRING_PROPERTY, required = true)
            String stringProperty,
            @JsonProperty(value = INTEGER_PROPERTY, required = true)
            Serializable integerProperty,
            @JsonProperty(value = BOOLEAN_PROPERTY, required = true)
            Serializable booleanProperty,
            @JsonProperty(value = FLOAT_PROPERTY, required = true)
            Serializable floatProperty,
            @JsonProperty(value = BYTE_ARRAY_PROPERTY, required = true)
            Serializable byteArrayProperty,
            @JsonProperty(value = DATE_PROPERTY, required = true)
            Serializable dateProperty,
            @JsonProperty(LINK_PROPERTY)
            Serializable linkProperty,
            @JsonProperty(STRING_LIST_PROPERTY)
            List<String> stringListProperty,
            @JsonProperty(SUPPORTED_INPUT_PROPERTY)
            List<SupportedInputDTO> supportedInputProperty
    ) {
        this();
        setStringProperty(stringProperty);
        setIntegerProperty(integerProperty);
        setBooleanProperty(booleanProperty);
        setDoubleProperty(floatProperty);
        setByteArrayProperty(byteArrayProperty);
        setDateProperty(dateProperty);
        if (linkProperty != null) {
            setLinkProperty(linkProperty);
        }
        if (stringListProperty != null) {
            setStringListProperty(stringListProperty);
        }
        if (supportedInputProperty != null) {
            setSupportedInputProperty(supportedInputProperty);
        }
    }

    public MockStepDTO(Step step) {
        super(step);
    }

    @Override
    public List<String> additionalPropertiesToIgnore() {
        return List.of(
                STRING_PROPERTY, INTEGER_PROPERTY, BOOLEAN_PROPERTY,
                FLOAT_PROPERTY, BYTE_ARRAY_PROPERTY, DATE_PROPERTY,
                LINK_PROPERTY, STRING_LIST_PROPERTY, SUPPORTED_INPUT_PROPERTY
        );
    }

    @JsonProperty(STRING_PROPERTY)
    public String getStringProperty() {
        if (step.hasProperty(STRING_PROPERTY)) {
            return step.getPropertyValue(STRING_PROPERTY);
        }
        return null;
    }

    public void setStringProperty(String stringProperty) {
        step.addProperty(new StringProperty(STRING_PROPERTY, stringProperty));
    }

    @JsonProperty(INTEGER_PROPERTY)
    public Integer getIntegerProperty() {
        if (step.hasProperty(INTEGER_PROPERTY)) {
            return new IntegerPropertyDTO((IntegerProperty) step.getProperty(INTEGER_PROPERTY)).getValue();
        }
        return null;
    }

    public void setIntegerProperty(Serializable integerProperty) {
        IntegerPropertyDTO dto = new IntegerPropertyDTO();
        dto.setName(INTEGER_PROPERTY);
        dto.setValue(integerProperty);
        step.addProperty(dto.getBusinessObject());
    }

    @JsonProperty(BOOLEAN_PROPERTY)
    public Boolean getBooleanProperty() {
        if (step.hasProperty(BOOLEAN_PROPERTY)) {
            return new BooleanPropertyDTO((BooleanProperty) step.getProperty(BOOLEAN_PROPERTY)).getValue();
        }
        return null;
    }

    public void setBooleanProperty(Serializable booleanProperty) {
        BooleanPropertyDTO dto = new BooleanPropertyDTO();
        dto.setName(BOOLEAN_PROPERTY);
        dto.setValue(booleanProperty);
        step.addProperty(dto.getBusinessObject());
    }

    @JsonProperty(FLOAT_PROPERTY)
    public Double getDoubleProperty() {
        if (step.hasProperty(FLOAT_PROPERTY)) {
            return new FloatPropertyDTO((FloatProperty) step.getProperty(FLOAT_PROPERTY)).getValue();
        }
        return null;
    }

    public void setDoubleProperty(Serializable floatProperty) {
        FloatPropertyDTO dto = new FloatPropertyDTO();
        dto.setName(FLOAT_PROPERTY);
        dto.setValue(floatProperty);
        step.addProperty(dto.getBusinessObject());
    }

    @JsonProperty(BYTE_ARRAY_PROPERTY)
    public Serializable getByteArrayProperty() {
        if (step.hasProperty(BYTE_ARRAY_PROPERTY)) {
            return new ByteArrayPropertyDTO((ByteArrayProperty) step.getProperty(BYTE_ARRAY_PROPERTY)).getValue();
        }
        return null;
    }

    public void setByteArrayProperty(Serializable byteArrayProperty) {
        ByteArrayPropertyDTO dto = new ByteArrayPropertyDTO();
        dto.setName(BYTE_ARRAY_PROPERTY);
        dto.setValue(byteArrayProperty);
        step.addProperty(dto.getBusinessObject());
    }

    @JsonProperty(DATE_PROPERTY)
    public String getDateProperty() {
        if (step.hasProperty(DATE_PROPERTY)) {
            return new DatePropertyDTO((DateProperty) step.getProperty(DATE_PROPERTY)).getValue();
        }
        return null;
    }

    public void setDateProperty(Serializable dateProperty) {
        DatePropertyDTO dto = new DatePropertyDTO();
        dto.setName(DATE_PROPERTY);
        dto.setValue(dateProperty);
        step.addProperty(dto.getBusinessObject());
    }

    @JsonProperty(LINK_PROPERTY)
    public String getLinkProperty() {
        if (step.hasProperty(LINK_PROPERTY)) {
            return new LinkPropertyDTO((LinkProperty) step.getProperty(LINK_PROPERTY)).getValue();
        }
        return null;
    }

    public void setLinkProperty(Serializable linkProperty) {
        LinkPropertyDTO dto = new LinkPropertyDTO();
        dto.setName(LINK_PROPERTY);
        dto.setValue(linkProperty);
        step.addProperty(dto.getBusinessObject());
    }

    @JsonProperty(STRING_LIST_PROPERTY)
    public List<String> getStringListProperty() {
        if (step.hasProperty(STRING_LIST_PROPERTY)) {
            return new StringListPropertyDTO((StringListProperty) step.getProperty(STRING_LIST_PROPERTY)).getValue();
        }
        return null;
    }

    public void setStringListProperty(List<String> stringListProperty) {
        StringListPropertyDTO dto = new StringListPropertyDTO();
        dto.setName(STRING_LIST_PROPERTY);
        dto.setValue(stringListProperty);
        step.addProperty(dto.getBusinessObject());
    }

    @SuppressWarnings("rawtypes")
    @JsonProperty(SUPPORTED_INPUT_PROPERTY)
    public List<SupportedInputDTO> getSupportedInputProperty() {
        if (step.hasProperty(SUPPORTED_INPUT_PROPERTY)) {
            return new SupportedInputsPropertyDTO((SupportedInputsProperty) step.getProperty(SUPPORTED_INPUT_PROPERTY)).getValue();
        }
        return null;
    }

    @SuppressWarnings("rawtypes")
    public void setSupportedInputProperty(List<SupportedInputDTO> supportedInputProperty) {
        SupportedInputsPropertyDTO dto = new SupportedInputsPropertyDTO();
        dto.setName(SUPPORTED_INPUT_PROPERTY);
        dto.setValue(supportedInputProperty);
        step.addProperty(dto.getBusinessObject());
    }

}
