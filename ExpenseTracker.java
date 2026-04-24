import java.awt.*;
import java.awt.image.*;
import java.net.*;
import java.util.*;
import javax.imageio.ImageIO;
import javax.swing.*;

public class ExpenseTracker extends JFrame {

    CardLayout card = new CardLayout();
    JPanel mainPanel = new JPanel(card);

    String[] months = {"Jan","Feb","Mar","Apr","May","Jun",
                       "Jul","Aug","Sep","Oct","Nov","Dec"};

    String[] categories = {"Food","Travel","Shopping","Bills","Entertainment","Other"};

    Map<String, Map<String, ArrayList<Double>>> expenses = new HashMap<>();
    Map<String, Double> budgets = new HashMap<>();

    BufferedImage bgImage;

    public ExpenseTracker() {
        // Load background image from URL
        try {
            URL url = new URL("https://images.unsplash.com/photo-1707157284454-553ef0a4ed0d?q=80&w=1170&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=M3wxMjA3fDB8MHxwaG90by1wYWdlfHx8fGVufDB8fHx8fA%3D%3D");
            bgImage = ImageIO.read(url);
        } catch (Exception e) {
            System.out.println("Image not found");
        }

        setTitle("Expense Tracker");
        setSize(950, 650);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        mainPanel.add(createPanelWithBG(dashboard()), "Dashboard");
        mainPanel.add(createPanelWithBG(addExpense()), "Add");
        mainPanel.add(createPanelWithBG(budgetPage()), "Budget");
        mainPanel.add(createPanelWithBG(reportPage()), "Report");

        JScrollPane scrollPane = new JScrollPane(mainPanel,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        add(scrollPane);

        card.show(mainPanel, "Dashboard");
        setVisible(true);
    }

    // Wrap panel with background
    JPanel createPanelWithBG(JPanel content) {
        JPanel wrapper = new JPanel(new BorderLayout()) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (bgImage != null) {
                    g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), null);
                }
            }
        };
        wrapper.add(content, BorderLayout.CENTER);
        return wrapper;
    }

    JPanel dashboard() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        JLabel title = new JLabel("Expense Tracker", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 32));
        title.setForeground(Color.WHITE);
        p.add(title, BorderLayout.NORTH);

        JPanel btns = new JPanel(new GridLayout(2,2,20,20));
        btns.setOpaque(false);
        btns.setBorder(BorderFactory.createEmptyBorder(100,200,100,200));

        JButton add = new JButton("Add Expense");
        JButton budg = new JButton("Set Monthly Budget");
        JButton rep = new JButton("Reports & Analytics");
        JButton exit = new JButton("Exit");

        add.addActionListener(e -> card.show(mainPanel,"Add"));
        budg.addActionListener(e -> card.show(mainPanel,"Budget"));
        rep.addActionListener(e -> card.show(mainPanel,"Report"));
        exit.addActionListener(e -> System.exit(0));

        btns.add(add); btns.add(budg);
        btns.add(rep); btns.add(exit);

        p.add(btns, BorderLayout.CENTER);
        return p;
    }

    JPanel addExpense() {
        JPanel p = new JPanel(new GridLayout(7,2,10,10));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(50,150,50,150));

        JComboBox<String> monthBox = new JComboBox<>(months);
        JComboBox<String> categoryBox = new JComboBox<>(categories);
        JTextField amount = new JTextField();

        JButton add = new JButton("Add");
        JButton back = new JButton("Back");

        add.addActionListener(e -> {
            try {
                String month = monthBox.getSelectedItem().toString();
                String cat = categoryBox.getSelectedItem().toString();
                double amt = Double.parseDouble(amount.getText());

                expenses.putIfAbsent(month, new HashMap<>());
                expenses.get(month).putIfAbsent(cat, new ArrayList<>());
                expenses.get(month).get(cat).add(amt);

                double total = expenses.get(month).values().stream()
                        .flatMap(java.util.List::stream)
                        .mapToDouble(d -> d).sum();

                if(budgets.containsKey(month) && total > budgets.get(month)) {
                    JOptionPane.showMessageDialog(this,
                            "⚠ Budget exceeded for " + month);
                } else {
                    JOptionPane.showMessageDialog(this,"Expense Added");
                }
                amount.setText("");
            } catch(Exception ex) {
                JOptionPane.showMessageDialog(this,"Invalid Amount");
            }
        });

        back.addActionListener(e -> card.show(mainPanel,"Dashboard"));

        p.add(new JLabel("Month")); p.add(monthBox);
        p.add(new JLabel("Category")); p.add(categoryBox);
        p.add(new JLabel("Amount")); p.add(amount);
        p.add(add); p.add(back);

        return p;
    }

    JPanel budgetPage() {
        JPanel p = new JPanel(new GridLayout(5,2,10,10));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(50,150,50,150));

        JComboBox<String> month = new JComboBox<>(months);
        JTextField limit = new JTextField();

        JButton save = new JButton("Save Budget");
        JButton back = new JButton("Back");

        save.addActionListener(e -> {
            try {
                budgets.put(month.getSelectedItem().toString(),
                        Double.parseDouble(limit.getText()));
                JOptionPane.showMessageDialog(this,"Budget Set");
                limit.setText("");
            } catch(Exception ex) {
                JOptionPane.showMessageDialog(this,"Invalid Budget");
            }
        });

        back.addActionListener(e -> card.show(mainPanel,"Dashboard"));

        p.add(new JLabel("Month")); p.add(month);
        p.add(new JLabel("Budget Amount")); p.add(limit);
        p.add(save); p.add(back);

        return p;
    }

    JPanel reportPage() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        JButton back = new JButton("Back");
        back.addActionListener(e -> card.show(mainPanel,"Dashboard"));
        p.add(new ChartPanel(), BorderLayout.CENTER);
        p.add(back, BorderLayout.SOUTH);
        return p;
    }

    class ChartPanel extends JPanel {
        ChartPanel() {
            setPreferredSize(new Dimension(900, 800));
            setOpaque(false);
        }
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            int x = 50, base = 420;
            g.setFont(new Font("Arial", Font.BOLD, 16));
            g.setColor(Color.WHITE);
            g.drawString("Monthly Expense Comparison", 330, 30);

            for(String m : months) {
                double total = expenses.containsKey(m)
                        ? expenses.get(m).values().stream()
                          .flatMap(java.util.List::stream)
                          .mapToDouble(d -> d).sum()
                        : 0;

                int h = (int)Math.min(total / 5, 300);
                g.setColor(Color.BLUE);
                g.fillRect(x, base - h, 30, h);
                g.setColor(Color.WHITE);
                g.drawString(m, x - 3, base + 15);
                g.drawString("₹" + (int)total, x - 5, base - h - 5);

                x += 65;
            }

            int cy = 510;
            for(String c : categories) {
                double catTotal = expenses.values().stream()
                        .filter(map -> map.containsKey(c))
                        .flatMap(map -> map.get(c).stream())
                        .mapToDouble(d -> d).sum();

                g.drawString(c + ": ₹" + (int)catTotal, 350, cy);
                cy += 20;
            }
        }
    }

    public static void main(String[] args) {
        new ExpenseTracker();
    }
}
