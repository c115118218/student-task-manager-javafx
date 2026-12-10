package com.example.taskmanager;

import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Main extends Application {

    private final ObservableList<TaskItem> tasks = FXCollections.observableArrayList();
    private final Label summaryLabel = new Label("目前共有 0 項作業，已完成 0 項");
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy/MM/dd");

    @Override
    public void start(Stage stage) {
        Label title = new Label("學生課堂作業管理系統");
        title.setStyle("-fx-font-size: 25px; -fx-font-weight: bold; -fx-text-fill: #24476b;");

        Label subtitle = new Label("把每一份作業整理好，讓課業進度一目了然！");
        subtitle.setStyle("-fx-font-size: 13px; -fx-text-fill: #65758b;");

        TextField taskNameField = new TextField();
        taskNameField.setPromptText("例如：管理學心得報告");
        TextField subjectField = new TextField();
        subjectField.setPromptText("例如：管理學");
        DatePicker dueDatePicker = new DatePicker(LocalDate.now());

        Button addButton = new Button("新增作業");
        addButton.setStyle("-fx-background-color: #3978b9; -fx-text-fill: white; -fx-font-weight: bold;");
        Button completeButton = new Button("標記完成");
        Button deleteButton = new Button("刪除作業");

        GridPane inputGrid = new GridPane();
        inputGrid.setHgap(10);
        inputGrid.setVgap(8);
        inputGrid.add(new Label("作業名稱"), 0, 0);
        inputGrid.add(taskNameField, 1, 0);
        inputGrid.add(new Label("科目"), 2, 0);
        inputGrid.add(subjectField, 3, 0);
        inputGrid.add(new Label("截止日期"), 0, 1);
        inputGrid.add(dueDatePicker, 1, 1);
        inputGrid.add(addButton, 3, 1);
        GridPane.setHgrow(taskNameField, Priority.ALWAYS);
        GridPane.setHgrow(subjectField, Priority.ALWAYS);

        TableView<TaskItem> table = new TableView<>(tasks);
        table.setPlaceholder(new Label("目前沒有作業，試著新增一項吧！"));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<TaskItem, String> nameColumn = new TableColumn<>("作業名稱");
        nameColumn.setCellValueFactory(data -> data.getValue().nameProperty());

        TableColumn<TaskItem, String> subjectColumn = new TableColumn<>("科目");
        subjectColumn.setCellValueFactory(data -> data.getValue().subjectProperty());

        TableColumn<TaskItem, String> dateColumn = new TableColumn<>("截止日期");
        dateColumn.setCellValueFactory(data -> data.getValue().dueDateProperty());

        TableColumn<TaskItem, String> statusColumn = new TableColumn<>("完成狀態");
        statusColumn.setCellValueFactory(data -> data.getValue().statusProperty());

        table.getColumns().addAll(nameColumn, subjectColumn, dateColumn, statusColumn);
        table.setPrefHeight(300);

        HBox actionButtons = new HBox(10, completeButton, deleteButton);
        actionButtons.setAlignment(Pos.CENTER_RIGHT);

        summaryLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #315b7d;");

        addButton.setOnAction(event -> {
            String taskName = taskNameField.getText().trim();
            String subject = subjectField.getText().trim();
            LocalDate dueDate = dueDatePicker.getValue();

            if (taskName.isEmpty() || subject.isEmpty() || dueDate == null) {
                showMessage("資料尚未填寫完整", "請輸入作業名稱、科目並選擇截止日期。");
                return;
            }

            tasks.add(new TaskItem(taskName, subject, dueDate.format(dateFormatter), "未完成"));
            taskNameField.clear();
            subjectField.clear();
            dueDatePicker.setValue(LocalDate.now());
            updateSummary();
        });

        completeButton.setOnAction(event -> {
            TaskItem selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showMessage("尚未選擇作業", "請先在清單中點選一項作業。");
                return;
            }
            selected.setStatus("已完成");
            table.refresh();
            updateSummary();
        });

        deleteButton.setOnAction(event -> {
            TaskItem selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showMessage("尚未選擇作業", "請先在清單中點選要刪除的作業。");
                return;
            }
            tasks.remove(selected);
            updateSummary();
        });

        VBox root = new VBox(16, title, subtitle, new Separator(),
                new Label("新增作業"), inputGrid,
                new Label("我的作業清單"), table, actionButtons, summaryLabel);
        root.setPadding(new Insets(24));
        root.setStyle("-fx-background-color: #f3f7fb;");

        Scene scene = new Scene(root, 850, 600);
        stage.setTitle("學生課堂作業管理系統");
        stage.setScene(scene);
        stage.setMinWidth(700);
        stage.setMinHeight(520);
        stage.show();
    }

    private void updateSummary() {
        long completed = tasks.stream()
                .filter(task -> "已完成".equals(task.getStatus()))
                .count();
        summaryLabel.setText("目前共有 " + tasks.size() + " 項作業，已完成 " + completed + " 項");
    }

    private void showMessage(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static class TaskItem {
        private final StringProperty name;
        private final StringProperty subject;
        private final StringProperty dueDate;
        private final StringProperty status;

        public TaskItem(String name, String subject, String dueDate, String status) {
            this.name = new SimpleStringProperty(name);
            this.subject = new SimpleStringProperty(subject);
            this.dueDate = new SimpleStringProperty(dueDate);
            this.status = new SimpleStringProperty(status);
        }

        public StringProperty nameProperty() { return name; }
        public StringProperty subjectProperty() { return subject; }
        public StringProperty dueDateProperty() { return dueDate; }
        public StringProperty statusProperty() { return status; }
        public String getStatus() { return status.get(); }
        public void setStatus(String value) { status.set(value); }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
