package application;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Rectangle2D;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;

public class LuckyWheelApp extends Application {
	private int selectedIndex;
	
	private TextField nameField;
	private TextField weightField;
	private ColorPicker colorPicker;
	private WheelModel wheelList;
	private ListView<WheelOption> optionsList;
	private ObservableList<WheelOption> obsWheelList = FXCollections.observableArrayList();
	
	private double width;
	private double height;
	
	private Group root;
	private Group wheelContent;
    @Override
    public void start(Stage primaryStage) {
        try {
            root = new Group();
            wheelContent = new Group();
            wheelList = new WheelModel();

            Screen primaryScreen = Screen.getPrimary();
            Rectangle2D bounds = primaryScreen.getVisualBounds();
            width = bounds.getWidth() * 0.75;
            height = bounds.getHeight() * 0.75;

            // Left side menu outline
            Rectangle sideMenu = new Rectangle(0, 0, width * 0.33, height);
            sideMenu.setFill(Color.WHITE);
            sideMenu.setStroke(Color.BLACK);
            sideMenu.setStrokeWidth(3);

            // Wheel Content
            Ellipse wheelOutline = new Ellipse(width * 0.67, height * 0.44, height * 0.33, height * 0.33);
            wheelOutline.setFill(Color.WHITE);
            wheelOutline.setStroke(Color.BLACK);
            wheelOutline.setStrokeWidth(3);
            
            Polygon arrow = new Polygon();
            arrow.setStroke(Color.BLACK);
            arrow.setStrokeWidth(3);
            arrow.getPoints().setAll(width*0.67, height*0.1, width*0.69, height*0.05, width*0.65, height*0.05);
            
            Button spinButton = new Button("Spin");
            Button resetButton = new Button("Reset");
            spinButton.setOnAction(this::spinButtonPress);
            resetButton.setOnAction(this::resetButtonPress);
            spinButton.setMinSize(width*0.08, height*0.05);
            resetButton.setMinSize(width*0.08, height*0.05);
            spinButton.setFont(Font.font("System", FontWeight.BOLD, FontPosture.REGULAR, 20));
            resetButton.setFont(Font.font("System", FontWeight.BOLD, FontPosture.REGULAR, 20));
            spinButton.setLayoutX(width*0.48);
            spinButton.setLayoutY(height*0.82);
            resetButton.setLayoutX(width*0.78);
            resetButton.setLayoutY(height*0.82);
            
            wheelContent.getChildren().addAll(wheelOutline, arrow, spinButton, resetButton);

            // Option management controls
            Label titleLabel = new Label("Lucky Wheel Spinner");
            titleLabel.setFont(Font.font("System", FontWeight.BOLD, FontPosture.REGULAR, 32));

            Label nameLabel = new Label("Item Name");
            nameLabel.setPrefWidth(width*0.16);
            nameField = new TextField();
            nameField.setPrefWidth(width*0.16);
            nameField.setPromptText("Enter name");

            Label weightLabel = new Label("Weight");
            weightLabel.setPrefWidth(width*0.09);
            weightField = new TextField();
            weightField.setPrefWidth(width*0.09);
            weightField.setPromptText("Enter weight");

            Label colorLabel = new Label("Color");
            colorLabel.setPrefWidth(width*0.05);
            colorPicker = new ColorPicker(Color.RED);
            colorPicker.setPrefWidth(width*0.05);
            
            HBox labels = new HBox(10, nameLabel, colorLabel, weightLabel);
            HBox inputs = new HBox(10, nameField, colorPicker, weightField);
            
            // Side Menu Buttons
            Button addButton = new Button("Add");
            addButton.setOnAction(this::addButtonPress);
            
            Button updateButton = new Button("Update");
            updateButton.setOnAction(this::updateButtonPress);
            
            Button removeButton = new Button("Remove");
            removeButton.setOnAction(this::removeButtonPress);
            
            Button moveUpButton = new Button("▲");
            moveUpButton.setOnAction(this::upButtonPress);
            
            Button moveDownButton = new Button("▼");
            moveDownButton.setOnAction(this::downButtonPress);
            
            Button clearButton = new Button("Clear All");
            clearButton.setOnAction(this::clearButtonPress);
            
            HBox optionButtons = new HBox(8, addButton, updateButton, removeButton, moveUpButton, moveDownButton, clearButton);

            Label optionsLabel = new Label("\nWheel Items List");
            optionsList = new ListView<>();
            optionsList.setItems(obsWheelList);
            optionsList.setPlaceholder(new Label("No wheel options"));
            optionsList.setPrefHeight(height*0.45);
            optionsList.setMinHeight(height*0.3);
            
            optionsList.getSelectionModel().selectedItemProperty().addListener((obs, oldOption, selectedOption) -> populateFields(selectedOption));

            VBox sideMenuContent = new VBox(10, titleLabel, labels, inputs, optionButtons, optionsLabel, optionsList);
            sideMenuContent.setPadding(new Insets(15));
            sideMenuContent.setLayoutX(10);
            sideMenuContent.setLayoutY(10);
            sideMenuContent.setPrefWidth(width * 0.30);
            sideMenuContent.setMaxWidth(width * 0.30);

            root.getChildren().addAll(sideMenu, wheelContent, sideMenuContent);

            Scene scene = new Scene(root, width, height);
            scene.getStylesheets().add(getClass().getResource("application.css").toExternalForm());

            primaryStage.setTitle("Luck Wheel Spinner");
            primaryStage.setResizable(false);
            primaryStage.setScene(scene);
            primaryStage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    // Update Method
    private void update() {
    	setArcs();
    	obsWheelList.setAll(wheelList.getOptions());
    	
        if (selectedIndex >= 0 && selectedIndex < obsWheelList.size()) {
            optionsList.getSelectionModel().select(selectedIndex);
            optionsList.scrollTo(selectedIndex);
        } else {
            optionsList.getSelectionModel().clearSelection();
        }
        colorPicker.setValue(Color.rgb((int)(Math.random()*255), (int)(Math.random()*255), (int)(Math.random()*255)));
    	weightField.clear();
    	nameField.clear();
    }
    
    // Wheel Visual Methods
    
    private void wheelSpin() {
    	
    }
    
    private void setArcs() {
    	double angle = 0;
    	root.getChildren().removeIf(node -> node instanceof Arc);
    	for(WheelOption option:wheelList.getOptions()) {
    		if (option.getWeight()>0) {
    			Arc arc = new Arc(width*0.67,height*0.44,height*0.33, height*0.33, angle, (option.getWeight()/wheelList.totalWeight())*360);
    			arc.setFill(option.getColor());
    			arc.setType(ArcType.ROUND);
    			if (wheelList.getSize()>1) {
    				arc.setStroke(Color.BLACK);
        			arc.setStrokeWidth(3);
    			}
    			angle += (option.getWeight()/wheelList.totalWeight())*360;
    			root.getChildren().addAll(arc);
    		}
    	}
    }
    
    // Button Methods
    public void addButtonPress(ActionEvent event) {
    	if (!weightField.getText().isBlank() && !weightField.getText().isEmpty()) {
    		try {
    			if (!nameField.getText().equals("") && Double.parseDouble(weightField.getText()) >= 0) {
    				WheelOption item = new WheelOption(nameField.getText(), colorPicker.getValue(), Double.parseDouble(weightField.getText()));
    				wheelList.addOption(item);
    			} else if (nameField.getText().equals("") && Double.parseDouble(weightField.getText()) >= 0) {
    				WheelOption item = new WheelOption(wheelList.getSize(), colorPicker.getValue(), Double.parseDouble(weightField.getText()));
    				wheelList.addOption(item);
    			}
    		} catch (NumberFormatException e) { }
    	} else if (!nameField.getText().equals("") && weightField.getText().isBlank()) {
    		WheelOption item = new WheelOption(nameField.getText(), colorPicker.getValue());
    		wheelList.addOption(item);
    	} else {
    		WheelOption item = new WheelOption(wheelList.getSize(), colorPicker.getValue());
    		wheelList.addOption(item);
    	}
    	update();
    }
    
    public void updateButtonPress(ActionEvent event) {
    	
    	update();
    }

    public void removeButtonPress(ActionEvent event) {
    	
    	update();
    }
    
    public void upButtonPress(ActionEvent event) {

    	update();
    }
    
    public void downButtonPress(ActionEvent event) {
    	
    	update();
    }
    
    public void clearButtonPress(ActionEvent event) {
    	
    	update();
    }
    
    public void spinButtonPress(ActionEvent event) {
    	
    	update();
    }
    
    public void resetButtonPress(ActionEvent event) {
    	
    	update();
    }
    
    // Misc Methods
    private void populateFields(WheelOption option) {
        if (option == null) {
            return;
        }
        nameField.setText(option.getName());
        weightField.setText(Double.toString(option.getWeight()));
        colorPicker.setValue(option.getColor());
    }

    public static void main(String[] args) {
        launch(args);
    }
}
