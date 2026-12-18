import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

class Student {
    String name, roll, dept;
    double percentage;
    boolean placed;

    Student(String name, String roll, String dept, double percentage, boolean placed) {
        this.name = name;
        this.roll = roll;
        this.dept = dept;
        this.percentage = percentage;
        this.placed = placed;
    }

    public String toString() {
        return roll + " | " + name + " | " + dept + " | " + percentage + "% | " + (placed ? "Placed" : "Not Placed");
    }
}

public class PlacementRecordSystem extends Frame implements ActionListener {
    TextField tfName, tfRoll, tfDept, tfPercent, tfSearch;
    Checkbox cbPlaced;
    TextArea taDisplay;
    Button btnAdd, btnView, btnSearch, btnClear, btnExit;
    ArrayList<Student> students = new ArrayList<>();

    PlacementRecordSystem() {
        setTitle("Student Placement Record System");
        setSize(600, 500);
        setLayout(null);
        setBackground(new Color(245, 245, 245));

        Label lblTitle = new Label("STUDENT PLACEMENT RECORD SYSTEM", Label.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setBounds(60, 40, 480, 30);
        add(lblTitle);

        Label lblName = new Label("Name:");
        lblName.setBounds(100, 100, 100, 25);
        add(lblName);

        tfName = new TextField();
        tfName.setBounds(220, 100, 200, 25);
        add(tfName);

        Label lblRoll = new Label("Roll No:");
        lblRoll.setBounds(100, 140, 100, 25);
        add(lblRoll);

        tfRoll = new TextField();
        tfRoll.setBounds(220, 140, 200, 25);
        add(tfRoll);

        Label lblDept = new Label("Department:");
        lblDept.setBounds(100, 180, 100, 25);
        add(lblDept);

        tfDept = new TextField();
        tfDept.setBounds(220, 180, 200, 25);
        add(tfDept);

        Label lblPercent = new Label("Percentage:");
        lblPercent.setBounds(100, 220, 100, 25);
        add(lblPercent);

        tfPercent = new TextField();
        tfPercent.setBounds(220, 220, 200, 25);
        add(tfPercent);

        cbPlaced = new Checkbox("Placed");
        cbPlaced.setBounds(220, 260, 100, 25);
        add(cbPlaced);

        btnAdd = new Button("Add Record");
        btnAdd.setBounds(100, 300, 100, 30);
        add(btnAdd);

        btnView = new Button("View All");
        btnView.setBounds(210, 300, 100, 30);
        add(btnView);

        btnSearch = new Button("Search");
        btnSearch.setBounds(320, 300, 100, 30);
        add(btnSearch);

        btnClear = new Button("Clear");
        btnClear.setBounds(430, 300, 100, 30);
        add(btnClear);

        Label lblSearch = new Label("Enter Roll No:");
        lblSearch.setBounds(100, 340, 100, 25);
        add(lblSearch);

        tfSearch = new TextField();
        tfSearch.setBounds(220, 340, 200, 25);
        add(tfSearch);

        taDisplay = new TextArea();
        taDisplay.setBounds(100, 380, 430, 80);
        add(taDisplay);

        btnExit = new Button("Exit");
        btnExit.setBounds(250, 470, 100, 30);
        add(btnExit);

        btnAdd.addActionListener(this);
        btnView.addActionListener(this);
        btnSearch.addActionListener(this);
        btnClear.addActionListener(this);
        btnExit.addActionListener(this);

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                dispose();
            }
        });

        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnAdd) {
            try {
                String name = tfName.getText();
                String roll = tfRoll.getText();
                String dept = tfDept.getText();
                double percent = Double.parseDouble(tfPercent.getText());
                boolean placed = cbPlaced.getState();

                students.add(new Student(name, roll, dept, percent, placed));
                taDisplay.setText("Record Added Successfully!\nTotal Students: " + students.size());
                clearFields();
            } catch (Exception ex) {
                taDisplay.setText("Error: Invalid input. Please check fields.");
            }
        } else if (e.getSource() == btnView) {
            taDisplay.setText("---- All Student Records ----\n");
            for (Student s : students) {
                taDisplay.append(s.toString() + "\n");
            }
        } else if (e.getSource() == btnSearch) {
            String roll = tfSearch.getText();
            boolean found = false;
            for (Student s : students) {
                if (s.roll.equalsIgnoreCase(roll)) {
                    taDisplay.setText("Record Found:\n" + s.toString());
                    found = true;
                    break;
                }
            }
            if (!found) taDisplay.setText("No record found for Roll No: " + roll);
        } else if (e.getSource() == btnClear) {
            taDisplay.setText("");
            clearFields();
        } else if (e.getSource() == btnExit) {
            dispose();
        }
    }

    void clearFields() {
        tfName.setText("");
        tfRoll.setText("");
        tfDept.setText("");
        tfPercent.setText("");
        cbPlaced.setState(false);
    }

    public static void main(String[] args) {
        new PlacementRecordSystem();
    }
}
