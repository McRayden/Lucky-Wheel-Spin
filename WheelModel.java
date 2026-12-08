package application;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class WheelModel {

    private final List<WheelOption> options;
    private final Random random;

    public WheelModel() {
        options = new ArrayList<>();
        random = new Random();
    }

    public void addOption(WheelOption option) {
        options.add(option);
    }

    public void removeOption(int index) {
        if (index >= 0 && index < options.size()) {
            options.remove(index);
        }
    }

    public void updateOption(int index, WheelOption option) {
        if (index >= 0 && index < options.size()) {
            options.set(index, option);
        }
    }
