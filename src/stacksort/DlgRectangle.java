package stacksort;

import javax.swing.*;
import java.awt.*;

public class DlgRectangle extends JDialog {
    private final JTextField txtX = new JTextField(5);
    private final JTextField txtY = new JTextField(5);
    private final JTextField txtW = new JTextField(5);
    private final JTextField txtH = new JTextField(5);

    private boolean confirmed = false;
    private RectangleShape rect;

    public DlgRectangle(Frame owner, RectangleShape r) {
        super(owner, "Modify Rectangle", true);
        this.rect = r;
        if (r != null) {
            txtX.setText(String.valueOf(r.getX()));
            txtY.setText(String.valueOf(r.getY()));
            txtW.setText(String.valueOf(r.getWidth()));
            txtH.setText(String.valueOf(r.getHeight()));
        }

        JPanel form = new JPanel(new GridLayout(4, 2, 5, 5));
        form.add(new JLabel("x:")); form.add(txtX);
        form.add(new JLabel("y:")); form.add(txtY);
        form.add(new JLabel("width:")); form.add(txtW);
        form.add(new JLabel("height:")); form.add(txtH);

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
            int w = Integer.parseInt(txtW.getText().trim());
            int h = Integer.parseInt(txtH.getText().trim());
            if (w <= 0 || h <= 0) throw new NumberFormatException();
            RectangleShape nr = new RectangleShape(x, y, w, h);
            if (rect != null) { nr.setEdgeColor(rect.getEdgeColor()); nr.setFillColor(rect.getFillColor()); }
            this.rect = nr;
            confirmed = true;
            dispose();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Width/Height must be > 0!", "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isConfirmed() { return confirmed; }
    public RectangleShape getRect() { return rect; }
}
