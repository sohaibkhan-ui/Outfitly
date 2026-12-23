package outfitly.ui;

import java.awt.Window;
import javax.swing.JDialog;
import outfitly.model.ClothingItem;
import outfitly.service.ClothingService;

/** Modal window that hosts the add / edit form. */
public class AddItemDialog extends JDialog {

    /** Add a new item. */
    public AddItemDialog(Window owner, ClothingService service) { this(owner, service, null); }

    /** Edit an existing item (pass null to add). */
    public AddItemDialog(Window owner, ClothingService service, ClothingItem editing) {
        super(owner, editing == null ? "Add clothing item" : "Edit item", ModalityType.APPLICATION_MODAL);
        setContentPane(new AddItemPanel(service, editing, this::dispose));
        setResizable(false);
        pack();
        setLocationRelativeTo(owner);
    }
}
