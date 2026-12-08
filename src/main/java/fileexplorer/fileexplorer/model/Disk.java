package fileexplorer.fileexplorer.model;

/**
 * Ez az osztály reprezentálja a meghajtókat a program futása során.
 */
public class Disk {
    /**
     * A meghajtó elérési útvonala.
     */
    private final String path;
    /**
     * A meghajtó teljes tárterülete.
     */
    private final long totalSpace;
    /**
     * A meghajtó neve
     */
    private String costumeName;
    /**
     * A meghajtó szabad területe.
     */
    private final long freeSpace;

    public Disk(String path, long totalSpace, long freeSpace) {
        this.path = path;
        this.totalSpace = totalSpace;
        this.freeSpace = freeSpace;
    }

    /**
     * @return az elérési útvonalat adja vissza.
     */
    public String getPath() {
        return path;
    }

    /**
     * @return a teljes tárhelyet adja vissza.
     */
    public long getTotalSpace() {
        return totalSpace;
    }

    /**
     * @return a szabad tárterületet adja vissza.
     */
    public long getFreeSpace() {
        return freeSpace;
    }

    /**
     * Beállítja a Google Drive meghajtó nevét.
     *
     * @param name A Google Drive meghajtó neve.
     */

    public void setCostumeName(String name) {
        this.costumeName = name;
    }

    /**
     * Visszaadja az objektum szöveges reprezentációját a felhasználói felületen való megjelenítéshez.
     * @return a costumeName, elérési útvonal vagy a "Root" String.
     */
    @Override
    public String toString() {
        return (costumeName != null) ? costumeName : (path == null || path.isEmpty()) ? "Root" : path;
    }
}
