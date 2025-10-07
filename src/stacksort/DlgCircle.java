package stacksort;

import javax.swing.*;
import java.awt.*;

public class DlgCircle extends JDialog {
    private final JTextField txtX = new JTextField(5);
    private final JTextField txtY = new JTextField(5);
    private final JTextField txtR = new JTextField(5);

    private boolean confirmed = false;
    private CircleShape circle;

    public DlgCircle(Frame owner, CircleShape c) {
        super(owner, "Modify Circle", true);
        this.circle = c;

        if (c != null) {
            txtX.setText(String.valueOf(c.getX()));
            txtY.setText(String.valueOf(c.getY()));
            txtR.setText(String.valueOf(c.getRadius()));
        }

        JPanel form = new JPanel(new GridLayout(3, 2, 5, 5));
        form.add(new JLabel("x:")); form.add(txtX);
        form.add(new JLabel("y:")); form.add(txtY);
        form.add(new JLabel("radius:")); form.add(txtR);

        JButton ok = new JButton("OK");
        JButton cancel = new JButton("Cancel");
        ok.addActionListener(e -> onOK());
        cancel.addActionListener(e -> dispose());

        JPanel south = new JPanel(); south.add(ok); south.add(cancel);

        getContentPane().add(form, BorderLayout.CENTER);
        getContentPane().add(south, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(owner);
    }

    private void onOK() {
        try {
            int x = Integer.parseInt(txtX.getText().trim());
            int y = Integer.parseInt(txtY.getText().trim());
            int r = Integer.parseInt(txtR.getText().trim());
            if (r <= 0) throw new NumberFormatException();
            CircleShape nc = new CircleShape(x, y, r);
            if (circle != null) { nc.setEdgeColor(circle.getEdgeColor()); nc.setFillColor(circle.getFillColor()); }
            this.circle = nc;
            confirmed = true;
            dispose();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Radius must be > 0!", "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isConfirmed() { return confirmed; }
    public CircleShape getCircle() { return circle; }
}

