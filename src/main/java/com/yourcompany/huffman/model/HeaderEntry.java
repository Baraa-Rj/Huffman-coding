package com.yourcompany.huffman.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

/**
 * Represents a row (field/value pair) in the Header Info TableView.
 */
public class HeaderEntry {
    private final StringProperty field = new SimpleStringProperty();
    private final StringProperty value = new SimpleStringProperty();

    public HeaderEntry(String field, String value) {
        setField(field);
        setValue(value);
    }

    public final String getField() { return field.get(); }
    public final void setField(String value) { this.field.set(value); }
    public StringProperty fieldProperty() { return field; }

    public final String getValue() { return value.get(); }
    public final void setValue(String value) { this.value.set(value); }
    public StringProperty valueProperty() { return value; }
} 