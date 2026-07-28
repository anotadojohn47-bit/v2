/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package cap;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.*;
import javax.swing.*;
import javax.swing.Timer;

public class Roulette extends JFrame {

    private static final int WIDTH = 1000;
    private static final int HEIGHT = 750;
    private static double globalBalance = 1000.0;
    private double balance;
    private JLabel balanceLabel;

    // European Roulette order (37 pockets: 0 to 36)
    private static final int[] WHEEL_NUMBERS = {
        0, 32, 15, 19, 4, 21, 2, 25, 17, 34, 6, 27, 13, 36, 11, 30, 8, 23, 10,
        5, 24, 16, 33, 1, 20, 14, 31, 9, 22, 18, 29, 7, 28, 12, 35, 3, 26
    };

    private static final Set<Integer> RED_NUMBERS = new HashSet<>(Arrays.asList(
        1, 3, 5, 7, 9, 12, 14, 16, 18, 19, 21, 23, 25, 27, 30, 32, 34, 36
    ));

    private double currentSelectedChip = 10.0;
    private final Map<String, Double> currentBets = new HashMap<>();
    private double totalBetOnTable = 0.0;

    private WheelPanel wheelPanel;
    private BettingTablePanel tablePanel;
    private JLabel statusLabel;

    public Roulette() {
        this.balance = globalBalance;

        setTitle("CAPDIA - Stake Roulette");
        setSize(WIDTH, HEIGHT);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout());

        // TOP BAR
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(15, 33, 46));
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JButton homeButton = new JButton("← Home");
        homeButton.setBackground(new Color(35, 35, 35));
        homeButton.setForeground(Color.WHITE);
        homeButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        homeButton.setFocusPainted(false);
        homeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        homeButton.addActionListener(e -> {
            Roulette.globalBalance = balance;
            new CAPDIA().setVisible(true);
            Roulette.this.dispose();
        });

        balanceLabel = new JLabel("Balance: ₱" + String.format("%,.2f", balance));
        balanceLabel.setForeground(new Color(0, 231, 1));
        balanceLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));

        topBar.add(homeButton, BorderLayout.WEST);
        topBar.add(balanceLabel, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // CENTER SPLIT: Left Controls/Wheel, Right Table
        JPanel mainContainer = new JPanel(new BorderLayout());
        mainContainer.setBackground(new Color(15, 33, 46));

        // LEFT: Wheel & Status
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setPreferredSize(new Dimension(360, 600));
        leftPanel.setBackground(new Color(15, 33, 46));

        wheelPanel = new WheelPanel();
        statusLabel = new JLabel("PLACE YOUR BETS", SwingConstants.CENTER);
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));

        leftPanel.add(wheelPanel, BorderLayout.CENTER);
        leftPanel.add(statusLabel, BorderLayout.SOUTH);

        // RIGHT: Betting Table & Controls
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(new Color(15, 33, 46));

        tablePanel = new BettingTablePanel();

        // Control Toolbar
        JPanel controlBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        controlBar.setBackground(new Color(26, 44, 56));

        // Chip Selector Buttons
        double[] chipValues = {10, 50, 100, 250, 500};
        ButtonGroup chipGroup = new ButtonGroup();
        JPanel chipPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        chipPanel.setOpaque(false);

        for (double val : chipValues) {
            JToggleButton chipBtn = new JToggleButton("₱" + (int) val);
            chipBtn.setFont(new Font("Segoe UI", Font.BOLD, 11));
            chipBtn.setForeground(Color.WHITE);
            chipBtn.setBackground(new Color(40, 60, 80));
            chipBtn.setFocusPainted(false);
            chipBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            if (val == 10) chipBtn.setSelected(true);

            chipBtn.addActionListener(e -> currentSelectedChip = val);
            chipGroup.add(chipBtn);
            chipPanel.add(chipBtn);
        }

        JButton clearBtn = new JButton("Clear Bets");
        clearBtn.setBackground(new Color(200, 50, 50));
        clearBtn.setForeground(Color.WHITE);
        clearBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        clearBtn.setFocusPainted(false);
        clearBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        clearBtn.addActionListener(e -> clearBets());

        JButton spinBtn = new JButton("SPIN");
        spinBtn.setBackground(new Color(0, 231, 1));
        spinBtn.setForeground(Color.BLACK);
        spinBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        spinBtn.setPreferredSize(new Dimension(120, 40));
        spinBtn.setFocusPainted(false);
        spinBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        spinBtn.addActionListener(e -> spinWheel());

        controlBar.add(new JLabel("CHIP: "));
        controlBar.add(chipPanel);
        controlBar.add(clearBtn);
        controlBar.add(spinBtn);

        rightPanel.add(tablePanel, BorderLayout.CENTER);
        rightPanel.add(controlBar, BorderLayout.SOUTH);

        mainContainer.add(leftPanel, BorderLayout.WEST);
        mainContainer.add(rightPanel, BorderLayout.CENTER);

        add(mainContainer, BorderLayout.CENTER);
    }

    private void updateBalanceDisplay() {
        balanceLabel.setText("Balance: ₱" + String.format("%,.2f", balance));
    }

    private void placeBet(String key) {
        if (balance < currentSelectedChip) {
            JOptionPane.showMessageDialog(this, "Not enough balance!", "Insufficient Funds", JOptionPane.WARNING_MESSAGE);
            return;
        }

        balance -= currentSelectedChip;
        totalBetOnTable += currentSelectedChip;
        currentBets.put(key, currentBets.getOrDefault(key, 0.0) + currentSelectedChip);
        updateBalanceDisplay();
        tablePanel.repaint();
    }

    private void clearBets() {
        balance += totalBetOnTable;
        totalBetOnTable = 0.0;
        currentBets.clear();
        updateBalanceDisplay();
        tablePanel.repaint();
    }

    private void spinWheel() {
        if (totalBetOnTable == 0.0) {
            JOptionPane.showMessageDialog(this, "Please place a bet first!", "No Bets", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        wheelPanel.startSpin();
    }

    // Handles payouts after wheel stops
    private void calculatePayout(int winningNumber) {
        double totalPayout = 0.0;

        for (Map.Entry<String, Double> bet : currentBets.entrySet()) {
            String key = bet.getKey();
            double amount = bet.getValue();

            // Straight number bet
            if (key.startsWith("NUM_")) {
                int num = Integer.parseInt(key.substring(4));
                if (num == winningNumber) totalPayout += amount * 36;
            } 
            // Outside bets
            else switch (key) {
                case "RED":
                    if (RED_NUMBERS.contains(winningNumber)) totalPayout += amount * 2;
                    break;
                case "BLACK":
                    if (!RED_NUMBERS.contains(winningNumber) && winningNumber != 0) totalPayout += amount * 2;
                    break;
                case "EVEN":
                    if (winningNumber != 0 && winningNumber % 2 == 0) totalPayout += amount * 2;
                    break;
                case "ODD":
                    if (winningNumber != 0 && winningNumber % 2 != 0) totalPayout += amount * 2;
                    break;
                case "1-18":
                    if (winningNumber >= 1 && winningNumber <= 18) totalPayout += amount * 2;
                    break;
                case "19-36":
                    if (winningNumber >= 19 && winningNumber <= 36) totalPayout += amount * 2;
                    break;
                case "1ST_12":
                    if (winningNumber >= 1 && winningNumber <= 12) totalPayout += amount * 3;
                    break;
                case "2ND_12":
                    if (winningNumber >= 13 && winningNumber <= 24) totalPayout += amount * 3;
                    break;
                case "3RD_12":
                    if (winningNumber >= 25 && winningNumber <= 36) totalPayout += amount * 3;
                    break;
            }
        }

        balance += totalPayout;
        updateBalanceDisplay();

        if (totalPayout > 0) {
            statusLabel.setText("WINNER: " + winningNumber + "! Won ₱" + String.format("%,.2f", totalPayout));
            statusLabel.setForeground(new Color(0, 231, 1));
        } else {
            statusLabel.setText("RESULT: " + winningNumber + " | No Win");
            statusLabel.setForeground(new Color(255, 77, 77));
        }

        currentBets.clear();
        totalBetOnTable = 0;
        tablePanel.repaint();
    }

    // Interactive Animated Wheel Panel
    // Interactive Animated Wheel Panel
    class WheelPanel extends JPanel {
        private double angle = 0;
        private double speed = 0;
        private Timer spinTimer;

        public WheelPanel() {
            setOpaque(false);
        }

        public void startSpin() {
            speed = 0.35 + Math.random() * 0.25;
            statusLabel.setText("SPINNING...");
            statusLabel.setForeground(Color.WHITE);

            if (spinTimer != null && spinTimer.isRunning()) spinTimer.stop();

            spinTimer = new Timer(16, e -> {
                angle += speed;
                speed *= 0.988; // Deceleration rate

                if (speed < 0.001) {
                    spinTimer.stop();
                    speed = 0;

                    // FIXED HITBOX / ALIGNMENT LOGIC:
                    // 1. Convert current angle into a 0 to 2*PI range.
                    double normalizedAngle = angle % (2 * Math.PI);
                    if (normalizedAngle < 0) normalizedAngle += 2 * Math.PI;

                    // 2. Adjust for top arrow position (12 o'clock is -PI/2 relative to standard 3 o'clock math)
                    double arrowAngle = (3 * Math.PI / 2 - normalizedAngle) % (2 * Math.PI);
                    if (arrowAngle < 0) arrowAngle += 2 * Math.PI;

                    // 3. Determine winning slice index under the top arrow
                    double sliceAngle = 2 * Math.PI / WHEEL_NUMBERS.length;
                    int sliceIndex = (int) (arrowAngle / sliceAngle);

                    int winNum = WHEEL_NUMBERS[sliceIndex % WHEEL_NUMBERS.length];
                    calculatePayout(winNum);
                }
                repaint();
            });
            spinTimer.start();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int cx = getWidth() / 2;
            int cy = getHeight() / 2 - 10;
            int radius = 130;

            // Draw Outer Ring
            g2.setColor(new Color(20, 20, 20));
            g2.fillOval(cx - radius - 15, cy - radius - 15, (radius + 15) * 2, (radius + 15) * 2);

            // Draw Wheel Slices
            double sliceAngle = 2 * Math.PI / WHEEL_NUMBERS.length;
            for (int i = 0; i < WHEEL_NUMBERS.length; i++) {
                double currentSliceAngle = angle + (i * sliceAngle);
                int num = WHEEL_NUMBERS[i];

                if (num == 0) g2.setColor(new Color(0, 180, 80));
                else if (RED_NUMBERS.contains(num)) g2.setColor(new Color(230, 40, 50));
                else g2.setColor(new Color(30, 30, 30));

                Arc2D arc = new Arc2D.Double(
                        cx - radius, cy - radius, radius * 2, radius * 2,
                        Math.toDegrees(-currentSliceAngle), Math.toDegrees(-sliceAngle), Arc2D.PIE
                );
                g2.fill(arc);

                // Draw Pocket Numbers
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
                double textAngle = currentSliceAngle + sliceAngle / 2;
                int tx = (int) (cx + (radius - 20) * Math.cos(textAngle));
                int ty = (int) (cy + (radius - 20) * Math.sin(textAngle));

                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(String.valueOf(num), tx - fm.stringWidth(String.valueOf(num)) / 2, ty + 4);
            }

            // Draw Center Hub
            g2.setColor(new Color(212, 175, 55));
            g2.fillOval(cx - 35, cy - 35, 70, 70);

            // Draw Static Top Pointer Arrow (Target Indicator at 12 o'clock)
            g2.setColor(new Color(255, 215, 0));
            Polygon pointer = new Polygon();
            pointer.addPoint(cx, cy - radius + 8);
            pointer.addPoint(cx - 10, cy - radius - 15);
            pointer.addPoint(cx + 10, cy - radius - 15);
            g2.fill(pointer);
        }
    }
    // Interactive Stake-style Grid Betting Table
    class BettingTablePanel extends JPanel {

        private final Map<String, Rectangle> bettingAreas = new HashMap<>();

        public BettingTablePanel() {
            setBackground(new Color(15, 33, 46));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    for (Map.Entry<String, Rectangle> entry : bettingAreas.entrySet()) {
                        if (entry.getValue().contains(e.getPoint())) {
                            placeBet(entry.getKey());
                            break;
                        }
                    }
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            bettingAreas.clear();

            int startX = 60;
            int startY = 40;
            int cellW = 40;
            int cellH = 50;

            // 0 Pocket
            Rectangle zeroRect = new Rectangle(startX, startY, cellW, cellH * 3);
            drawBetCell(g2, zeroRect, "0", new Color(0, 180, 80), "NUM_0");

            // 1 - 36 Number Grid
            for (int col = 0; col < 12; col++) {
                for (int row = 0; row < 3; row++) {
                    int num = (col * 3) + (3 - row);
                    int x = startX + cellW + (col * cellW);
                    int y = startY + (row * cellH);

                    Rectangle rect = new Rectangle(x, y, cellW, cellH);
                    Color bg = RED_NUMBERS.contains(num) ? new Color(200, 40, 50) : new Color(30, 30, 30);
                    drawBetCell(g2, rect, String.valueOf(num), bg, "NUM_" + num);
                }
            }

            // Outside Bets (Dozens)
            int dozenY = startY + (cellH * 3) + 10;
            int dozenW = cellW * 4;
            drawBetCell(g2, new Rectangle(startX + cellW, dozenY, dozenW, cellH), "1st 12", new Color(26, 44, 56), "1ST_12");
            drawBetCell(g2, new Rectangle(startX + cellW + dozenW, dozenY, dozenW, cellH), "2nd 12", new Color(26, 44, 56), "2ND_12");
            drawBetCell(g2, new Rectangle(startX + cellW + (dozenW * 2), dozenY, dozenW, cellH), "3rd 12", new Color(26, 44, 56), "3RD_12");

            // Outside Bets (Red/Black, Even/Odd, Low/High)
            int evenY = dozenY + cellH + 5;
            int evenW = cellW * 2;
            drawBetCell(g2, new Rectangle(startX + cellW, evenY, evenW, cellH), "1-18", new Color(26, 44, 56), "1-18");
            drawBetCell(g2, new Rectangle(startX + cellW + evenW, evenY, evenW, cellH), "EVEN", new Color(26, 44, 56), "EVEN");
            drawBetCell(g2, new Rectangle(startX + cellW + (evenW * 2), evenY, evenW, cellH), "RED", new Color(200, 40, 50), "RED");
            drawBetCell(g2, new Rectangle(startX + cellW + (evenW * 3), evenY, evenW, cellH), "BLACK", new Color(30, 30, 30), "BLACK");
            drawBetCell(g2, new Rectangle(startX + cellW + (evenW * 4), evenY, evenW, cellH), "ODD", new Color(26, 44, 56), "ODD");
            drawBetCell(g2, new Rectangle(startX + cellW + (evenW * 5), evenY, evenW, cellH), "19-36", new Color(26, 44, 56), "19-36");
        }

        private void drawBetCell(Graphics2D g2, Rectangle r, String text, Color bg, String betKey) {
            bettingAreas.put(betKey, r);

            g2.setColor(bg);
            g2.fillRect(r.x, r.y, r.width, r.height);

            g2.setColor(new Color(60, 80, 100));
            g2.drawRect(r.x, r.y, r.width, r.height);

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            FontMetrics fm = g2.getFontMetrics();
            int tx = r.x + (r.width - fm.stringWidth(text)) / 2;
            int ty = r.y + (r.height + fm.getAscent()) / 2 - 3;
            g2.drawString(text, tx, ty);

            // Render Placed Bet Chip Overlay
            if (currentBets.containsKey(betKey)) {
                g2.setColor(new Color(0, 231, 1));
                g2.fillOval(r.x + r.width / 2 - 12, r.y + r.height / 2 - 12, 24, 24);

                g2.setColor(Color.BLACK);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 9));
                String betAmt = String.valueOf(currentBets.get(betKey).intValue());
                FontMetrics bFm = g2.getFontMetrics();
                g2.drawString(betAmt, r.x + r.width / 2 - bFm.stringWidth(betAmt) / 2, r.y + r.height / 2 + 3);
            }
        }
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
