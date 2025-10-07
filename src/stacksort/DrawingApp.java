package stacksort;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

/**
 * Vucetic Jovana IM62/2021 – Drawing App
 * Glavni prozor za crtanje: dodati su alatke (Select/Point/Line/Rect/Circle/Donut).
 */
public class DrawingApp extends JFrame {

    private static final long serialVersionUID = 1L;

    
    
    // UI
    private final PnlDrawing pnlDrawing = new PnlDrawing();

    // alatke (toggle)
    private final JToggleButton tglSelect  = new JToggleButton("Select");
    private final JToggleButton tglPoint   = new JToggleButton("Point");
    private final JToggleButton tglLine    = new JToggleButton("Line");
    private final JToggleButton tglRect    = new JToggleButton("Rectangle");
    private final JToggleButton tglCircle  = new JToggleButton("Circle");
    private final JToggleButton tglDonut   = new JToggleButton("Donut");

    // komande
    private final JButton btnModify = new JButton("Modify");
    private final JButton btnDelete = new JButton("Delete");
    private final JButton btnUndo   = new JButton("Undo");
    private final JButton btnRedo   = new JButton("Redo");
    private final JButton btnClear  = new JButton("Clear");

    public DrawingApp() {
        super("Vucetic Jovana IM62/2021 - Drawing App");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());
        add(pnlDrawing, BorderLayout.CENTER);

        // ===== gornja traka: alatke + komande =====
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));

        // grupiši toggle dugmiće da samo jedan bude aktivan
        ButtonGroup grpTools = new ButtonGroup();
        for (AbstractButton b : new AbstractButton[]{tglSelect, tglPoint, tglLine, tglRect, tglCircle, tglDonut}) {
            grpTools.add(b);
            toolbar.add(b);
        }

        toolbar.add(Box.createHorizontalStrut(16)); // razmak
        toolbar.add(btnModify);
        toolbar.add(btnDelete);
        toolbar.add(btnUndo);
        toolbar.add(btnRedo);
        toolbar.add(btnClear);

        add(toolbar, BorderLayout.NORTH);

        // ===== povezivanje alatki sa panelom =====
        tglSelect.addActionListener(e -> pnlDrawing.setTool(PnlDrawing.Tool.SELECT));
        tglPoint .addActionListener(e -> pnlDrawing.setTool(PnlDrawing.Tool.POINT));
        tglLine  .addActionListener(e -> pnlDrawing.setTool(PnlDrawing.Tool.LINE));
        tglRect  .addActionListener(e -> pnlDrawing.setTool(PnlDrawing.Tool.RECT));
        tglCircle.addActionListener(e -> pnlDrawing.setTool(PnlDrawing.Tool.CIRCLE));
        tglDonut .addActionListener(e -> pnlDrawing.setTool(PnlDrawing.Tool.DONUT));

        // podrazumevano – SELECT
        tglSelect.setSelected(true);
        pnlDrawing.setTool(PnlDrawing.Tool.SELECT);

        // ===== komande =====
        btnModify.addActionListener(e -> onModify());
        btnDelete.addActionListener(e -> onDelete());
        btnUndo  .addActionListener(e -> pnlDrawing.undo());
        btnRedo  .addActionListener(e -> pnlDrawing.redo());
        btnClear .addActionListener(e -> {
            int ans = JOptionPane.showConfirmDialog(
                this, "Clear all shapes?", "Clear",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE
            );
            if (ans == JOptionPane.OK_OPTION) {
                pnlDrawing.clearAll();
                updateUndoRedoButtons();
            }
        });

        // promene u undo/redo stanju → osveži dugmad
        pnlDrawing.setOnUndoRedoStateChanged(this::updateUndoRedoButtons);
        updateUndoRedoButtons();

        installShortcuts();
    }

    // ===== Modify =====
    private void onModify() {
        Shape sel = pnlDrawing.getCurrentSelection();
        if (sel == null) {
            JOptionPane.showMessageDialog(this, "No selected shape.", "Modify",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Shape edited = null;

        if (sel instanceof LineShape) {
            DlgLine d = new DlgLine(this, (LineShape) sel);
            d.setVisible(true);
            if (!d.isConfirmed()) return;
            edited = d.getLine();
        } else if (sel instanceof RectangleShape) {
            DlgRectangle d = new DlgRectangle(this, (RectangleShape) sel);
            d.setVisible(true);
            if (!d.isConfirmed()) return;
            edited = d.getRect();
        } else if (sel instanceof CircleShape) {
            DlgCircle d = new DlgCircle(this, (CircleShape) sel);
            d.setVisible(true);
            if (!d.isConfirmed()) return;
            edited = d.getCircle();
        } else if (sel instanceof DonutShape) {
            DlgDonut d = new DlgDonut(this, (DonutShape) sel);
            d.setVisible(true);
            if (!d.isConfirmed()) return;
            edited = d.getDonut();
        } else if (sel instanceof PointShape) {
            DlgPoint d = new DlgPoint(this, (PointShape) sel);
            d.setVisible(true);
            if (!d.isConfirmed()) return;
            edited = d.getPoint();
        } else {
            JOptionPane.showMessageDialog(this, "Unsupported shape type.", "Modify",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        pnlDrawing.perform(new UpdateShapeCommand(pnlDrawing, sel, edited));
    }

    // ===== Delete =====
    private void onDelete() {
        Shape sel = pnlDrawing.getCurrentSelection();
        if (sel == null) {
            JOptionPane.showMessageDialog(this, "No selected shape.", "Delete",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        pnlDrawing.perform(new DeleteShapeCommand(pnlDrawing, sel));
    }

    // ===== osvežavanje dugmadi =====
    private void updateUndoRedoButtons() {
        boolean canUndo = pnlDrawing.canUndo();
        boolean canRedo = pnlDrawing.canRedo();
        boolean hasSel  = pnlDrawing.getCurrentSelection() != null;

        btnUndo.setEnabled(canUndo);
        btnRedo.setEnabled(canRedo);
        btnModify.setEnabled(hasSel);
        btnDelete.setEnabled(hasSel);
        btnClear.setEnabled(true);
    }

    // ===== prečice =====
    private void installShortcuts() {
        InputMap im = getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = getRootPane().getActionMap();

        im.put(KeyStroke.getKeyStroke("DELETE"), "del");
        am.put("del", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { onDelete(); }
        });

        im.put(KeyStroke.getKeyStroke("control Z"), "undo");
        am.put("undo", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { pnlDrawing.undo(); }
        });

        im.put(KeyStroke.getKeyStroke("control Y"), "redo");
        am.put("redo", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { pnlDrawing.redo(); }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DrawingApp().setVisible(true));
    }
}

