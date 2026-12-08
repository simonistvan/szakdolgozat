package fileexplorer.fileexplorer.model;

public class PreViewItem implements StorageItem {

    /** A megjelenítendő elem neve. */
    private final String name;
    /** A megjelendítendő elem azonosítója. */
    private final String id;
    /** Jelzi, hogy az elem mappa ({@code true}) vagy fájl ({@code false}). */
    private final boolean folder;
    /** A tárolóelem előnézeti képének URL-címe (felhőalapú elemek esetén).*/
    private final String thumbnailUrl;

    /**
     * Létrehoz egy új {@code PreViewItem} példányt a megadott metaadatokkal.
     *
     * @param name         A tárolóelem neve.
     * @param id           A tárolóelem egyedi azonosítója vagy helyi elérési útja.
     * @param folder       {@code true}, ha az elem mappa, {@code false}, ha fájl.
     * @param thumbnailUrl Az előnézeti kép URL-címe, vagy {@code null}, ha helyi fájlról van szó.
     */
    public PreViewItem(String name, String id, boolean folder, String thumbnailUrl) {
        this.name = name;
        this.id = id;
        this.folder = folder;
        this.thumbnailUrl = thumbnailUrl;
    }

    /** {@inheritDoc} */
    @Override
    public String getName() {
        return name;
    }

    /** {@inheritDoc} */
    @Override
    public String getId() {
        return id;
    }

    /** {@inheritDoc} */
    @Override
    public boolean isFolder() {
        return folder;
    }

    /** {@inheritDoc}
     * Amennyiben az objektum rendelkezik kifejezetten megadott {@code thumbnailUrl} értékkel
     * (például Google Drive esetén), azt adja vissza. Ellenkező esetben a helyi elérési
     * útvonalból ({@code id}) generál egy {@code file:///} sémájú URI-t.
     */
    @Override
    public String getThumbnailUrl() {
        if (thumbnailUrl != null) {
            return thumbnailUrl;
        }
        if (id != null) {
            return new java.io.File(id).toURI().toString();
        }
        return null;
    }

    @Override
    public String toString(){
        return name;
    }
}