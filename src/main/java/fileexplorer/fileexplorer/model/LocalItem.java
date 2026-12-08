package fileexplorer.fileexplorer.model;

/**
 * Egy lokális meghajtón található állományt (fájlt vagy mappát) reprezentáló rekord.
 * A {@link StorageItem} lokális meghajtókon használatos implementációja, amely megváltoztathatatlan (immutable)
 * módon tárolja a fájlrendszerből beolvasott alapvető metaadatokat.
 *
 * @param id           A fájl vagy mappa egyedi Google Drive azonosítója.
 * @param name         A tárolóelem megjelenítendő neve.
 * @param isFolder     {@code true}, ha az elem mappa, {@code false}, ha fájl.
 */
public record LocalItem(String name, String id, boolean isFolder) implements StorageItem {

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
        if(id!=null){
            return new java.io.File(id).toURI().toString();
        }
        return null;
    }
}
