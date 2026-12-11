package alarm;

import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class home extends JFrame implements ActionListener {

    JButton btnAlarm = new JButton("Alarm");
    JButton btnMove = new JButton("Move");
    JTextField txtAddress = new JTextField("Symphony way 123");
    JButton[] numbers = new JButton[3];
    int[] code = {1, 3, 2};
    int step = 0;
    boolean armed = false;

    home() {
        super("Home");
        setLayout(new GridLayout(2, 3));
        add(btnAlarm);
        add(btnMove);
        add(txtAddress);
        btnMove.addActionListener(this);
        for (int i = 0; i < numbers.length; i++) {
            numbers[i] = new JButton("" + (i + 1));
            numbers[i].addActionListener(this);
            add(numbers[i]);
        }
        setSize(420, 140);
        setLocation(100, 100);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if (source == btnMove) {
            if (armed) {
                sendAlarm();
            }
            return;
        }
        for (int i = 0; i < numbers.length; i++) {
            if (source == numbers[i]) {
                pressed(i + 1);
            }
        }
    }

    void pressed(int number) {
        if (number == code[step]) {
            step++;
        } else {
            step = 0;
        }
        if (step == code.length) {
            step = 0;
            if (armed) {
                armed = false;
                btnAlarm.setText("Alarm");
            } else {
                armed = true;
                btnAlarm.setText("Armed");
            }
        }
    }

    void sendAlarm() {
        String houseAddress = txtAddress.getText();
        try (Socket socket = new Socket("localhost", 4321)) {
            DataOutputStream out = new DataOutputStream(socket.getOutputStream());
            out.writeUTF("Home");
            out.writeUTF(houseAddress);
            out.flush();
        } catch (IOException ex) {
            System.out.println("Could not reach the control room: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new home());
    }
}