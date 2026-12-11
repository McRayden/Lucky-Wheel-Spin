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
    	System.out.print(index);
        if (index >= 0 && index < options.size()) {
            options.set(index, option);
        }
    }
    public void moveUp (int index){
        if (index >0 && index <options.size()){
            WheelOption temp = options.get(index);
            options.set(index, options.get(index));
            options.set(index-1,temp);
        }
    }
    public void moveDown(int index){
        if(index >= 0 && index<options.size()-1){
            WheelOption temp = options.get(index);
            options.set(index,options.get(index+1));
            options.set(index+1,temp);
        }
    }
    public List<WheelOption> getOptions(){
        return options;
    }
    public Double totalWeight() {
    	double totalWeight=0;
    	for(WheelOption option:options){
            if(option.getWeight()>0){
                totalWeight+=option.getWeight();
            }
        }
    	return totalWeight;
    }
    public int getSize() {
    	return options.size();
    }
    public WheelOption spin(){
        if(options.isEmpty()){
            return null;
        }
        double totalWeight=0;
        for(WheelOption option:options){
            if(option.getWeight()>0){
                totalWeight+=option.getWeight();
            }
        }
        if(totalWeight<=0){
            return null;
        }
        double randomValue = random.nextDouble()*totalWeight;
        for (WheelOption option:options){
            if (option.getWeight()>0){
                randomValue-=option.getWeight();
                if(randomValue<0){
                    return option;
                }
            }
        }
        return options.get(options.size() - 1);
    }

    public void clear() {
        options.clear();
    }
}