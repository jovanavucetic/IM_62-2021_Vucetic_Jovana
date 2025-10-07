package stacksort;

import javax.swing.*;
import java.awt.*;

public class DlgPoint extends JDialog {
    private final JTextField txtX = new JTextField(5);
    private final JTextField txtY = new JTextField(5);
    private boolean confirmed = false;
    private PointShape point;

    public DlgPoint(Frame owner, PointShape p) {
        super(owner, "Modify Point", true);
        this.point = p;

        if (p != null) {
            txtX.setText(String.valueOf(p.getX()));
            txtY.setText(String.valueOf(p.getY()));
        }

        JPanel form = new JPanel(new GridLayout(2, 2, 5, 5));
        form.add(new JLabel("x:")); form.add(txtX);
        form.add(new JLabel("y:")); form.add(txtY);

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
            PointShape np = new PointShape(x, y);
            if (point != null) np.setEdgeColor(point.getEdgeColor());
            this.point = np;
            confirmed = true;
            dispose();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers!", "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isConfirmed() { return confirmed; }
    public PointShape getPoint() { return point; }
}
