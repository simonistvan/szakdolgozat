package fileexplorer.fileexplorer.model;

/**
 * Egy Google Drive-on található tárolóelemet (fájlt vagy mappát) reprezentáló rekord.
 * A {@link StorageItem} Google Drive típusú implementációja, amely megváltoztathatatlan (immutable)
 * módon tárolja a Google Drive API-tól érkező alapvető metaadatokat.
 *
 * @param id           A fájl vagy mappa egyedi Google Drive azonosítója.
 * @param name         A tárolóelem megjelenítendő neve.
 * @param isFolder     {@code true}, ha az elem mappa, {@code false}, ha fájl.
 * @param thumbnailUrl Az előnézeti kép URL-címe, vagy {@code null}, ha nem érhető el.
 */
public record DriverItem(String id, String name, boolean isFolder, String thumbnailUrl) implements StorageItem {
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
        return isFolder;
    }

    /** {@inheritDoc} */
    @Override
    public String getThumbnailUrl() {
        return thumbnailUrl;
    }
}
