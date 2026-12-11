package application;

import javafx.scene.paint.Color;

public class WheelOption {

    private String name;
    private Color color;
    private double weight;

    public WheelOption(int index, Color color) {
        this.name = "item" + index;
        this.color = color;
        this.weight = 1;
    }
    
    public WheelOption(String name, Color color) {
        this.name = name;
        this.color = color;
        this.weight = 1;
    }
    
    public WheelOption(int index, Color color, double weight) {
        this.name = "item" + index;
        this.color = color;
        this.weight = weight;
    }
    
    public WheelOption(String name, Color color, double weight) {
        this.name = name;
        this.color = color;
        this.weight = weight;
    }

    public String getName() {
        return name;
    }

    public Color getColor() {
        return color;
    }

    public double getWeight() {
        return weight;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }
    public String toString() {
    	String str = "";
    	str += "Name: " + name + " | Color: " + color + " | Weight: " + weight;
    	return str;
    }
}