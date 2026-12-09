package application;

import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;

public class LuckyWheelApp extends Application {
	@Override
	public void start(Stage primaryStage) {
	    try {
	    	Group root = new Group();
	        Screen primaryScreen = Screen.getPrimary();
	        Rectangle2D bounds = primaryScreen.getVisualBounds();
	        double width = bounds.getWidth() * 0.75;
	        double height = bounds.getHeight() * 0.75;
	        System.out.println(width + " x " + height);

	        // Left side menu outline
	        Rectangle sideMenu = new Rectangle(0, 0, width*0.33, height);
	        sideMenu.setFill(Color.WHITE);
	        sideMenu.setStroke(Color.BLACK);
	        sideMenu.setStrokeWidth(3);

	        // Wheel outline
	        Ellipse wheelOutline = new Ellipse(width*0.67, height*0.44, height*0.33, height*0.33);
	        wheelOutline.setFill(Color.WHITE);
	        wheelOutline.setStroke(Color.BLACK);
	        wheelOutline.setStrokeWidth(3);

	        root.getChildren().addAll(sideMenu, wheelOutline);

	        Scene scene = new Scene(root, width, height);
	        scene.getStylesheets().add(getClass().getResource("application.css").toExternalForm());

	        primaryStage.setTitle("Luck Wheel Spinner");
	        primaryStage.setResizable(false);
	        primaryStage.setScene(scene);
	        primaryStage.show();

	    } catch(Exception e) {
	        e.printStackTrace();
	    }
	}
	
	
	
	public static void wheelSegment() {
		
	}
	
	public static void main(String[] args) {
		launch(args);
		WheelModel wheel = new WheelModel();
		WheelOption w = new WheelOption();
		wheel.addOption(w);
		System.out.println(wheel.getOptions().size());
		wheel.addOption(w);
		System.out.println(wheel.getOptions().size());
	}
	
}
