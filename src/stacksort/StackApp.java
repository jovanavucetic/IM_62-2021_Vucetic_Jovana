package stacksort;

import javax.swing.*;
import java.awt.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Stack;

public class StackApp extends JFrame {
    private final Stack<Circle> circleStack = new Stack<>();
    private final DefaultListModel<String> listModel = new DefaultListModel<>();
    private final JList<String> circleList = new JList<>(listModel);

    public StackApp() {
        super(); // prvo pozovi prazan super
        setTitle("Vucetic Jovana IM62/2021 - Stack App"); // <-- traženi format naslova

        JButton btnAdd = new JButton("Add Circle");
        JButton btnPop = new JButton("Pop Circle");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnPop);

        setLayout(new BorderLayout());
        add(buttonPanel, BorderLayout.NORTH);
        add(new JScrollPane(circleList), BorderLayout.CENTER);

        btnAdd.addActionListener(e -> {
            DlgCircleStack dlg = new DlgCircleStack(this, null);
            dlg.setVisible(true);
            if (!dlg.isConfirmed()) return;
            int r = dlg.getRadius();
            try {
                Circle c = createCircle(r);
                circleStack.push(c);
                listModel.addElement(c.toString());
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnPop.addActionListener(e -> {
            if (circleStack.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Stack is empty!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Circle removed = circleStack.pop();
            if (!listModel.isEmpty()) listModel.remove(listModel.size() - 1);
            JOptionPane.showMessageDialog(this, "Removed: " + removed, "Pop Circle",
                    JOptionPane.INFORMATION_MESSAGE);
        });

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(null);
    }

    private Circle createCircle(int r) {
        return new Circle(0, 0, r);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StackApp().setVisible(true));
    }
}
