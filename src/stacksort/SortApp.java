package stacksort;

import javax.swing.*;
import java.awt.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SortApp extends JFrame {
    private final DefaultListModel<Circle> circleListModel = new DefaultListModel<>();
    private final JList<Circle> lstCircles = new JList<>(circleListModel);

    public SortApp() {
        // ✅ Dodato ime, prezime i indeks u title
        super("Vucetic Jovana IM62/2021 - Sort App");

        JButton btnAdd = new JButton("Add Circle");
        JButton btnSort = new JButton("Sort by Area (desc)");
        JButton btnClear = new JButton("Clear");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnSort);
        buttonPanel.add(btnClear);

        lstCircles.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        setLayout(new BorderLayout());
        add(buttonPanel, BorderLayout.NORTH);
        add(new JScrollPane(lstCircles), BorderLayout.CENTER);

        btnAdd.addActionListener(e -> {
            DlgCircleStack dlg = new DlgCircleStack(this, null);
            dlg.setVisible(true);
            if (!dlg.isConfirmed()) return;
            int r = dlg.getRadius();
            try {
                Circle c = createCircle(r);
                if (c != null) circleListModel.addElement(c);
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnSort.addActionListener(e -> {
            List<Circle> list = new ArrayList<>();
            for (int i = 0; i < circleListModel.size(); i++) list.add(circleListModel.get(i));
            list.sort(Comparator.comparingDouble(Circle::getArea).reversed());
            circleListModel.clear();
            for (Circle c : list) circleListModel.addElement(c);
        });

        btnClear.addActionListener(e -> circleListModel.clear());

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(null);
    }

    /** Pokušava više poznatih potpisa konstruktora da bi napravio Circle. */
    private Circle createCircle(int r) {
        try {
            Class<?> cls = Circle.class;

            // 1) Circle(int radius)
            try {
                Constructor<?> k = cls.getConstructor(int.class);
                return (Circle) k.newInstance(r);
            } catch (NoSuchMethodException ignore) {}

            // 2) Circle(int x, int y, int radius)
            try {
                Constructor<?> k = cls.getConstructor(int.class, int.class, int.class);
                return (Circle) k.newInstance(0, 0, r);
            } catch (NoSuchMethodException ignore) {}

            // 3) Circle(double radius)
            try {
                Constructor<?> k = cls.getConstructor(double.class);
                return (Circle) k.newInstance((double) r);
            } catch (NoSuchMethodException ignore) {}

            // 4) Circle() + setRadius(int)
            try {
                Constructor<?> k = cls.getConstructor();
                Object obj = k.newInstance();
                try {
                    Method m = cls.getMethod("setRadius", int.class);
                    m.invoke(obj, r);
                } catch (NoSuchMethodException noSetter) {
                    throw new RuntimeException("Circle class has no usable constructor nor setRadius(int).");
                }
                return (Circle) obj;
            } catch (NoSuchMethodException ignore) {}

            throw new RuntimeException("Cannot construct Circle: no supported constructor found.");
        } catch (RuntimeException re) {
            throw re;
        } catch (Exception ex) {
            throw new RuntimeException("Failed to construct Circle: " + ex.getMessage(), ex);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SortApp().setVisible(true));
    }
}
