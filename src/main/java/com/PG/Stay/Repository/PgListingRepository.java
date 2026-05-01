package com.PG.Stay.Repository;

import com.PG.Stay.Entity.PgListing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.util.List;

@Repository
public interface PgListingRepository extends JpaRepository<PgListing, Long> {

    List<PgListing> findByStatus(String status);

    List<PgListing> findByOwnerId(Long ownerId);

    long countByStatus(String status);

    /**
     * Native PostgreSQL search query.
     *
     * Why native and not JPQL?
     * → JPQL's LOWER() causes "function lower(bytea) does not exist" in PostgreSQL
     *   when Hibernate maps String params incorrectly without explicit column types.
     * → Native SQL uses ILIKE (PostgreSQL case-insensitive LIKE) which avoids
     *   all type-casting issues entirely.
     * → NULL params are handled with "CAST(:param AS TEXT) IS NULL" pattern
     *   so passing null skips that filter cleanly.
     */
    @Query(value =
            "SELECT * FROM pg_listings p " +
                    "WHERE p.status = 'APPROVED' " +
                    // city filter: skip if param is null, otherwise ILIKE match
                    "AND (CAST(:city AS TEXT) IS NULL OR p.city ILIKE '%' || :city || '%') " +
                    // rent filters
                    "AND (CAST(:minRent AS NUMERIC) IS NULL OR p.rent >= CAST(:minRent AS NUMERIC)) " +
                    "AND (CAST(:maxRent AS NUMERIC) IS NULL OR p.rent <= CAST(:maxRent AS NUMERIC)) " +
                    // room type: exact match
                    "AND (CAST(:roomType AS TEXT) IS NULL OR UPPER(p.room_type) = UPPER(:roomType)) " +
                    // facility: substring match in comma-separated list
                    "AND (CAST(:facility AS TEXT) IS NULL OR p.facilities ILIKE '%' || :facility || '%') " +
                    "ORDER BY p.created_at DESC",
            nativeQuery = true)
    List<PgListing> search(
            @Param("city")     String     city,
            @Param("minRent")  BigDecimal minRent,
            @Param("maxRent")  BigDecimal maxRent,
            @Param("roomType") String     roomType,
            @Param("facility") String     facility
    );
}