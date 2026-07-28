/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package cap;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.event.*;
import java.util.Random;
public class Plinko extends JFrame {

    private JLabel balanceLabel;
    private JLabel lastWinLabel;
    private JComboBox<String> betBox;
    private JButton dropButton;
    private JButton homeButton;
    private int balance = 1000;
private Timer timer;
private Random random = new Random();
private int ballX;
private int ballY;
private int currentRow;
private boolean ballMoving = false;
    public Plinko() {

        setTitle("CAPDIA - Plinko");
        setSize(1100, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(15, 15, 15));

        // ==================== TOP BAR ====================
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(20, 20, 20));
        topBar.setBorder(new EmptyBorder(10, 20, 10, 20));

        homeButton = new JButton("← Home");
        
        homeButton.setBackground(new Color(35, 35, 35));
        homeButton.setForeground(Color.WHITE);
        homeButton.setFocusPainted(false);
        homeButton.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JLabel title = new JLabel("PLINKO", SwingConstants.CENTER);
        title.setForeground(new Color(212, 175, 55));
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));

        balanceLabel = new JLabel("Balance: ₱1000", SwingConstants.RIGHT);
        balanceLabel.setForeground(Color.WHITE);
        balanceLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));

        topBar.add(homeButton, BorderLayout.WEST);
        topBar.add(title, BorderLayout.CENTER);
        topBar.add(balanceLabel, BorderLayout.EAST);

        add(topBar, BorderLayout.NORTH);

        // ==================== CONTROL PANEL ====================
        JPanel controls = new JPanel();
        controls.setBackground(new Color(25, 25, 25));
        controls.setBorder(new EmptyBorder(15, 20, 15, 20));
        controls.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 5));

        JLabel betLabel = new JLabel("Bet:");
        betLabel.setForeground(Color.WHITE);
        betLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));

        String[] bets = {"10", "50", "100", "250", "500"};
        betBox = new JComboBox<>(bets);
        betBox.setSelectedItem("100");
        betBox.setFont(new Font("Segoe UI", Font.BOLD, 16));
        betBox.setPreferredSize(new Dimension(120, 35));

        dropButton = new JButton("DROP BALL");
        dropButton.setBackground(new Color(212, 175, 55));
        dropButton.setForeground(Color.BLACK);
        dropButton.setFont(new Font("Segoe UI", Font.BOLD, 18));
        dropButton.setFocusPainted(false);
        dropButton.setPreferredSize(new Dimension(180, 45));

        controls.add(betLabel);
        controls.add(betBox);
        controls.add(dropButton);

        add(controls, BorderLayout.SOUTH);

        // ==================== CENTER PANEL ====================
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(new Color(15, 15, 15));
        centerPanel.setBorder(new EmptyBorder(10, 20, 20, 20));

        // Last win label
        lastWinLabel = new JLabel("Last Win: ₱0", SwingConstants.CENTER);
        lastWinLabel.setForeground(new Color(212, 175, 55));
        lastWinLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lastWinLabel.setBorder(new EmptyBorder(10, 0, 10, 0));

        centerPanel.add(lastWinLabel, BorderLayout.NORTH);

        // Board panel
        PlinkoBoard board = new PlinkoBoard();
        ballX = 450;
        ballY = 20;
        centerPanel.add(board, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        // ==================== HOME BUTTON ACTION ====================
        homeButton.addActionListener(e -> {
            new CAPDIA(); // return to home page
            dispose();
        });

        setVisible(true);
        dropButton.addActionListener(e -> {

    if(ballMoving)
        return;

    int bet = Integer.parseInt(
            betBox.getSelectedItem().toString());

    if(balance < bet){

        JOptionPane.showMessageDialog(
                this,
                "Not enough balance!");

        return;
    }

    balance -= bet;

    balanceLabel.setText("Balance: ₱" + balance);

    currentRow = 0;

    ballX = board.getWidth()/2;
    ballY = 20;

    ballMoving = true;

    dropButton.setEnabled(false);

    timer = new Timer(120,new ActionListener(){

        @Override
        public void actionPerformed(ActionEvent e){

            ballY += 45;

            if(random.nextBoolean())
                ballX += 35;
            else
                ballX -= 35;

            currentRow++;

            board.repaint();

            if(currentRow >= 8){

                timer.stop();

                ballMoving = false;

                dropButton.setEnabled(true);

            }

        }

    });

    timer.start();

});
    }
   
    // ==================== CUSTOM BOARD PANEL ====================
    class PlinkoBoard extends JPanel {

        private final int[] multipliers = {13, 10, 7, 4, 1, 4, 7, 10, 13};

        public PlinkoBoard() {
            setBackground(new Color(15, 15, 15));
        }

        @Override
protected void paintComponent(Graphics g) {
    super.paintComponent(g);

    Graphics2D g2 = (Graphics2D) g;
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON);

    int width = getWidth();
    int height = getHeight();

    int topY = 35;
    int rows = 8;
    int pegSpacingX = 70;
    int pegSpacingY = 45;
    int centerX = width / 2;

    // Ball start
    g2.setColor(new Color(212, 175, 55));
    g2.setColor(new Color(212,175,55));
    g2.fillOval(ballX-10,ballY-10,20,20);

    // Draw pegs
    g2.setColor(new Color(180, 180, 180));

    for (int row = 0; row < rows; row++) {

        int pegs = row + 1;
        int startX = centerX - (pegs - 1) * pegSpacingX / 2;
        int y = topY + row * pegSpacingY;

        for (int col = 0; col < pegs; col++) {

            int x = startX + col * pegSpacingX;
            g2.fillOval(x - 6, y - 6, 12, 12);

        }
    }

    // ---------- MULTIPLIER SLOTS ----------
    int slotCount = multipliers.length;
    int slotWidth = 70;
    int totalWidth = slotCount * slotWidth;

    // Center the slots under the board
    int startX = (width - totalWidth) / 2;

    // Always keep slots at bottom
    int slotY = height - 80;

    for (int i = 0; i < slotCount; i++) {

        int x = startX + i * slotWidth;

        if (multipliers[i] == 1) {
            g2.setColor(new Color(180, 50, 50));
        } else if (multipliers[i] >= 10) {
            g2.setColor(new Color(212, 175, 55));
        } else {
            g2.setColor(new Color(70, 70, 70));
        }

        g2.fillRoundRect(x, slotY, slotWidth - 5, 45, 10, 10);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 18));

        String text = multipliers[i] + "x";

        FontMetrics fm = g2.getFontMetrics();

        int tx = x + (slotWidth - 5 - fm.stringWidth(text)) / 2;
        int ty = slotY + 28;

        g2.drawString(text, tx, ty);
    }

    // Border
    g2.setColor(new Color(50, 50, 50));
    g2.setStroke(new BasicStroke(3));
    g2.drawRoundRect(20, 10, width - 40, height - 20, 20, 20);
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
