package com.example.ItogEntity;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;


@SpringBootApplication
public class ItogEntityApplication extends Application {

	private static ConfigurableApplicationContext springContext;

	public static void main(String[] args) {
		launch(args);
	}
	@Override
	public void init() {
		springContext = SpringApplication.run(ItogEntityApplication.class);
	}

	@Override
	public void start(Stage primaryStage) throws Exception {
		FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/entities.fxml"));
		loader.setControllerFactory(springContext::getBean);
		Parent root = loader.load();
		primaryStage.setTitle("ItogEntity");
		primaryStage.setScene(new Scene(root));
		primaryStage.show();
	}

	@Override
	public void stop() {
		if (springContext != null) {
			springContext.close();
		}
	}
}