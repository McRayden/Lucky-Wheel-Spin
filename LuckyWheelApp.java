package application;

import java.net.URL;
import javafx.animation.Interpolator;
import javafx.animation.RotateTransition;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.transform.Scale;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;

public class LuckyWheelApp extends Application {
    private WheelModel model = new WheelModel();
    private Group wheel = new Group();
    private ListView<String> optionList = new ListView<>();
    private TextField nameField = new TextField();
    private TextField weightField = new TextField("1");
    private ColorPicker colorPicker = new ColorPicker(Color.CORAL);
    private Label resultLabel = new Label("Ready to spin!");
    private Label messageLabel = new Label("Add your options to begin.");
    private Button spinButton = new Button("SPIN!");
    private VBox controls;
    private RotateTransition rotation;
    private final double centerX = 760, centerY = 310, radius = 250;

    @Override
    public void start(Stage primaryStage) {
        // Keep the screen-size setup from the original app.
        Screen primaryScreen = Screen.getPrimary();
        Rectangle2D bounds = primaryScreen.getVisualBounds();
        double width = bounds.getWidth();
        double height = bounds.getHeight();
        System.out.println("VRes: " + (int) width + "x" + (int) height);

        Label title = new Label("Lucky Wheel");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        optionList.setPrefHeight(220);
        nameField.setPromptText("Enter option name");
        colorPicker.setMaxWidth(Double.MAX_VALUE);
        Button addButton = new Button("Add");
        Button editButton = new Button("Edit");
        Button deleteButton = new Button("Delete");
        Button upButton = new Button("Move Up");
        Button downButton = new Button("Move Down");
        Button resetButton = new Button("Reset");
        for (Button button : new Button[]{addButton, editButton, deleteButton,
                upButton, downButton, spinButton, resetButton}) {
            button.setMinWidth(Region.USE_PREF_SIZE);
        }
        HBox editButtons = new HBox(12, addButton, editButton, deleteButton);
        HBox moveButtons = new HBox(12, upButton, downButton);
        editButtons.setAlignment(Pos.CENTER);
        moveButtons.setAlignment(Pos.CENTER);
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(330);
        controls = new VBox(12, title, optionList, new Label("Option Name:"), nameField,
                new Label("Weight:"), weightField, new Label("Choose Color:"), colorPicker,
                editButtons, moveButtons, messageLabel);
        controls.setPrefWidth(330);
        controls.setAlignment(Pos.TOP_CENTER);
        controls.setLayoutX(35);
        controls.setLayoutY(35);

        // Use Circle, Arc, and Group to build the wheel.
        drawWheel();
        Polygon pointer = new Polygon(747, 35, 773, 35, 760, 65);
        pointer.setFill(Color.BLACK);
        HBox spinButtons = new HBox(20, spinButton, resetButton);
        spinButtons.setAlignment(Pos.CENTER);
        spinButtons.setPrefWidth(600);
        spinButtons.setLayoutX(460);
        spinButtons.setLayoutY(595);
        spinButton.setStyle("-fx-background-color: coral; -fx-font-size: 20px; -fx-font-weight: bold;");
        resultLabel.setPrefWidth(600);
        resultLabel.setMaxWidth(600);
        resultLabel.setWrapText(true);
        resultLabel.setAlignment(Pos.CENTER);
        resultLabel.setFont(Font.font("Arial", 22));
        resultLabel.setLayoutX(460);
        resultLabel.setLayoutY(655);

        addButton.setOnAction(e -> saveOption(false));
        editButton.setOnAction(e -> saveOption(true));
        nameField.setOnAction(e -> saveOption(false));
        deleteButton.setOnAction(e -> {
            int index = optionList.getSelectionModel().getSelectedIndex();
            if (index < 0) messageLabel.setText("Select an option first.");
            else {
                model.removeOption(index);
                refreshList(-1);
                nameField.clear();
                messageLabel.setText("Option deleted.");
            }
        });
        upButton.setOnAction(e -> moveOption(-1));
        downButton.setOnAction(e -> moveOption(1));
        spinButton.setOnAction(e -> spinWheel());
        resetButton.setOnAction(e -> resetWheel());
        optionList.getSelectionModel().selectedIndexProperty().addListener((obs, oldValue, newValue) -> {
            int index = newValue.intValue();
            if (index >= 0 && index < model.getOptions().size()) {
                WheelOption option = model.getOptions().get(index);
                nameField.setText(option.getName());
                weightField.setText(Double.toString(option.getWeight()));
                colorPicker.setValue(option.getColor());
            }
        });

        Group content = new Group(controls, wheel, pointer, spinButtons, resultLabel);
        Group root = new Group(content);
        Scene scene = new Scene(root, width * .75, height * .75, Color.web("#F1ECF8"));
        // Scale the same layout to the window instead of using a fixed screen position.
        Scale scale = new Scale(1, 1, 0, 0);
        content.getTransforms().add(scale);
        Runnable fit = () -> {
            double value = Math.min(scene.getWidth() / 1100, scene.getHeight() / 760);
            scale.setX(value);
            scale.setY(value);
            content.setLayoutX((scene.getWidth() - 1100 * value) / 2);
            content.setLayoutY((scene.getHeight() - 760 * value) / 2);
        };
        scene.widthProperty().addListener((obs, oldValue, newValue) -> fit.run());
        scene.heightProperty().addListener((obs, oldValue, newValue) -> fit.run());
        fit.run();
        URL css = getClass().getResource("application.css");
        if (css != null) scene.getStylesheets().add(css.toExternalForm());
        primaryStage.setTitle("Luck Wheel Spinner");
        primaryStage.setMaximized(false);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void saveOption(boolean editing) {
        int index = optionList.getSelectionModel().getSelectedIndex();
        if (editing && index < 0) {
            messageLabel.setText("Select an option to edit.");
            return;
        }
        try {
            // Gather values from the controls and create a WheelOption.
            String name = nameField.getText().trim();
            double weight = Double.parseDouble(weightField.getText().trim());
            if (name.isEmpty() || !Double.isFinite(weight) || weight < 0) {
                messageLabel.setText("Enter a name and a weight of zero or greater.");
                return;
            }
            double total = weight;
            for (int i = 0; i < model.getOptions().size(); i++) {
                if (!editing || i != index) total += Math.max(0, model.getOptions().get(i).getWeight());
            }
            if (!Double.isFinite(total)) {
                messageLabel.setText("Please use smaller weights.");
                return;
            }
            WheelOption option = new WheelOption(name, colorPicker.getValue(), weight);
            if (editing) model.updateOption(index, option);
            else model.addOption(option);
            refreshList(editing ? index : -1);
            if (!editing) nameField.clear();
            messageLabel.setText(editing ? "Option updated." : "Option added.");
        } catch (NumberFormatException ex) {
            messageLabel.setText("Please enter a number for the weight.");
        }
    }

    private void moveOption(int direction) {
        int index = optionList.getSelectionModel().getSelectedIndex();
        int next = index + direction;
        if (index < 0) messageLabel.setText("Select an option first.");
        else if (next >= 0 && next < model.getOptions().size()) {
            if (direction == -1) model.moveUp(index);
            else model.moveDown(index);
            refreshList(next);
        }
    }

    private void refreshList(int selectedIndex) {
        optionList.getSelectionModel().clearSelection();
        optionList.getItems().clear();
        for (WheelOption option : model.getOptions()) {
            optionList.getItems().add(option.getName() + " (Weight: " + option.getWeight() + ")");
        }
        if (selectedIndex >= 0) optionList.getSelectionModel().select(selectedIndex);
        wheel.setRotate(0);
        drawWheel();
        resultLabel.setText("Ready to spin!");
    }

    private double totalWeight() {
        double total = 0;
        for (WheelOption option : model.getOptions()) {
            if (option.getWeight() > 0) total += option.getWeight();
        }
        return total;
    }

    private void drawWheel() {
        wheel.getChildren().clear();
        Circle wheelOutline = new Circle(centerX, centerY, radius);
        wheelOutline.setFill(Color.WHITE);
        wheelOutline.setStroke(Color.BLACK);
        wheelOutline.setStrokeWidth(5);
        wheel.getChildren().add(wheelOutline);
        double total = totalWeight();
        if (total <= 0) return;
        double startAngle = 0;
        for (WheelOption option : model.getOptions()) {
            if (option.getWeight() <= 0) continue;
            double sweep = option.getWeight() / total * 360;
            Arc segment = new Arc(centerX, centerY, radius, radius, startAngle, sweep);
            segment.setType(ArcType.ROUND);
            segment.setFill(option.getColor());
            segment.setStroke(Color.WHITE);
            wheel.getChildren().add(segment);
            if (sweep >= 15) {
                double middle = Math.toRadians(startAngle + sweep / 2);
                String name = option.getName();
                if (name.length() > 14) name = name.substring(0, 11) + "...";
                Text text = new Text(name);
                text.setFont(Font.font("Arial", 16));
                Color c = option.getColor();
                double light = .299 * c.getRed() + .587 * c.getGreen() + .114 * c.getBlue();
                text.setFill(light > .55 ? Color.BLACK : Color.WHITE);
                text.setX(centerX + radius * .6 * Math.cos(middle) - text.getLayoutBounds().getWidth() / 2);
                text.setY(centerY - radius * .6 * Math.sin(middle) + 5);
                wheel.getChildren().add(text);
            }
            startAngle += sweep;
        }
        wheel.getChildren().add(new Circle(centerX, centerY, 12, Color.WHITE));
    }

    private void spinWheel() {
        WheelOption winner = model.spin();
        if (winner == null) {
            messageLabel.setText("Add at least one option with a positive weight.");
            return;
        }
        double startAngle = 0, middleAngle = 0;
        double total = totalWeight();
        for (WheelOption option : model.getOptions()) {
            if (option.getWeight() <= 0) continue;
            double sweep = option.getWeight() / total * 360;
            if (option == winner) {
                middleAngle = startAngle + sweep / 2;
                break;
            }
            startAngle += sweep;
        }
        // Arc angles are counterclockwise. The wheel rotates clockwise.
        double target = (middleAngle - 90 + 360) % 360;
        double current = (wheel.getRotate() % 360 + 360) % 360;
        wheel.setRotate(current);
        controls.setDisable(true);
        spinButton.setDisable(true);
        resultLabel.setText("Spinning...");
        rotation = new RotateTransition(Duration.seconds(4), wheel);
        rotation.setByAngle(1800 + (target - current + 360) % 360);
        rotation.setInterpolator(Interpolator.EASE_OUT);
        rotation.setOnFinished(e -> {
            wheel.setRotate(target);
            resultLabel.setText("Winner: " + winner.getName());
            controls.setDisable(false);
            spinButton.setDisable(false);
        });
        rotation.play();
    }

    private void resetWheel() {
        if (rotation != null) rotation.stop();
        controls.setDisable(false);
        spinButton.setDisable(false);
        model.clear();
        refreshList(-1);
        nameField.clear();
        weightField.setText("1");
        colorPicker.setValue(Color.CORAL);
        messageLabel.setText("The wheel has been reset.");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
