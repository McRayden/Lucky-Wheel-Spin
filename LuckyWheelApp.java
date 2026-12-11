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
import javafx.scene.control.CheckBox;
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
import javafx.animation.Interpolator;
import javafx.animation.PauseTransition;
import javafx.animation.RotateTransition;
import javafx.util.Duration;
import javafx.scene.control.ListCell;
import javafx.scene.text.Text;

public class LuckyWheelApp extends Application {
	private int selectedIndex = -1;
	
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

	private Group wheelSegments = new Group();
	private VBox sideMenuContent;
	private Button spinButton;
	private RotateTransition rotation;
	private boolean spinning;
	private Label resultLabel = new Label("Ready to spin");	
	private CheckBox removeWinBox;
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
            
            spinButton = new Button("Spin");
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
            
          	resultLabel.setPrefWidth(width * 0.64);
			resultLabel.setWrapText(true);
			resultLabel.setAlignment(javafx.geometry.Pos.CENTER);
			resultLabel.setLayoutX(width * 0.35);
			resultLabel.setLayoutY(height * 0.92);

			wheelContent.getChildren().addAll(wheelOutline, wheelSegments,arrow,spinButton,resetButton,resultLabel);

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
            
            removeWinBox = new CheckBox("Remove Winner");
            
            HBox optionButtons = new HBox( 8, addButton, updateButton, removeButton, removeWinBox);

            HBox moveButtons = new HBox(8, moveUpButton, moveDownButton, clearButton);

            Label optionsLabel = new Label("\nWheel Items List");
            optionsList = new ListView<>();
            optionsList.setItems(obsWheelList);
			optionsList.setCellFactory(list -> new ListCell<WheelOption>() {
				protected void updateItem(WheelOption option, boolean empty) {
					super.updateItem(option, empty);
					if (empty || option == null) {
					setText(null);
					} else {
						setText(option.getName() + " (Weight: "+ option.getWeight() + ")" );
					}
				}
			});
            optionsList.setPlaceholder(new Label("No wheel options"));
            optionsList.setPrefHeight(height*0.45);
            optionsList.setMinHeight(height*0.3);
            
            optionsList.getSelectionModel().selectedItemProperty().addListener((obs, oldOption, selectedOption) -> populateFields(selectedOption));

            sideMenuContent = new VBox( 10, titleLabel, labels, inputs,optionButtons, moveButtons,optionsLabel, optionsList);
            sideMenuContent.setPadding(new Insets(15));
            sideMenuContent.setLayoutX(10);
            sideMenuContent.setLayoutY(10);
            sideMenuContent.setPrefWidth(width * 0.30);
            sideMenuContent.setMaxWidth(width * 0.30);

            root.getChildren().addAll(sideMenu, wheelContent, sideMenuContent);

            Scene scene = new Scene(root, width, height);
           if (getClass().getResource("application.css") != null) {
   			 scene.getStylesheets().add(getClass().getResource("application.css").toExternalForm());
           }

           primaryStage.setTitle("Luck Wheel Spinner");
           primaryStage.setResizable(false);
           primaryStage.setScene(scene);
           setArcs();
           primaryStage.show();
        } catch (Exception e) {
        	e.printStackTrace();
        }
    }
    // Update Method
    private void update() {
    	optionsList.getSelectionModel().clearSelection();
    	obsWheelList.setAll(wheelList.getOptions());

    	if (selectedIndex >= 0 && selectedIndex < obsWheelList.size()) {
    		optionsList.getSelectionModel().select(selectedIndex);
    		optionsList.scrollTo(selectedIndex);
    		populateFields(obsWheelList.get(selectedIndex));
    	} else {
    		nameField.clear();
    		weightField.setText("1");

    		colorPicker.setValue(
            Color.color(Math.random(), Math.random(), Math.random()));
    	}
    	wheelSegments.setRotate(0);
    	setArcs();
    	resultLabel.setText("Ready to spin!");
    }
    
    // Wheel Visual Methods
    private void wheelSpin() {
    	if (spinning) {
    		return;
    	}
    	WheelOption winner = wheelList.spin();
    	if (winner == null) {
        resultLabel.setText("Add an item with a positive weight first.");
        return;
    	}
    	double angle = 0;
    	double middle = 0;
    	double total = wheelList.totalWeight();

    	for (WheelOption option : wheelList.getOptions()) {
    		if (option.getWeight() <= 0) {
    			continue;
    		}
        double size = option.getWeight() / total * 360;
        if (option == winner) {
            middle = angle + size / 2;
            break;
        }
        angle += size;
    	}

    	double target = (middle - 90 + 360) % 360;
    	double current = (wheelSegments.getRotate() % 360 + 360) % 360;
    	wheelSegments.setRotate(current);
    	
    	PauseTransition pause = new PauseTransition(Duration.seconds(7));
    	pause.setOnFinished(event -> {
    	    update();
    	});
    	
    	setSpinning(true);
    	resultLabel.setText("Spinning...");
    	rotation = new RotateTransition( Duration.seconds(4), wheelSegments );
    	rotation.setByAngle( 1800 + (target - current + 360) % 360);
    	rotation.setInterpolator(Interpolator.EASE_OUT);
    	rotation.setOnFinished(e -> {
    		wheelSegments.setRotate(target);
    		resultLabel.setText( "Winner: " + winner.getName());
    		setSpinning(false);
    	});
    	rotation.play();
    	pause.play();
    	if (removeWinBox.isSelected()) {
    		wheelList.removeOption(wheelList.getOptions().indexOf(winner));
    	}
    }
    
    private void setArcs() {
    	double centerX = width * 0.67;
    	double centerY = height * 0.44;
    	double radius = height * 0.33;

    	Ellipse bounds = new Ellipse(centerX, centerY,radius + 5, radius + 5);
    	bounds.setFill(Color.TRANSPARENT);

    	wheelSegments.getChildren().setAll(bounds);

    	double total = wheelList.totalWeight();

    	if (total <= 0) {
    		return;
    	}

    	double angle = 0;

    	for (WheelOption option : wheelList.getOptions()) {
    		if (option.getWeight() <= 0) {
    			continue;
    		}
    		double size = option.getWeight() / total * 360;
    		Arc arc = new Arc( centerX, centerY, radius, radius, angle, size);

    		arc.setFill(option.getColor());
    		arc.setType(ArcType.ROUND);
        
    		if (wheelList.getSize() > 1) {
        		arc.setStroke(Color.BLACK);
        		arc.setStrokeWidth(3);
        		arc.setStrokeLineJoin( javafx.scene.shape.StrokeLineJoin.ROUND );
    		}
    		wheelSegments.getChildren().add(arc);
    		if (size >= 15) {
    			String name = option.getName();
    			if (name.length() > 12) {
    				name = name.substring(0, 9) + "...";
    			}
    			Text text = new Text(name);
            	text.setFont(Font.font(13));
            	Color c = option.getColor();
            	double light = 0.299 * c.getRed()+ 0.587 * c.getGreen() + 0.114 * c.getBlue();
            	text.setFill( light > 0.55 ? Color.BLACK : Color.WHITE);

            	double middle = Math.toRadians(angle + size / 2);
            	text.setX( centerX + radius * 0.6 * Math.cos(middle)- text.getLayoutBounds().getWidth() / 2 );
            	text.setY( centerY - radius * 0.6 * Math.sin(middle) + 5);
            	wheelSegments.getChildren().add(text);
    		}
        angle += size;
    	}
    }
    // Button Methods
	public void addButtonPress(ActionEvent event) {
	    if (spinning) {
	        return;
	    }
	    try {
	        wheelList.addOption(readItem(-1));
	        selectedIndex = -1;
	        update();
	    } catch (IllegalArgumentException ex) {
	        resultLabel.setText( "Enter a valid, nonnegative weight." );
	    }
	}
	
	private WheelOption readItem(int editingIndex) {
	    String name = nameField.getText().trim();
	
	    if (name.isEmpty()) {
	        name = "Item " + (wheelList.getSize() + 1);
	    }
	
	    String input = weightField.getText().trim();
	    double weight;
	
	    if (input.isEmpty()) {
	        weight = 1;
	    } else {
	        weight = Double.parseDouble(input);
	    }
	
	    if (!Double.isFinite(weight) || weight < 0) {
	        throw new IllegalArgumentException();
	    }
	
	    double total = weight;
	
	    for (int i = 0; i < wheelList.getSize(); i++) {
	        if (i != editingIndex) {
	            total += Math.max( 0,wheelList.getOptions().get(i).getWeight());
	        }
	    }
	
	    if (!Double.isFinite(total)) {
	        throw new IllegalArgumentException();
	    }
	
	    return new WheelOption(
	        name,
	        colorPicker.getValue(),
	        weight
	    );
	}
	
	public void updateButtonPress(ActionEvent event) {
	    if (spinning) {
	        return;
	    }
	
	    selectedIndex =optionsList.getSelectionModel().getSelectedIndex();
	
	    if (selectedIndex < 0) {
	        resultLabel.setText("Select an item to update.");
	        return;
	    }
	
	    try {
	        wheelList.updateOption(selectedIndex, readItem(selectedIndex) );
	        update();
	    } catch (IllegalArgumentException ex) {
	        resultLabel.setText( "Enter a valid, nonnegative weight." );
	    }
	}
	
	public void removeButtonPress(ActionEvent event) {
	    if (spinning) {
	        return;
	    }
	
	    selectedIndex =optionsList.getSelectionModel().getSelectedIndex();
	
	    if (selectedIndex < 0) {
	        resultLabel.setText("Select an item to remove.");
	        return;
	    }
	
	    wheelList.removeOption(selectedIndex);
	    selectedIndex = Math.min(selectedIndex, wheelList.getSize() - 1);
	    update();
	}
	
	public void upButtonPress(ActionEvent event) {
	    if (spinning) {
	        return;
	    }
	
	    selectedIndex = optionsList.getSelectionModel().getSelectedIndex();
	
	    if (selectedIndex > 0) {
	        wheelList.moveUp(selectedIndex);
	        selectedIndex--;
	        update();
	    }
	}
	
	public void downButtonPress(ActionEvent event) {
	    if (spinning) {
	        return;
	    }
	
	    selectedIndex = optionsList.getSelectionModel().getSelectedIndex();
	
	    if (selectedIndex >= 0&& selectedIndex < wheelList.getSize() - 1) {
	        wheelList.moveDown(selectedIndex);
	        selectedIndex++;
	        update();
	    }
	}
	
	public void clearButtonPress(ActionEvent event) {
	    if (spinning) {
	        return;
	    }
	
	    wheelList.clear();
	    selectedIndex = -1;
	    update();
	}
	
	public void spinButtonPress(ActionEvent event) {
	    wheelSpin();
	}
	
	public void resetButtonPress(ActionEvent event) {
	    if (rotation != null) {
	        rotation.stop();
	    }
	
	    setSpinning(false);
	
	    wheelList.clear();
	    selectedIndex = -1;
	    update();
	
	    colorPicker.setValue(Color.RED);
	}
	private void setSpinning(boolean value) {
		spinning = value;
		sideMenuContent.setDisable(value);
		spinButton.setDisable(value);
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
