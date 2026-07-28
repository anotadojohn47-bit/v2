/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package cap;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

public class Plinkos extends JFrame {
    private static final int WIDTH = 900;
    private static final int HEIGHT = 700;
    private static double globalBalance = 1000.0;
    private double balance;
    private JLabel balanceLabel;

    public Plinkos() {
        this.balance = globalBalance;

        setTitle("CAPDIA - Plinko");
        setSize(WIDTH, HEIGHT);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        PlinkoPanel gamePanel = new PlinkoPanel();
        ControlPanel controlPanel = new ControlPanel(gamePanel);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, controlPanel, gamePanel);
        splitPane.setDividerLocation(260);
        splitPane.setEnabled(false);
        splitPane.setBorder(null);

        add(splitPane);
    }

    public void updateBalanceDisplay() {
        if (balanceLabel != null) {
            balanceLabel.setText("Balance: ₱" + String.format("%,.0f", balance));
        }
    }

    // Control Sidebar Panel
    class ControlPanel extends JPanel {
        private JComboBox<String> riskCombo;
        private JComboBox<Integer> rowsCombo;
        private JComboBox<String> betCombo;
        private JButton dropButton;
        private JButton homeButton;
        private PlinkoPanel gamePanel;

        public ControlPanel(PlinkoPanel gamePanel) {
            this.gamePanel = gamePanel;
            setBackground(new Color(26, 44, 56));
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

            Font labelFont = new Font("Arial", Font.BOLD, 12);
            Color textColor = new Color(177, 182, 198);
            Color inputBg = new Color(15, 33, 46);

            // HOME BUTTON
            homeButton = new JButton("← Home");
            homeButton.setBackground(new Color(35, 35, 35));
            homeButton.setForeground(Color.WHITE);
            homeButton.setFont(new Font("Arial", Font.BOLD, 12));
            homeButton.setFocusPainted(false);
            homeButton.setMaximumSize(new Dimension(Short.MAX_VALUE, 35));
            homeButton.setAlignmentX(Component.LEFT_ALIGNMENT);
            homeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
            homeButton.addActionListener(e -> {
                Plinkos.globalBalance = balance;
                new CAPDIA().setVisible(true);
                Plinkos.this.dispose();
            });

            // BALANCE
            JLabel balLabel = new JLabel("Balance: ₱" + String.format("%,.0f", balance));
            balLabel.setForeground(new Color(0, 231, 1));
            balLabel.setFont(new Font("Arial", Font.BOLD, 16));
            balLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            Plinkos.this.balanceLabel = balLabel;

            // BET CONFIGURATION
            JLabel betLabel = new JLabel("BET AMOUNT");
            betLabel.setForeground(textColor);
            betLabel.setFont(labelFont);
            betLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

            String[] bets = {"10", "50", "100", "250", "500"};
            betCombo = new JComboBox<>(bets);
            betCombo.setSelectedItem("100");
            styleComponent(betCombo, inputBg);

            // Risk Configuration
            JLabel riskLabel = new JLabel("RISK LEVEL");
            riskLabel.setForeground(textColor);
            riskLabel.setFont(labelFont);
            riskLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

            riskCombo = new JComboBox<>(new String[]{"Low", "Medium", "High"});
            riskCombo.setSelectedItem("Medium");
            styleComponent(riskCombo, inputBg);

            // Rows Configuration
            JLabel rowsLabel = new JLabel("ROWS");
            rowsLabel.setForeground(textColor);
            rowsLabel.setFont(labelFont);
            rowsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

            Integer[] rowChoices = {8, 9, 10, 11, 12, 13, 14, 15, 16};
            rowsCombo = new JComboBox<>(rowChoices);
            rowsCombo.setSelectedItem(12);
            styleComponent(rowsCombo, inputBg);

            // Action Handlers
            ActionListener changeListener = e -> {
                String risk = ((String) riskCombo.getSelectedItem()).toLowerCase();
                int rows = (Integer) rowsCombo.getSelectedItem();
                gamePanel.updateBoardConfig(risk, rows);
            };
            riskCombo.addActionListener(changeListener);
            rowsCombo.addActionListener(changeListener);

            // Drop Ball Action Button
            dropButton = new JButton("BET / DROP BALL");
            dropButton.setBackground(new Color(0, 231, 1));
            dropButton.setForeground(Color.BLACK);
            dropButton.setFont(new Font("Arial", Font.BOLD, 14));
            dropButton.setFocusPainted(false);
            dropButton.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
            dropButton.setMaximumSize(new Dimension(Short.MAX_VALUE, 50));
            dropButton.setAlignmentX(Component.LEFT_ALIGNMENT);
            dropButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

            dropButton.addActionListener(e -> {
                double bet = Double.parseDouble(betCombo.getSelectedItem().toString());
                if (balance < bet) {
                    JOptionPane.showMessageDialog(
                            Plinkos.this,
                            "Not enough balance to place this bet!",
                            "Insufficient Funds",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }
                balance -= bet;
                updateBalanceDisplay();
                gamePanel.spawnBall(bet);
            });

            // Assembly
            add(homeButton);
            add(Box.createRigidArea(new Dimension(0, 20)));
            add(balLabel);
            add(Box.createRigidArea(new Dimension(0, 25)));
            add(betLabel);
            add(Box.createRigidArea(new Dimension(0, 8)));
            add(betCombo);
            add(Box.createRigidArea(new Dimension(0, 20)));
            add(riskLabel);
            add(Box.createRigidArea(new Dimension(0, 8)));
            add(riskCombo);
            add(Box.createRigidArea(new Dimension(0, 20)));
            add(rowsLabel);
            add(Box.createRigidArea(new Dimension(0, 8)));
            add(rowsCombo);
            add(Box.createVerticalGlue());
            add(dropButton);

            changeListener.actionPerformed(null);
        }

        private void styleComponent(JComponent comp, Color bg) {
            comp.setBackground(bg);
            comp.setForeground(Color.WHITE);
            comp.setMaximumSize(new Dimension(Short.MAX_VALUE, 40));
            comp.setAlignmentX(Component.LEFT_ALIGNMENT);
        }
    }

    // Primary Canvas/Graphics Screen Render Engine
    class PlinkoPanel extends JPanel implements ActionListener {
        private String currentRisk = "medium";
        private int currentRows = 12;

        private List<Peg> pegs = new ArrayList<>();
        private List<Bucket> buckets = new ArrayList<>();
        private List<Ball> balls = new ArrayList<>();
        private List<Double> history = new ArrayList<>();

        private final double gravity = 0.22;
        private final double bounce = 0.42;
        private final double pegRadius = 4.0;
        private final double ballRadius = 6.0;

        public PlinkoPanel() {
            setBackground(new Color(15, 33, 46));
            Timer physicsTimer = new Timer(16, this);
            physicsTimer.start();
        }

        public void updateBoardConfig(String risk, int rows) {
            this.currentRisk = risk;
            this.currentRows = rows;
            initializeBoard();
        }

        private void initializeBoard() {
            pegs.clear();
            buckets.clear();
            balls.clear();

            int viewWidth = 640;
            double spacingY = 32.0;
            double spacingX = 34.0;
            double startY = 60.0;

            for (int r = 0; r < currentRows; r++) {
                int pegsInRow = r + 3;
                double rowWidth = (pegsInRow - 1) * spacingX;
                double startX = (viewWidth / 2.0) - (rowWidth / 2.0);

                for (int p = 0; p < pegsInRow; p++) {
                    pegs.add(new Peg(startX + p * spacingX, startY + r * spacingY));
                }
            }

            double[] mults = getMultiplierSpread(currentRisk, currentRows);
            double lastRowY = startY + (currentRows - 1) * spacingY;
            int totalBuckets = currentRows + 1;
            double bucketWidth = spacingX - 4.0;
            double bucketHeight = 25.0;
            double startX = (viewWidth / 2.0) - ((totalBuckets - 1) * spacingX / 2.0);

            for (int b = 0; b < totalBuckets; b++) {
                buckets.add(new Bucket(startX + b * spacingX, lastRowY + 35.0, bucketWidth, bucketHeight, mults[b]));
            }
        }

        public void spawnBall(double bet) {
            int viewWidth = 640;
            double jitter = (Math.random() - 0.5) * 4.0;
            balls.add(new Ball(viewWidth / 2.0 + jitter, 20.0, bet));
        }

        private double[] getMultiplierSpread(String risk, int rows) {
            if (risk.equals("low")) {
                if (rows == 8)  return new double[]{5.6, 1.6, 1.1, 1.0, 0.5, 1.0, 1.1, 1.6, 5.6};
                if (rows == 12) return new double[]{10, 4.3, 2, 1.4, 1.1, 1, 0.5, 1, 1.1, 1.4, 2, 4.3, 10};
                return new double[]{16, 9, 2, 1.4, 1.2, 1.1, 1, 0.5, 1, 0.5, 1, 1.1, 1.2, 1.4, 2, 9, 16};
            } else if (risk.equals("medium")) {
                if (rows == 8)  return new double[]{13, 3, 1.3, 0.7, 0.4, 0.7, 1.3, 3, 13};
                if (rows == 12) return new double[]{33, 11, 4, 2, 1.1, 0.6, 0.3, 0.6, 1.1, 2, 4, 11, 33};
                return new double[]{110, 41, 10, 5, 3, 1.5, 1, 0.5, 0.3, 0.5, 1, 1.5, 3, 5, 10, 41, 110};
            } else {
                if (rows == 8)  return new double[]{29, 4, 1.5, 0.3, 0.2, 0.3, 1.5, 4, 29};
                if (rows == 12) return new double[]{170, 33, 11, 4, 2, 0.2, 0.2, 0.2, 2, 4, 11, 33, 170};
                return new double[]{1000, 130, 26, 9, 4, 2, 0.2, 0.2, 0.2, 0.2, 0.2, 2, 4, 9, 26, 130, 1000};
            }
        }

        private Color getBucketColor(double mult) {
            if (mult >= 10.0) return new Color(255, 51, 51);
            if (mult >= 2.0) return new Color(255, 122, 0);
            if (mult >= 1.0) return new Color(230, 195, 0);
            if (mult >= 0.5) return new Color(153, 204, 51);
            return new Color(71, 96, 114);
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            List<Ball> deadBalls = new ArrayList<>();

            for (Ball ball : balls) {
                ball.vy += gravity;
                ball.x += ball.vx;
                ball.y += ball.vy;

                for (Peg peg : pegs) {
                    double dx = ball.x - peg.x;
                    double dy = ball.y - peg.y;
                    double dist = Math.sqrt(dx * dx + dy * dy);
                    double minDist = pegRadius + ballRadius;

                    if (dist < minDist) {
                        double overlap = minDist - dist;
                        double nx = dx / dist;
                        double ny = dy / dist;
                        ball.x += nx * overlap;
                        ball.y += ny * overlap;

                        double dot = ball.vx * nx + ball.vy * ny;
                        ball.vx = (ball.vx - 2.0 * dot * nx) * bounce;
                        ball.vy = (ball.vy - 2.0 * dot * ny) * bounce;

                        ball.vx += (Math.random() - 0.5) * 0.4;
                    }
                }

                for (Bucket bucket : buckets) {
                    if (ball.y >= bucket.y - bucket.height / 2.0 &&
                        ball.x >= bucket.x - bucket.width / 2.0 &&
                        ball.x <= bucket.x + bucket.width / 2.0 && !ball.isDead) {

                        ball.isDead = true;
                        deadBalls.add(ball);
                        bucket.flashTicks = 12;

                        double winnings = ball.bet * bucket.multiplier;
                        balance += winnings;
                        Plinkos.this.updateBalanceDisplay();

                        history.add(0, bucket.multiplier);
                        if (history.size() > 6) history.remove(history.size() - 1);
                    }
                }
            }

            balls.removeAll(deadBalls);

            for (Bucket b : buckets) {
                if (b.flashTicks > 0) b.flashTicks--;
            }

            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(new Color(177, 182, 198));
            for (Peg peg : pegs) {
                g2.fill(new Ellipse2D.Double(peg.x - pegRadius, peg.y - pegRadius, pegRadius * 2, pegRadius * 2));
            }

            for (Bucket b : buckets) {
                g2.setColor(getBucketColor(b.multiplier));
                double renderWidth = b.width;
                double renderHeight = b.height;

                if (b.flashTicks > 0) {
                    renderWidth *= 1.08;
                    renderHeight *= 1.08;
                }

                RoundRectangle2D rect = new RoundRectangle2D.Double(
                        b.x - renderWidth / 2.0, b.y - renderHeight / 2.0,
                        renderWidth, renderHeight, 6, 6
                );
                g2.fill(rect);

                g2.setColor(Color.BLACK);
                g2.setFont(new Font("Arial", Font.BOLD, 10));
                String text = b.multiplier + "x";
                FontMetrics fm = g2.getFontMetrics();
                int tx = (int) b.x - fm.stringWidth(text) / 2;
                int ty = (int) b.y + fm.getAscent() / 2 - 2;
                g2.drawString(text, tx, ty);
            }

            g2.setColor(new Color(255, 77, 77));
            for (Ball ball : balls) {
                g2.fill(new Ellipse2D.Double(ball.x - ballRadius, ball.y - ballRadius, ballRadius * 2, ballRadius * 2));
            }

            int logX = 550;
            int logY = 30;
            g2.setFont(new Font("Arial", Font.BOLD, 11));
            for (int i = 0; i < history.size(); i++) {
                double hMult = history.get(i);
                g2.setColor(getBucketColor(hMult));
                g2.fill(new RoundRectangle2D.Double(logX, logY + (i * 28), 55, 22, 4, 4));

                g2.setColor(Color.BLACK);
                String label = hMult + "x";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(label, logX + 27 - fm.stringWidth(label)/2, logY + (i * 28) + 15);
            }
        }

        private static class Peg {
            double x, y;
            Peg(double x, double y) { this.x = x; this.y = y; }
        }

        private static class Bucket {
            double x, y, width, height, multiplier;
            int flashTicks = 0;
            Bucket(double x, double y, double w, double h, double m) {
                this.x = x; this.y = y; this.width = w; this.height = h; this.multiplier = m;
            }
        }

        private static class Ball {
            double x, y;
            double vx = 0;
            double vy = 0;
            boolean isDead = false;
            double bet = 0;
            Ball(double x, double y) { this.x = x; this.y = y; }
            Ball(double x, double y, double bet) { this.x = x; this.y = y; this.bet = bet; }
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
