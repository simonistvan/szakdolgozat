package fileexplorer.fileexplorer.model;

/**
 * A fájlrendszerben előforduló két fajta elemet közrefogó interfész.
 * Azért készült ez az interface, hogy a lokálisan tárolt és a Google Drive szerverein tárolt állományoknak
 * nyújtson egy közös absztrakciós felületet.
 */
public interface StorageItem {
    /**
     * Visszaadja az állomány nevét.
     * @return megjelenítendő elem neve.
     */
    String getName();
    /**
     * Visszaadja az állomány azonosítóját.
     * @return megjelenítendő állomány azonosítója.
     */
    String getId();
    /**
     * Visszaadja, hogy az állomány mappa típusú-e.
     * @return {@code true}, ha az elem mappa, {@code false}, ha fájl.
     */
    boolean isFolder();
    /**
     * Visszaadja a tárolóelem előnézeti képének (thumbnail) URL-jét, amennyiben elérhető.
     * @return Az előnézeti kép URL-címe, vagy {@code null}, ha az elemhez nem tartozik előnézet.
     */
    String getThumbnailUrl();
}
