package shape;

import common.Coordinate;

public class Shape {
    public String name = "";
    public Coordinate anchorCoordinate = new Coordinate(3, 0); // 0-indexed
    public Coordinate[][] forms = new Coordinate[7][7];
    public int formIndex = 0;

    public Shape(String n) {
        name = n;
    }

    public void setForm(int formIndex, Coordinate[] map) {
        forms[formIndex % 4] = map;
    }

    public void switchForm() {
        formIndex++;
        formIndex = formIndex % 4;
    }

    public Coordinate[] getForm() {
        return this.forms[this.formIndex];
    }

}
