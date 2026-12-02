package shape;

import common.Coordinate;

public class IShape extends Shape {
    public IShape() {
        super("I");
        Coordinate[] form0 = { new Coordinate(0, 1), new Coordinate(1, 1), new Coordinate(2, 1), new Coordinate(3, 1) };
        Coordinate[] form1 = { new Coordinate(2, 0), new Coordinate(2, 1), new Coordinate(2, 2), new Coordinate(2, 3) };
        Coordinate[] form2 = { new Coordinate(0, 2), new Coordinate(1, 2), new Coordinate(2, 2), new Coordinate(3, 2) };
        Coordinate[] form3 = { new Coordinate(1, 0), new Coordinate(1, 1), new Coordinate(1, 2), new Coordinate(1, 3) };

        this.setForm(0, form0);
        this.setForm(1, form1);
        this.setForm(2, form2);
        this.setForm(3, form3);
    }

}
