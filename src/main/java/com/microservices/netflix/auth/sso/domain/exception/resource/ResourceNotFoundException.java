package com.microservices.netflix.auth.sso.domain.exception.resource;

import com.microservices.netflix.auth.sso.domain.exception.base.DomainException;

/**
 * Exception thrown when a requested resource is not found in the system.
 */
public class ResourceNotFoundException extends DomainException {

    private final String resourceName;
    private final String fieldName;
    private final Object fieldValue;

    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format("%s not found with %s : '%s'", resourceName, fieldName, fieldValue));
        this.resourceName = resourceName;
        this.fieldName = fieldName;
        this.fieldValue = fieldValue;
    }

    public String getResourceName() {
        return resourceName;
    }

    public String getFieldName() {
        return fieldName;
    }

    public Object getFieldValue() {
        return fieldValue;
    }
}
