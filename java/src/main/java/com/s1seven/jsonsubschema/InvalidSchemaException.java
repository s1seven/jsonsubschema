package com.s1seven.jsonsubschema;

/** Thrown if a schema is not valid according to its draft. */
public class InvalidSchemaException extends IllegalArgumentException {
  InvalidSchemaException(String message) {
    super(message);
  }
}
