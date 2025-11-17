package org.project;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;


import java.sql.SQLException;
import java.util.List;
import java.util.Properties;
import java.io.FileInputStream;
import java.io.IOException;

public class ToDoApplication extends Application {

    private ToDoDAO todoDAO;
    private ObservableList<ToDo> todoData;
    private ListView<ToDo> todoListView;

    public static void main (String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage window) throws SQLException {

        try {
            Properties props = new Properties();

            FileInputStream in = new FileInputStream("config.properties");
            props.load(in);
            in.close();

            String dbUrl = props.getProperty("db.url");
            String dbUser = props.getProperty("db.user");
            String dbPass = props.getProperty("db.password");

            this.todoDAO = new ToDoDAO(dbUrl, dbUser, dbPass);
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }

        todoData = FXCollections.observableArrayList();
        refreshData();

        todoListView = new ListView<>(todoData);

        todoListView.setCellFactory(param -> new ToDoListCell());

        BorderPane layout = new BorderPane();
        layout.setTop(createInputBox());
        layout.setCenter(todoListView);

        Scene scene = new Scene(layout, 600, 400);
        window.setTitle("My To-Do List");
        window.setScene(scene);
        window.show();
    }

    private void refreshData() {
        try {
            List<ToDo> list = this.todoDAO.list();
            todoData.clear();
            todoData.addAll(list);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private HBox createInputBox() {
        TextField nameField = new TextField();
        nameField.setPromptText("Task Name");
        nameField.setPrefWidth(150);

        TextField descField = new TextField();
        descField.setPromptText("Enter Description");

        Button addButton = new Button("Add Task");

        addButton.setOnAction(event -> {
            String name = nameField.getText();
            String desc = descField.getText();

            if (!name.isEmpty()) {
                ToDo task = new ToDo(name, desc, false);
                try {
                    todoDAO.add(task);
                    refreshData();
                    nameField.clear();
                    descField.clear();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        });

        HBox inputBox = new HBox(10, nameField, descField, addButton);
        inputBox.setPadding(new Insets(10, 10, 10, 10));
        return inputBox;
    }

    private class ToDoListCell extends ListCell<ToDo> {

        private final CheckBox doneBox = new CheckBox();
        private final Text nameText = new Text();
        private final Label descLabel = new Label();
        private final Button deleteButton = new Button("Delete");
        private final HBox layout = new HBox(10);

        public ToDoListCell() {

            deleteButton.setStyle("-fx-text-fill: red;");
            deleteButton.setOnAction(event -> {
                ToDo item = getItem();
                if (item != null) {
                    try {
                        todoDAO.remove(item.getId());
                        refreshData();
                    } catch (SQLException e) {
                        e.printStackTrace();
                    }
                }
            });

            doneBox.setOnAction(event -> {
                ToDo item = getItem();
                if (item != null) {
                    try {
                        todoDAO.updateStatus(item.getId(), doneBox.isSelected());
                        refreshData();
                    } catch (SQLException e) {
                        e.printStackTrace();
                    }
                }
            });

            Pane spacer = new Pane();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            layout.getChildren().addAll(doneBox, nameText, descLabel, spacer, deleteButton);
            layout.setAlignment(Pos.CENTER_LEFT);
        }

        @Override
        protected void updateItem(ToDo item, boolean empty) {
            super.updateItem(item, empty);

            if (empty || item == null) {
                setText(null);
                setGraphic(null);
            } else {
                nameText.setText(item.getName());
                descLabel.setText("[" + item.getDescription() + "]");
                doneBox.setSelected(item.getDone());

                if (item.getDone()) {
                    nameText.setStrikethrough(true);
                } else {
                    nameText.setStrikethrough(false);
                }
                setGraphic(layout);
            }
        }
    }
}
