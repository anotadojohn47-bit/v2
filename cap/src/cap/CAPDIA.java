/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package cap;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;

public class CAPDIA extends JFrame {

    public CAPDIA() {
        setTitle("CAPDIA");
        setSize(1400, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        //==================== SIDEBAR ====================
        JPanel side = new JPanel();
        side.setPreferredSize(new Dimension(220, 800));
        side.setBackground(new Color(20, 20, 20));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));

        // Logo Image
        ImageIcon logoIcon = new ImageIcon(getClass().getResource("cap.png"));
        Image logoImg = logoIcon.getImage().getScaledInstance(170, 170, Image.SCALE_SMOOTH);
        JLabel logo = new JLabel(new ImageIcon(logoImg));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton dashboard = createButton("Dashboard");
        JButton games = createButton("Games");

        // Add Funds Button
        JButton addFundsBtn = createButton("+ Add Funds");
        addFundsBtn.setBackground(new Color(0, 180, 80)); // Green accent color
        addFundsBtn.addActionListener(e -> new PaymentPage().setVisible(true));

        side.add(Box.createVerticalStrut(40));
        side.add(logo);
        side.add(Box.createVerticalStrut(40));
        side.add(dashboard);
        side.add(Box.createVerticalStrut(15));
        side.add(games);
        side.add(Box.createVerticalStrut(15));
        side.add(addFundsBtn);
        side.add(Box.createVerticalGlue());

        add(side, BorderLayout.WEST);

        //==================== MAIN ====================
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(new Color(15, 15, 15));

        JPanel banner = new JPanel();
        banner.setPreferredSize(new Dimension(900, 300));
        banner.setBackground(new Color(25, 25, 25));
        banner.setLayout(null);

        JLabel title1 = new JLabel("THE WAY TO");
        title1.setForeground(Color.WHITE);
        title1.setFont(new Font("Segoe UI", Font.BOLD, 40));
        title1.setBounds(40, 30, 400, 50);

        JLabel title2 = new JLabel("CRYPTO PLAY");
        title2.setForeground(Color.WHITE);
        title2.setFont(new Font("Segoe UI", Font.BOLD, 40));
        title2.setBounds(40, 80, 400, 50);

        JLabel capdia = new JLabel("CAPDIA");
        capdia.setForeground(new Color(212, 175, 55));
        capdia.setFont(new Font("Segoe UI", Font.BOLD, 30));
        capdia.setBounds(40, 140, 300, 40);

        // Banner Image
        ImageIcon bannerIcon = new ImageIcon(getClass().getResource("cow.png"));
        Image bannerImg = bannerIcon.getImage().getScaledInstance(330, 240, Image.SCALE_SMOOTH);
        JLabel image = new JLabel(new ImageIcon(bannerImg));
        image.setBounds(620, 20, 330, 240);

        banner.add(title1);
        banner.add(title2);
        banner.add(capdia);
        banner.add(image);

        main.add(banner, BorderLayout.NORTH);

        //==================== GAMES ====================
        JPanel cards = new JPanel(new GridLayout(1, 4, 15, 15));
        cards.setBackground(new Color(15, 15, 15));
        cards.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Plinko card
        JPanel plinkoCard = createCard("Plinko", () -> {
            SwingUtilities.invokeLater(() -> new Plinkos().setVisible(true));
            dispose();
        });

        // Blackjack card (placeholder)
        JPanel blackjackCard = createCard("Blackjack");

        // Roulette card (now launches Roulette.java)
        JPanel rouletteCard = createCard("Roulette", () -> {
            SwingUtilities.invokeLater(() -> new Roulette().setVisible(true));
            dispose();
        });

        // Slots Deluxe card
        JPanel slotsCard = createCard("Slots Deluxe", () -> {
            SwingUtilities.invokeLater(() -> new Slotgame().setVisible(true));
            dispose();
        });

        cards.add(plinkoCard);
        cards.add(blackjackCard);
        cards.add(rouletteCard);
        cards.add(slotsCard);

        main.add(cards, BorderLayout.CENTER);
        add(main, BorderLayout.CENTER);
        setVisible(true);
    }

    JButton createButton(String text) {
        JButton b = new JButton(text);
        b.setMaximumSize(new Dimension(170, 45));
        b.setBackground(new Color(30, 30, 30));
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        return b;
    }

    JPanel createCard(String title) {
        return createCard(title, null);
    }

    JPanel createCard(String title, Runnable onClick) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(new Color(30, 30, 30));
        if (onClick != null) {
            p.setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        JLabel img = new JLabel("Image");
        img.setHorizontalAlignment(SwingConstants.CENTER);
        img.setPreferredSize(new Dimension(200, 150));
        img.setForeground(Color.WHITE);

        JLabel name = new JLabel(title, SwingConstants.CENTER);
        name.setForeground(Color.WHITE);
        name.setFont(new Font("Segoe UI", Font.BOLD, 18));

        p.add(img, BorderLayout.CENTER);
        p.add(name, BorderLayout.SOUTH);

        if (onClick != null) {
            MouseAdapter ma = new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    onClick.run();
                }
                @Override
                public void mouseEntered(MouseEvent e) {
                    p.setBackground(new Color(45, 45, 45));
                }
                @Override
                public void mouseExited(MouseEvent e) {
                    p.setBackground(new Color(30, 30, 30));
                }
            };
            p.addMouseListener(ma);
            img.addMouseListener(ma);
            name.addMouseListener(ma);
        }

        return p;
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
