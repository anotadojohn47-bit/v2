/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package cap;

import java.awt.*;
import java.net.URL;
import javax.swing.*;

public class PaymentPage extends JFrame {

    private JLabel qrLabel;
    private JLabel statusLabel;

    public PaymentPage() {
        setTitle("Deposit Funds");
        setSize(600, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(20, 20, 20));

        // Header Panel
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(25, 25, 25));
        JLabel headerLabel = new JLabel("Select Payment Method");
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        headerLabel.setForeground(Color.WHITE);
        headerPanel.add(headerLabel);
        add(headerPanel, BorderLayout.NORTH);

        // Buttons Panel - Grid layout to fit 4 payment options cleanly
        JPanel buttonPanel = new JPanel(new GridLayout(1, 4, 10, 10));
        buttonPanel.setBackground(new Color(20, 20, 20));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JButton gcashBtn = createPaymentButton("GCash", new Color(0, 122, 255));
        JButton applePayBtn = createPaymentButton("Apple Pay", new Color(100, 100, 100));
        JButton lazadaBtn = createPaymentButton("Lazada Pay", new Color(245, 100, 0));
        JButton instaPayBtn = createPaymentButton("InstaPay", new Color(220, 20, 60)); // Red highlight for InstaPay

        // Action Listeners
        gcashBtn.addActionListener(e -> generateRickrollQR("GCash"));
        applePayBtn.addActionListener(e -> generateRickrollQR("Apple Pay"));
        lazadaBtn.addActionListener(e -> generateRickrollQR("Lazada Pay"));
        instaPayBtn.addActionListener(e -> loadInstaPayQR());

        buttonPanel.add(gcashBtn);
        buttonPanel.add(applePayBtn);
        buttonPanel.add(lazadaBtn);
        buttonPanel.add(instaPayBtn);

        // Center Display Area (QR Code & Status)
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBackground(new Color(20, 20, 20));

        statusLabel = new JLabel("Click a payment method to generate QR Code", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        statusLabel.setForeground(Color.LIGHT_GRAY);
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        qrLabel = new JLabel();
        qrLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        qrLabel.setPreferredSize(new Dimension(280, 280));

        centerPanel.add(buttonPanel);
        centerPanel.add(Box.createVerticalStrut(15));
        centerPanel.add(statusLabel);
        centerPanel.add(Box.createVerticalStrut(15));
        centerPanel.add(qrLabel);

        add(centerPanel, BorderLayout.CENTER);

        // Footer Back Button
        JPanel footerPanel = new JPanel();
        footerPanel.setBackground(new Color(20, 20, 20));
        JButton backBtn = new JButton("Close");
        backBtn.setBackground(new Color(40, 40, 40));
        backBtn.setForeground(Color.WHITE);
        backBtn.setFocusPainted(false);
        backBtn.addActionListener(e -> dispose());
        footerPanel.add(backBtn);

        add(footerPanel, BorderLayout.SOUTH);
    }

    private JButton createPaymentButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // Loads local InstaPay image (ni.jpg)
    private void loadInstaPayQR() {
        statusLabel.setText("Scan QR Code to pay via InstaPay (DA**D JO*N B.)");
        try {
            ImageIcon icon = new ImageIcon(getClass().getResource("ni.jpg"));
            Image img = icon.getImage().getScaledInstance(260, 280, Image.SCALE_SMOOTH);
            qrLabel.setIcon(new ImageIcon(img));
        } catch (Exception ex) {
            statusLabel.setText("Error loading ni.jpg from package.");
            qrLabel.setIcon(null);
        }
    }

    // Dynamic Rickroll QR Generator for other payment methods
    private void generateRickrollQR(String method) {
        statusLabel.setText("Scan QR Code to pay via " + method + "...");
        qrLabel.setIcon(null);

        String rickrollUrl = "https://www.youtube.com/watch?v=dQw4w9WgXcQ";
        String qrApiUrl = "https://api.qrserver.com/v1/create-qr-code/?size=250x250&data=" + rickrollUrl;

        new Thread(() -> {
            try {
                ImageIcon icon = new ImageIcon(new URL(qrApiUrl));
                SwingUtilities.invokeLater(() -> qrLabel.setIcon(icon));
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> statusLabel.setText("Failed to load QR code."));
            }
        }).start();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
