package stacksort;

import javax.swing.*;
import java.awt.*;

public class DlgCircleStack extends JDialog {
    private final JTextField txtR = new JTextField(6);
    private boolean confirmed = false;
    private int radius = -1;

    public DlgCircleStack(Frame owner, Circle initial) {
        super(owner, "Add Circle", true);
        if (initial != null) {
            try {
                // pokušaj da pročitaš getRadius() ako postoji
                this.radius = (int) Circle.class.getMethod("getRadius").invoke(initial);
                txtR.setText(String.valueOf(radius));
            } catch (Exception ignore) { /* ako nema getRadius, ništa strašno */ }
        }

        JPanel form = new JPanel(new GridLayout(1, 2, 5, 5));
        form.add(new JLabel("radius:"));
        form.add(txtR);

        JButton ok = new JButton("OK");
        JButton cancel = new JButton("Cancel");
        ok.addActionListener(e -> onOK());
        cancel.addActionListener(e -> dispose());

        JPanel south = new JPanel();
        south.add(ok);
        south.add(cancel);

        getContentPane().add(form, BorderLayout.CENTER);
        getContentPane().add(south, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(owner);
    }

    private void onOK() {
        try {
            int r = Integer.parseInt(txtR.getText().trim());
            if (r <= 0) throw new NumberFormatException();
            radius = r;
            confirmed = true;
            dispose();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Radius must be > 0!", "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isConfirmed() { return confirmed; }
    public int getRadius() { return radius; }
}
