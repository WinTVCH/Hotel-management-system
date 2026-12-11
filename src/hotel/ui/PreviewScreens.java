package hotel.ui;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

final class PreviewScreens {
    private static final String STATUS = " (ยังบ่เสร็จ)";

    static Tab tab(String title, Node content){
        return new Tab(title + STATUS, content);
    }

    static Button action(String title){
        final Button button = new Button(title + STATUS);
        button.setDisable(true);
        return button;
    }

    Node dashboard(){
        final Label summary = new Label("ห้องที่มีแขก: —     เช็กอินวันนี้: —     เช็กเอาต์วันนี้: —     ยอดค้างชำระ: —");
        return page(
                section("สรุปวันนี้", summary),
                section("รายการเช็กอินวันนี้", table("รหัสการจอง", "ชื่อแขก", "ห้อง", "สถานะ"), action("เช็กอิน")),
                section("งานแม่บ้าน", table("ห้อง", "งาน", "ความเร่งด่วน", "ผู้รับผิดชอบ"),
                        new HBox(8, action("มอบหมายงาน"), action("ทำเสร็จแล้ว"))));
    }

    Node services(){
        final TabPane categories = new TabPane();
        categories.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        for (String category : new String[]{"อาหาร", "ซักรีด", "รถรับส่ง", "ทัวร์"}){
            categories.getTabs().add(tab(category, table("ชื่อบริการ", "ราคา", "รายละเอียด")));
        }
        final TextField stay = field("การเข้าพัก");
        final TextField quantity = field("จำนวน");
        return page(section("บริการเสริม", categories),
                section("เพิ่มค่าบริการ", new HBox(8, stay, quantity, action("เพิ่มลงในบิล"))));
    }

    Node reports(){
        final ComboBox<String> report = new ComboBox<>();
        report.getItems().addAll("การเข้าพัก", "รายได้", "แขก", "งานแม่บ้าน");
        report.getSelectionModel().selectFirst();
        report.setDisable(true);
        final DatePicker from = date("จากวันที่");
        final DatePicker to = date("ถึงวันที่");
        final TextArea result = new TextArea();
        result.setEditable(false);
        result.setPromptText("ผลรายงาน");
        result.setPrefRowCount(8);
        return page(section("รายงาน", new HBox(8, report, from, to, action("แสดงรายงาน")), result));
    }

    Node guestArea(){
        final TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.getTabs().addAll(
                tab("การเข้าพักของฉัน", guestStays()),
                tab("จองห้องด้วยตนเอง", guestBooking()),
                tab("เข้าสู่ระบบ", signIn()),
                tab("สมัครบัญชีแขก", registration()));
        return tabs;
    }

    private Node guestStays(){
        return page(
                section("การจองปัจจุบัน", new Label("รหัสการจอง: —     ห้อง: —     เช็กอิน: —     เช็กเอาต์: —"),
                        new HBox(8, action("เช็กอิน"), action("ชำระเงินและเช็กเอาต์"))),
                section("การจองอื่น ๆ", table("รหัสการจอง", "ห้อง", "เช็กอิน", "เช็กเอาต์", "สถานะ"), action("ยกเลิกการจอง")));
    }

    private Node guestBooking(){
        return page(
                section("ค้นหาห้องว่าง", new HBox(8, date("เช็กอิน"), date("เช็กเอาต์"), field("จำนวนแขก"), action("ค้นหา")),
                        table("ประเภทห้อง", "พักได้", "ราคาต่อคืน")),
                section("สรุปการจอง", new Label("ราคาห้อง: —     ส่วนลด: —     ยอดสุทธิ: —     เงินมัดจำ: —"),
                        action("ชำระมัดจำและจอง")));
    }

    private Node signIn(){
        final ComboBox<String> accountType = new ComboBox<>();
        accountType.getItems().addAll("พนักงาน", "แขก");
        accountType.getSelectionModel().selectFirst();
        accountType.setDisable(true);
        return page(section("เข้าสู่ระบบ", accountType, field("ชื่อผู้ใช้หรืออีเมล"), password("รหัสผ่าน"), action("เข้าสู่ระบบ")));
    }

    private Node registration(){
        return page(section("ข้อมูลส่วนตัว", field("ชื่อและนามสกุล"), field("เบอร์โทร"), field("เลขบัตรประชาชนหรือหนังสือเดินทาง")),
                section("บัญชีแขก", field("อีเมล"), password("รหัสผ่าน"), password("ยืนยันรหัสผ่าน"), action("สมัครบัญชี")));
    }

    private ScrollPane page(Node... content){
        final VBox body = new VBox(12, content);
        body.setPadding(new Insets(16));
        final ScrollPane scroll = new ScrollPane(body);
        scroll.setFitToWidth(true);
        return scroll;
    }

    private VBox section(String title, Node... content){
        final Label heading = new Label(title);
        heading.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        final VBox section = new VBox(8, heading);
        section.setPadding(new Insets(12));
        section.setStyle("-fx-background-color: -fx-control-inner-background; -fx-background-radius: 6;");
        section.getChildren().addAll(content);
        return section;
    }

    private TableView<String> table(String... columns){
        final TableView<String> table = new TableView<>();
        table.setPrefHeight(125);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPlaceholder(new Label("–"));
        for (String label : columns){
            final TableColumn<String, String> column = new TableColumn<>(label);
            column.setSortable(false);
            table.getColumns().add(column);
        }
        return table;
    }

    private TextField field(String prompt){
        final TextField field = new TextField();
        field.setPromptText(prompt);
        field.setDisable(true);
        return field;
    }

    private PasswordField password(String prompt){
        final PasswordField field = new PasswordField();
        field.setPromptText(prompt);
        field.setDisable(true);
        return field;
    }

    private DatePicker date(String prompt){
        final DatePicker picker = new DatePicker();
        picker.setPromptText(prompt);
        picker.setDisable(true);
        return picker;
    }
}
