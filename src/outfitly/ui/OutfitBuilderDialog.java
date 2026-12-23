package outfitly.ui;

import java.awt.Window;
import javax.swing.JDialog;
import outfitly.service.ClothingService;
import outfitly.service.OutfitService;

/** Modal window that hosts the outfit builder. */
public class OutfitBuilderDialog extends JDialog {
    public OutfitBuilderDialog(Window owner, ClothingService clothing, OutfitService outfits) {
        super(owner, "Create outfit", ModalityType.APPLICATION_MODAL);
        setContentPane(new OutfitBuilderPanel(clothing, outfits, this::dispose));
        setResizable(false);
        pack();
        setLocationRelativeTo(owner);
    }
}
