/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package cap;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.util.*;
import java.util.List;
import javax.swing.Timer;

public class Slotgame extends JFrame {
    private static final int WIDTH = 1000;
    private static final int HEIGHT = 750;
    private static double globalBalance = 1000.0;
    private double balance;
    private JLabel balanceLabel;
    private SlotPanel slotPanel;
    private boolean is3x3 = false;

    // Symbol definitions: {name, color, baseMultiplier}
    private final Symbol[] SYMBOLS = {
        new Symbol("7",    new Color(255, 51, 51),  15.0),
        new Symbol("BAR",  new Color(212, 175, 55), 10.0),
        new Symbol("★",    new Color(0, 200, 255),   8.0),
        new Symbol("♦",    new Color(255, 122, 0),   5.0),
        new Symbol("♠",    new Color(153, 204, 51),  3.0),
        new Symbol("♣",    new Color(177, 182, 198), 2.0),
    };

    public Slotgame() {
        this.balance = globalBalance;
        setTitle("CAPDIA - Slots");
        setSize(WIDTH, HEIGHT);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(15, 33, 46));

        // ==================== TOP BAR ====================
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(20, 20, 20));
        topBar.setBorder(new EmptyBorder(10, 20, 10, 20));

        JButton homeButton = new JButton("← Home");
        homeButton.setBackground(new Color(35, 35, 35));
        homeButton.setForeground(Color.WHITE);
        homeButton.setFocusPainted(false);
        homeButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        homeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        homeButton.addActionListener(e -> {
            Slotgame.globalBalance = balance;
            new CAPDIA().setVisible(true);
            dispose();
        });

        JLabel title = new JLabel("SLOTS", SwingConstants.CENTER);
        title.setForeground(new Color(212, 175, 55));
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));

        balanceLabel = new JLabel("Balance: ₱" + String.format("%,.0f", balance), SwingConstants.RIGHT);
        balanceLabel.setForeground(new Color(0, 231, 1));
        balanceLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));

        topBar.add(homeButton, BorderLayout.WEST);
        topBar.add(title, BorderLayout.CENTER);
        topBar.add(balanceLabel, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // ==================== CENTER: SLOT PANEL ====================
        slotPanel = new SlotPanel();
        add(slotPanel, BorderLayout.CENTER);

        // ==================== BOTTOM: CONTROLS ====================
        JPanel controls = new JPanel();
        controls.setBackground(new Color(25, 25, 25));
        controls.setBorder(new EmptyBorder(15, 20, 15, 20));
        controls.setLayout(new FlowLayout(FlowLayout.CENTER, 25, 5));

        // Layout Toggle Switch
        JLabel modeLabel = new JLabel("3×3 Mode:");
        modeLabel.setForeground(Color.WHITE);
        modeLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JToggleButton modeToggle = new JToggleButton("OFF");
        modeToggle.setBackground(new Color(50, 50, 50));
        modeToggle.setForeground(Color.WHITE);
        modeToggle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        modeToggle.setFocusPainted(false);
        modeToggle.setPreferredSize(new Dimension(70, 35));
        modeToggle.setCursor(new Cursor(Cursor.HAND_CURSOR));
        modeToggle.addActionListener(e -> {
            is3x3 = modeToggle.isSelected();
            modeToggle.setText(is3x3 ? "ON" : "OFF");
            modeToggle.setBackground(is3x3 ? new Color(0, 231, 1) : new Color(50, 50, 50));
            modeToggle.setForeground(is3x3 ? Color.BLACK : Color.WHITE);
            slotPanel.rebuildGrid();
        });

        // Bet selector
        JLabel betLabel = new JLabel("Bet:");
        betLabel.setForeground(Color.WHITE);
        betLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        String[] bets = {"10", "50", "100", "250", "500"};
        JComboBox<String> betBox = new JComboBox<>(bets);
        betBox.setSelectedItem("100");
        betBox.setFont(new Font("Segoe UI", Font.BOLD, 14));
        betBox.setPreferredSize(new Dimension(100, 35));
        betBox.setBackground(new Color(35, 35, 35));
        betBox.setForeground(Color.WHITE);

        // Spin button
        JButton spinButton = new JButton("SPIN");
        spinButton.setBackground(new Color(0, 231, 1));
        spinButton.setForeground(Color.BLACK);
        spinButton.setFont(new Font("Segoe UI", Font.BOLD, 20));
        spinButton.setFocusPainted(false);
        spinButton.setPreferredSize(new Dimension(160, 50));
        spinButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        spinButton.addActionListener(e -> {
            if (slotPanel.isSpinning()) return;
            double bet = Double.parseDouble(betBox.getSelectedItem().toString());
            if (balance < bet) {
                JOptionPane.showMessageDialog(this,
                    "Not enough balance!",
                    "Insufficient Funds",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            balance -= bet;
            updateBalanceDisplay();
            slotPanel.spin(bet);
        });

        // Auto spin
        JToggleButton autoButton = new JToggleButton("Auto");
        autoButton.setBackground(new Color(50, 50, 50));
        autoButton.setForeground(Color.WHITE);
        autoButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        autoButton.setFocusPainted(false);
        autoButton.setPreferredSize(new Dimension(80, 40));
        autoButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        autoButton.addActionListener(e -> {
            slotPanel.setAuto(autoButton.isSelected());
            autoButton.setBackground(autoButton.isSelected() ? new Color(0, 150, 231) : new Color(50, 50, 50));
        });

        controls.add(modeLabel);
        controls.add(modeToggle);
        controls.add(Box.createHorizontalStrut(20));
        controls.add(betLabel);
        controls.add(betBox);
        controls.add(Box.createHorizontalStrut(15));
        controls.add(spinButton);
        controls.add(Box.createHorizontalStrut(10));
        controls.add(autoButton);

        add(controls, BorderLayout.SOUTH);
        setVisible(true);
    }

    private void updateBalanceDisplay() {
        balanceLabel.setText("Balance: ₱" + String.format("%,.0f", balance));
    }

    private void addWinnings(double amount) {
        balance += amount;
        updateBalanceDisplay();
    }

    // ==================== SYMBOL CLASS ====================
    private static class Symbol {
        String text;
        Color color;
        double multiplier;
        Symbol(String t, Color c, double m) { text = t; color = c; multiplier = m; }
    }

    // ==================== SLOT PANEL ====================
    class SlotPanel extends JPanel {
        private int cols = 5;
        private int rows = 3;
        private Symbol[][] grid;
        private Symbol[][] visibleGrid; // for animation
        private boolean[] stopped;
        private boolean spinning = false;
        private boolean autoSpin = false;
        private double currentBet = 0;
        private double lastWin = 0;
        private List<Point> winCells = new ArrayList<>();
        private int winFlashTicks = 0;
        private Timer spinTimer;
        private Random rand = new Random();

        public SlotPanel() {
            setBackground(new Color(15, 33, 46));
            rebuildGrid();
        }

        public void rebuildGrid() {
            cols = is3x3 ? 3 : 5;
            rows = 3;
            grid = new Symbol[cols][rows];
            visibleGrid = new Symbol[cols][rows];
            stopped = new boolean[cols];
            winCells.clear();
            for (int c = 0; c < cols; c++) {
                for (int r = 0; r < rows; r++) {
                    grid[c][r] = SYMBOLS[rand.nextInt(SYMBOLS.length)];
                    visibleGrid[c][r] = grid[c][r];
                }
                stopped[c] = true;
            }
            repaint();
        }

        public boolean isSpinning() { return spinning; }
        public void setAuto(boolean v) { autoSpin = v; }

        public void spin(double bet) {
            currentBet = bet;
            lastWin = 0;
            winCells.clear();
            winFlashTicks = 0;
            spinning = true;
            Arrays.fill(stopped, false);

            // Generate final results
            for (int c = 0; c < cols; c++) {
                for (int r = 0; r < rows; r++) {
                    grid[c][r] = SYMBOLS[rand.nextInt(SYMBOLS.length)];
                }
            }

            if (spinTimer != null && spinTimer.isRunning()) spinTimer.stop();

            spinTimer = new Timer(60, new ActionListener() {
                int tick = 0;
                int stopDelay = is3x3 ? 12 : 8;
                @Override
                public void actionPerformed(ActionEvent e) {
                    tick++;
                    // Randomize visible cells for columns not yet stopped
                    for (int c = 0; c < cols; c++) {
                        if (!stopped[c]) {
                            for (int r = 0; r < rows; r++) {
                                visibleGrid[c][r] = SYMBOLS[rand.nextInt(SYMBOLS.length)];
                            }
                        }
                    }
                    // Stop columns one by one
                    for (int c = 0; c < cols; c++) {
                        if (!stopped[c] && tick > (c + 1) * stopDelay + 5) {
                            stopped[c] = true;
                            for (int r = 0; r < rows; r++) {
                                visibleGrid[c][r] = grid[c][r];
                            }
                        }
                    }

                    // Check if all stopped
                    boolean allStopped = true;
                    for (boolean s : stopped) if (!s) allStopped = false;

                    if (allStopped) {
                        spinTimer.stop();
                        spinning = false;
                        evaluateWins();
                        if (autoSpin && balance >= currentBet) {
                            Timer t = new Timer(1200, ev -> {
                                if (balance >= currentBet) {
                                    balance -= currentBet;
                                    updateBalanceDisplay();
                                    spin(currentBet);
                                }
                            });
                            t.setRepeats(false);
                            t.start();
                        }
                    }
                    repaint();
                }
            });
            spinTimer.start();
        }

        private void evaluateWins() {
            winCells.clear();
            double totalWin = 0;

            // Check each row for consecutive matches from left
            for (int r = 0; r < rows; r++) {
                Symbol first = grid[0][r];
                int matchCount = 1;
                List<Point> lineCells = new ArrayList<>();
                lineCells.add(new Point(0, r));

                for (int c = 1; c < cols; c++) {
                    if (grid[c][r] == first) {
                        matchCount++;
                        lineCells.add(new Point(c, r));
                    } else {
                        break;
                    }
                }

                // Payout rules
                double mult = 0;
                if (cols == 5) {
                    if (matchCount >= 5) mult = first.multiplier * 3;
                    else if (matchCount >= 4) mult = first.multiplier * 1.5;
                    else if (matchCount >= 3) mult = first.multiplier * 0.8;
                } else {
                    if (matchCount >= 3) mult = first.multiplier * 1.2;
                }

                if (mult > 0) {
                    totalWin += currentBet * mult;
                    winCells.addAll(lineCells);
                }
            }

            // 3x3 diagonal checks
            if (is3x3) {
                // Top-left to bottom-right
                if (grid[0][0] == grid[1][1] && grid[1][1] == grid[2][2]) {
                    totalWin += currentBet * grid[0][0].multiplier * 2;
                    winCells.add(new Point(0,0));
                    winCells.add(new Point(1,1));
                    winCells.add(new Point(2,2));
                }
                // Top-right to bottom-left
                if (grid[2][0] == grid[1][1] && grid[1][1] == grid[0][2]) {
                    totalWin += currentBet * grid[2][0].multiplier * 2;
                    winCells.add(new Point(2,0));
                    winCells.add(new Point(1,1));
                    winCells.add(new Point(0,2));
                }
            }

            if (totalWin > 0) {
                lastWin = totalWin;
                addWinnings(totalWin);
                winFlashTicks = 30;
                Timer flashTimer = new Timer(50, e -> {
                    winFlashTicks--;
                    repaint();
                    if (winFlashTicks <= 0) ((Timer)e.getSource()).stop();
                });
                flashTimer.start();
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            // Background panel for reels
            int panelW = is3x3 ? 420 : 700;
            int panelH = 340;
            int panelX = (w - panelW) / 2;
            int panelY = (h - panelH) / 2 - 30;

            // Reel background
            g2.setColor(new Color(10, 25, 38));
            g2.fillRoundRect(panelX, panelY, panelW, panelH, 16, 16);
            g2.setColor(new Color(40, 60, 75));
            g2.setStroke(new BasicStroke(2));
            g2.drawRoundRect(panelX, panelY, panelW, panelH, 16, 16);

            if (visibleGrid == null) return;

            int cellW = panelW / cols;
            int cellH = panelH / rows;
            int symSize = Math.min(cellW, cellH) - 20;

            for (int c = 0; c < cols; c++) {
                for (int r = 0; r < rows; r++) {
                    int cx = panelX + c * cellW + cellW / 2;
                    int cy = panelY + r * cellH + cellH / 2;

                    // Cell background
                    boolean isWin = winCells.contains(new Point(c, r));
                    if (isWin && winFlashTicks > 0 && winFlashTicks % 4 < 2) {
                        g2.setColor(new Color(0, 231, 1, 120));
                        g2.fillRoundRect(panelX + c * cellW + 4, panelY + r * cellH + 4,
                                cellW - 8, cellH - 8, 10, 10);
                    } else {
                        g2.setColor(new Color(20, 40, 55));
                        g2.fillRoundRect(panelX + c * cellW + 4, panelY + r * cellH + 4,
                                cellW - 8, cellH - 8, 10, 10);
                    }

                    // Symbol
                    Symbol s = visibleGrid[c][r];
                    if (s != null) {
                        // Glow for high value symbols
                        if (s.multiplier >= 8.0) {
                            g2.setColor(new Color(s.color.getRed(), s.color.getGreen(), s.color.getBlue(), 60));
                            g2.fillOval(cx - symSize/2 - 6, cy - symSize/2 - 6, symSize + 12, symSize + 12);
                        }

                        g2.setColor(s.color);
                        g2.setFont(new Font("Segoe UI", Font.BOLD, symSize / 2 + 8));
                        FontMetrics fm = g2.getFontMetrics();
                        String txt = s.text;
                        int tx = cx - fm.stringWidth(txt) / 2;
                        int ty = cy + fm.getAscent() / 2 - 2;
                        g2.drawString(txt, tx, ty);
                    }
                }
            }

            // Last win display
            if (lastWin > 0) {
                g2.setColor(new Color(0, 231, 1));
                g2.setFont(new Font("Segoe UI", Font.BOLD, 24));
                String winText = "+₱" + String.format("%,.0f", lastWin);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(winText, (w - fm.stringWidth(winText)) / 2, panelY + panelH + 40);
            }

            // Mode indicator
            g2.setColor(new Color(177, 182, 198));
            g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
            String mode = is3x3 ? "3 × 3 Mode" : "5 × 3 Classic";
            g2.drawString(mode, 30, 30);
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
