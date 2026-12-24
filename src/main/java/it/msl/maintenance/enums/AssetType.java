package it.msl.maintenance.enums; // package degli enum

import it.msl.maintenance.entities.Asset; // classe base delle macchine
import it.msl.maintenance.entities.DriveAsset; // sottotipo inverter
import it.msl.maintenance.entities.PlcAsset; // sottotipo PLC
import it.msl.maintenance.entities.RobotAsset; // sottotipo robot

public enum AssetType { // tipo di macchina, usato nelle richieste e nelle risposte
    PLC, // controllore
    ROBOT, // robot
    DRIVE; // inverter / azionamento

    public static AssetType of(Asset asset) { // ricava il tipo da un'entity già caricata
        if (asset instanceof PlcAsset) { // è un PLC?
            return PLC; // sì
        }
        if (asset instanceof RobotAsset) { // è un robot?
            return ROBOT; // sì
        }
        if (asset instanceof DriveAsset) { // è un inverter?
            return DRIVE; // sì
        }
        throw new IllegalStateException("Tipo di asset sconosciuto: " + asset.getClass()); // non dovrebbe mai succedere
    }
}