package com.yourcompany.huffman.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

/**
 * Represents a row in the Huffman Code TableView.
 */
public class CodeEntry {
    private final StringProperty character = new SimpleStringProperty();
    private final StringProperty code = new SimpleStringProperty();

    public CodeEntry(String character, String code) {
        setCharacter(character);
        setCode(code);
    }

    public final String getCharacter() { return character.get(); }
    public final void setCharacter(String value) { this.character.set(value); }
    public StringProperty characterProperty() { return character; }

    public final String getCode() { return code.get(); }
    public final void setCode(String value) { this.code.set(value); }
    public StringProperty codeProperty() { return code; }
} 