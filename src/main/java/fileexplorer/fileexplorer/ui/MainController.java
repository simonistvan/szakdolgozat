package fileexplorer.fileexplorer.ui;

import fileexplorer.fileexplorer.model.StorageItem;
import fileexplorer.fileexplorer.service.FileOperationService;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Cursor;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import java.io.IOException;
import java.util.List;

/**
 * A fájlkezelő alkalmazás fő vezérlője.
 * Feladata, hogy a két panel közötti fájlkezelési műveleteket (másolás, áthelyezés) koordinálja.
 * Valamint a két panel (jobb- és baloldali panel) betöltése.
 */

public class MainController {

    /**
     * Bal oldali panel konténere
     */
    @FXML private AnchorPane leftPanel;
    /**
     * Jobb oldali panel konténere
     */
    @FXML private AnchorPane rightPanel;

    private FileController leftController;
    private FileController rightController;
    private final FileOperationService fileService = new FileOperationService();

    /**
     * Inicializálja a főablakot az FXML betöltése után.
     * Panelek betöltése után beállítja a gombokhoz tartozó eseménykezelőket.
     *
     * @throws IOException ha a panelhez tartozó FXML fájl betöltése sikertelen.
     */
    @FXML
    public void initialize() throws IOException {
        leftController = loadPanel(leftPanel);
        rightController = loadPanel(rightPanel);

        setupActions();
    }

    /**
     * Betölti egyszer a megadott FXML fájlt egy AnchorPane konténerbe és méretre igazítja.
     *
     * @param container az a konténer, amelybe betöltésre kerül a panel.
     * @return a betöltött panelhez tartozó {@link FileController} példány.
     * @throws IOException ha az FXML fájl nem olvasható vagy egyéb hiba történt.
     */

    private FileController loadPanel(AnchorPane container) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fileexplorer/fileexplorer/panels.fxml"));
        VBox content = loader.load();

        AnchorPane.setTopAnchor(content, 0.0);
        AnchorPane.setBottomAnchor(content, 0.0);
        AnchorPane.setLeftAnchor(content, 0.0);
        AnchorPane.setRightAnchor(content, 0.0);

        container.getChildren().add(content);
        return loader.getController();
    }

    /**
     * Megvalósítja a két panel közötti műveletek helyes sorrendjét.
     * Jobbról balra, valamint balról jobbra történő logika alapján.
     */

    private void setupActions() {
        // Balról jobbra műveletek
        leftController.copyButton.setOnAction(e -> executeOperation(leftController, rightController, "copy"));
        leftController.moveButton.setOnAction(e -> executeOperation(leftController, rightController, "move"));

        // Jobbról balra műveletek
        rightController.copyButton.setOnAction(e -> executeOperation(rightController, leftController, "copy"));
        rightController.moveButton.setOnAction(e -> executeOperation(rightController, leftController, "move"));
    }

    /**
     * A paraméterben kapott feladat típusa alapján egy fájlkezelési műveletet hajt végre.
     * Ellenőrzi, hogy került-e kijelölésre olyan állomány, amelyre szeretnénk a feladatot végrehajtani, amennyiben nem
     * akkor egy hibaüzenetet mutat a felhasználó felé.
     * A sikeres ellenőrzések után egy háttérszálon elindítja a megadott feladatot a megadott paraméterekkel és egy visszajelző ablakban mutatja a feladatot.
     * A feladat után frissíti a paneleket, hogy a megfelelő állományok jelenjenek meg.
     *
     *
     * @param src a forráspanel vezérlője, ahol vannak azok az állományok amikre szeretnénk a feladatot végrehajtan.
     * @param dest a célpanel vezérlője, ahova szeretnénk az állományokat mozgatni vagy másolni.
     * @param type a paraméterben átadott feladat típusa.
     */

    private void executeOperation(FileController src, FileController dest, String type) {
        List<StorageItem> selected = src.getSelectedItems();
        if (selected.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Nincs kijelölt elem!").show();
            return;
        }
        String destPath = dest.getCurrentPathId();

        String finalDestPath = (destPath == null || destPath.isEmpty() || "Google Drive".equalsIgnoreCase(destPath))
                ? "root"
                : destPath;

        Task<Void> task;
        String actionName = "move".equalsIgnoreCase(type) ? "Áthelyezés" : "Másolás";

        if ("move".equalsIgnoreCase(type)) {
            task = fileService.moveTask(selected, src.getProvider(), dest.getProvider(), finalDestPath);
        } else {
            task = fileService.copyTask(selected, src.getProvider(), dest.getProvider(), finalDestPath);
        }

        Alert progressDialog = new Alert(Alert.AlertType.INFORMATION);
        progressDialog.setTitle("Folyamatban...");
        progressDialog.setHeaderText(actionName + " folyamatban...");

        ProgressBar pb = new ProgressBar();
        pb.setPrefWidth(300);
        pb.progressProperty().bind(task.progressProperty());
        progressDialog.getDialogPane().setContent(pb);

        progressDialog.getButtonTypes().clear();

        task.setOnSucceeded(ev -> {
            progressDialog.getDialogPane().getButtonTypes().add(ButtonType.OK);
            progressDialog.close();
            dest.loadFiles();
            if ("move".equalsIgnoreCase(type)) src.loadFiles();
            new Alert(Alert.AlertType.INFORMATION, "Sikeresen befejeződött!").show();
        });

        task.setOnFailed(ev -> {
            progressDialog.getDialogPane().getButtonTypes().add(ButtonType.OK);
            progressDialog.close();
            new Alert(Alert.AlertType.ERROR, "Hiba: " + task.getException().getMessage()).show();
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
        progressDialog.showAndWait();


    }
}