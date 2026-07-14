package org.example.ui;

import javafx.util.StringConverter;
import org.example.model.Party;

public class PartyStringConverter extends StringConverter<Party> {

    @Override
    public String toString(Party party) {
        return party == null ? "" : party.getName();
    }

    @Override
    public Party fromString(String string) {
        return null; // not needed for ComboBox selection
    }
}