package it.msl.maintenance.repositories; // package dei repository

import it.msl.maintenance.dtos.AssetFailuresRow; // riga guasti per macchina
import it.msl.maintenance.dtos.AssetMttrRow; // riga MTTR per macchina
import it.msl.maintenance.dtos.LowStockRow; // riga ricambi sotto scorta
import it.msl.maintenance.dtos.TechnicianHoursRow; // riga ore per tecnico
import it.msl.maintenance.dtos.TemperatureFailuresRow; // riga guasti per fascia di temperatura
import it.msl.maintenance.entities.Intervention; // entity di riferimento del repository
import org.springframework.data.jpa.repository.JpaRepository; // repository base
import org.springframework.data.jpa.repository.Query; // query personalizzata
import org.springframework.data.repository.query.Param; // nome dei parametri

import java.time.LocalDateTime; // data e ora
import java.util.List; // elenco
import java.util.UUID; // tipo dell'id

public interface StatsRepository extends JpaRepository<Intervention, UUID> { // query di aggregazione (report)

    @Query(value = """
            SELECT CAST(u.id AS text) AS "technicianId", u.name AS name, u.surname AS surname,
                   COUNT(i.id) AS interventions,
                   CAST(COALESCE(SUM(EXTRACT(EPOCH FROM (i.end_time - i.start_time)) / 3600.0), 0) AS double precision) AS hours
            FROM interventions i
            JOIN users u ON u.id = i.technician_id
            WHERE i.end_time IS NOT NULL AND i.start_time >= :from AND i.start_time < :to
            GROUP BY u.id, u.name, u.surname
            ORDER BY hours DESC
            """, nativeQuery = true) // somma delle ore per tecnico (JOIN + GROUP BY + SUM)
    List<TechnicianHoursRow> hoursByTechnician(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    @Query(value = """
            SELECT CAST(a.id AS text) AS "assetId", a.code AS code, a.name AS name,
                   COUNT(w.id) AS "closedOrders",
                   CAST(AVG(EXTRACT(EPOCH FROM (w.closed_at - w.created_at)) / 3600.0) AS double precision) AS "avgHours"
            FROM work_orders w
            JOIN corrective_orders c ON c.id = w.id
            JOIN assets a ON a.id = w.asset_id
            WHERE w.closed_at IS NOT NULL AND w.created_at >= :from AND w.created_at < :to
            GROUP BY a.id, a.code, a.name
            ORDER BY "avgHours" DESC
            """, nativeQuery = true) // tempo medio di riparazione per macchina (3 JOIN + AVG)
    List<AssetMttrRow> mttrByAsset(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    @Query(value = """
            SELECT CAST(a.id AS text) AS "assetId", a.code AS code, a.name AS name,
                   COUNT(c.id) AS failures,
                   CAST(COALESCE(SUM(c.downtime_minutes), 0) AS bigint) AS "downtimeMinutes"
            FROM corrective_orders c
            JOIN work_orders w ON w.id = c.id
            JOIN assets a ON a.id = w.asset_id
            WHERE w.created_at >= :from AND w.created_at < :to
            GROUP BY a.id, a.code, a.name
            ORDER BY failures DESC, "downtimeMinutes" DESC
            LIMIT :limit
            """, nativeQuery = true) // macchine con più guasti (COUNT + SUM + LIMIT)
    List<AssetFailuresRow> topFailingAssets(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to, @Param("limit") int limit);

    @Query(value = """
            SELECT CAST(sp.id AS text) AS "sparePartId", sp.code AS code, sp.name AS name,
                   sp.stock_quantity AS "stockQuantity", sp.min_stock AS "minStock",
                   (sp.min_stock - sp.stock_quantity) AS shortage,
                   CAST(COALESCE(SUM(pu.quantity), 0) AS bigint) AS "usedQuantity"
            FROM spare_parts sp
            LEFT JOIN part_usages pu ON pu.spare_part_id = sp.id
            WHERE sp.stock_quantity < sp.min_stock
            GROUP BY sp.id, sp.code, sp.name, sp.stock_quantity, sp.min_stock
            ORDER BY shortage DESC
            """, nativeQuery = true) // ricambi sotto scorta con consumo totale (LEFT JOIN + GROUP BY)
    List<LowStockRow> lowStock();

    @Query(value = """
            SELECT CASE WHEN c.ambient_temperature < 15 THEN '< 15'
                        WHEN c.ambient_temperature < 25 THEN '15 - 25'
                        WHEN c.ambient_temperature < 35 THEN '25 - 35'
                        ELSE '>= 35' END AS "temperatureRange",
                   COUNT(*) AS failures,
                   CAST(AVG(c.downtime_minutes) AS double precision) AS "avgDowntimeMinutes"
            FROM corrective_orders c
            JOIN work_orders w ON w.id = c.id
            WHERE c.ambient_temperature IS NOT NULL AND w.created_at >= :from AND w.created_at < :to
            GROUP BY 1
            ORDER BY MIN(c.ambient_temperature)
            """, nativeQuery = true) // guasti per fascia di temperatura ambiente (CASE + GROUP BY + COUNT + AVG)
    List<TemperatureFailuresRow> failuresByTemperature(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);
}
