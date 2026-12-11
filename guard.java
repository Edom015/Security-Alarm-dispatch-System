package alarm;

import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class guard extends JFrame implements ActionListener {

    JLabel label1 = new JLabel("No alarms");
    JButton btn1 = new JButton("On my way");
    JButton btn2 = new JButton("Send backup");
    Timer timer = new Timer(3000, this);
    String address = "No alarms";
    String guardAction = "No action";
    char phase = '0';

    guard() {
        super("Guard");
        setLayout(new FlowLayout());
        add(label1);
        add(btn1);
        add(btn2);
        btn1.setVisible(false);
        btn2.setVisible(false);
        btn1.addActionListener(this);
        btn2.addActionListener(this);
        setSize(380, 110);
        setLocation(100, 300);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
        timer.start();
    }

    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if (source == timer) {
            connect();
        } else if (source == btn1) {
            btn1Pressed();
        } else if (source == btn2) {
            guardAction = "Send backup";
            connect();
        }
    }

    void btn1Pressed() {
        if (phase == '0') {
            guardAction = "Guard on his way";
            btn1.setText("Arrived");
            phase = '1';
        } else if (phase == '1') {
            guardAction = "Guard arrived";
            btn1.setText("Location save");
            btn2.setVisible(true);
            phase = '2';
        } else if (phase == '2') {
            guardAction = "House is save";
            btn1.setVisible(false);
            btn2.setVisible(false);
            label1.setText("House is save");
            phase = '3';
        }
        connect();
    }

    void showAddress() {
        if (address.equals("No alarms")) {
            phase = '0';
            label1.setText("No alarms");
            btn1.setText("On my way");
            btn1.setVisible(false);
            btn2.setVisible(false);
        } else if (phase != '3') {
            label1.setText(address);
            btn1.setVisible(true);
        }
    }

    void connect() {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress("localhost", 4321), 1000);
            DataOutputStream out = new DataOutputStream(socket.getOutputStream());
            DataInputStream in = new DataInputStream(socket.getInputStream());
            out.writeUTF("Guard");
            address = in.readUTF();
            out.writeUTF(guardAction);
            out.flush();
            guardAction = "No action";
            showAddress();
        } catch (IOException ex) {
            label1.setText("Control room offline");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new guard());
    }
}