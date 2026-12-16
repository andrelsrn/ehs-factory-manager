package com.fabrica.ehs.analytics.repositorio;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public class DashboardRepositorio {

    @PersistenceContext
    private EntityManager em;

    public Object[] buscarKpisGerais(LocalDateTime inicio, LocalDateTime fim, LocalDate dataInicio, LocalDate dataFim) {
        String sql = """
            SELECT
                (SELECT COUNT(*) FROM employees WHERE status = 'ACTIVE'),
                (SELECT COUNT(*) FROM employees WHERE status = 'ON_LEAVE'),
                (SELECT COUNT(*) FROM incidents WHERE incident_type <> 'NEAR_MISS' AND occurrence_datetime BETWEEN :inicio AND :fim),
                (SELECT COUNT(*) FROM incidents WHERE incident_type = 'NEAR_MISS' AND occurrence_datetime BETWEEN :inicio AND :fim),
                (SELECT COUNT(*) FROM incidents WHERE severity IN ('WITH_LEAVE', 'FATAL') AND occurrence_datetime BETWEEN :inicio AND :fim),
                (SELECT COUNT(*) FROM safety_kaizens WHERE status = 'IMPLEMENTED'),
                (SELECT COUNT(*) FROM ppe_deliveries WHERE expected_replacement_date <= CURRENT_DATE + INTERVAL '15 days'),
                (SELECT COALESCE(SUM(total_days), 0) FROM sick_leaves WHERE start_date BETWEEN :dataInicio AND :dataFim),
                (SELECT COUNT(*) FROM sick_leaves WHERE inss_referral = TRUE AND start_date BETWEEN :dataInicio AND :dataFim)
        """;
        return (Object[]) em.createNativeQuery(sql)
                .setParameter("inicio", inicio)
                .setParameter("fim", fim)
                .setParameter("dataInicio", dataInicio)
                .setParameter("dataFim", dataFim)
                .getSingleResult();
    }

    @SuppressWarnings("unchecked")
    public List<Object[]> buscarAcidentesPorParteCorpo(LocalDateTime inicio, LocalDateTime fim) {
        String sql = """
            SELECT
                COALESCE(bp.name, 'Não especificado / Sem lesão') AS parte_corpo,
                COALESCE(bp.anatomical_group, 'OUTROS') AS grupo_anatomico,
                COUNT(i.id) AS total
            FROM incidents i
            LEFT JOIN body_parts bp ON bp.id = i.body_part_id
            WHERE i.incident_type <> 'NEAR_MISS'
              AND i.occurrence_datetime BETWEEN :inicio AND :fim
            GROUP BY bp.name, bp.anatomical_group
            ORDER BY total DESC
        """;
        return em.createNativeQuery(sql)
                .setParameter("inicio", inicio)
                .setParameter("fim", fim)
                .getResultList();
    }

    @SuppressWarnings("unchecked")
    public List<Object[]> buscarAcidentesPorTempoCasa(LocalDateTime inicio, LocalDateTime fim) {
        String sql = """
            SELECT
                CASE
                    WHEN tenure_days_at_incident <= 90 THEN '0 a 3 meses'
                    WHEN tenure_days_at_incident <= 180 THEN '3 a 6 meses'
                    WHEN tenure_days_at_incident <= 365 THEN '6 a 12 meses'
                    WHEN tenure_days_at_incident <= 1095 THEN '1 a 3 anos'
                    ELSE 'Acima de 3 anos'
                END AS faixa,
                COUNT(*) AS total,
                MIN(
                    CASE
                        WHEN tenure_days_at_incident <= 90 THEN 1
                        WHEN tenure_days_at_incident <= 180 THEN 2
                        WHEN tenure_days_at_incident <= 365 THEN 3
                        WHEN tenure_days_at_incident <= 1095 THEN 4
                        ELSE 5
                    END
                ) AS ordem
            FROM incidents
            WHERE incident_type <> 'NEAR_MISS'
              AND occurrence_datetime BETWEEN :inicio AND :fim
            GROUP BY faixa
            ORDER BY ordem ASC
        """;
        return em.createNativeQuery(sql)
                .setParameter("inicio", inicio)
                .setParameter("fim", fim)
                .getResultList();
    }

    @SuppressWarnings("unchecked")
    public List<Object[]> buscarAcidentesPorSetor(LocalDateTime inicio, LocalDateTime fim) {
        String sql = """
            SELECT
                s.id,
                s.name,
                s.risk_grade,
                COUNT(DISTINCT CASE WHEN i.incident_type <> 'NEAR_MISS' AND i.occurrence_datetime BETWEEN :inicio AND :fim THEN i.id END) AS total_acidentes,
                COUNT(DISTINCT CASE WHEN i.severity IN ('WITH_LEAVE', 'FATAL') AND i.occurrence_datetime BETWEEN :inicio AND :fim THEN i.id END) AS com_afastamento,
                COUNT(DISTINCT CASE WHEN k.status = 'IMPLEMENTED' THEN k.id END) AS kaizens_implantados
            FROM factory_sectors s
            LEFT JOIN incidents i ON i.occurrence_sector_id = s.id
            LEFT JOIN safety_kaizens k ON k.sector_id = s.id
            WHERE s.active = TRUE
            GROUP BY s.id, s.name, s.risk_grade
            ORDER BY total_acidentes DESC, s.risk_grade DESC
        """;
        return em.createNativeQuery(sql)
                .setParameter("inicio", inicio)
                .setParameter("fim", fim)
                .getResultList();
    }
}