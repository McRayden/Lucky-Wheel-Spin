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
			Screen primaryScreen = Screen.getPrimary();
			Rectangle2D bounds = primaryScreen.getVisualBounds();
			double width = bounds.getWidth();
			double height = bounds.getHeight();
			System.out.println("VRes: " + (int)width + "x" + (int)height);
			
			Circle wheelOutline = new Circle(1280,450,400);
			wheelOutline.setFill(Color.WHITE);
			wheelOutline.setStroke(Color.BLACK);
			wheelOutline.setStrokeWidth(5);
			
			Group root = new Group(wheelOutline);
			Scene scene = new Scene(root,width*.75,height*.75);
			scene.getStylesheets().add(getClass().getResource("application.css").toExternalForm());
			primaryStage.setTitle("Luck Wheel Spinner");
			primaryStage.setMaximized(false);
			primaryStage.setScene(scene);
			primaryStage.show();
		} catch(Exception e) {
			e.printStackTrace();
		}
	}
	
	public static void main(String[] args) {
		launch(args);
	}
	
}
