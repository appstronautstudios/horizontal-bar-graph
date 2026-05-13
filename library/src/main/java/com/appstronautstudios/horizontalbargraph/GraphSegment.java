package com.appstronautstudios.horizontalbargraph;

import java.util.Objects;

public final class GraphSegment {
    private final String label;
    private final int value;
    private final int colour;

    public GraphSegment(String label, int value, int colour) {
        this.label = label;
        this.value = value;
        this.colour = colour;
    }

    public String label() {
        return label;
    }

    public int value() {
        return value;
    }

    public int colour() {
        return colour;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (GraphSegment) obj;
        return Objects.equals(this.label, that.label) &&
                this.value == that.value &&
                this.colour == that.colour;
    }

    @Override
    public int hashCode() {
        return Objects.hash(label, value, colour);
    }

    @Override
    public String toString() {
        return "BarSegment[" +
                "label=" + label + ", " +
                "value=" + value + ", " +
                "colour=" + colour + ']';
    }

}