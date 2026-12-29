package com.vizit.vizitapi.domain.region.repository;

import com.vizit.vizitapi.domain.region.entity.LegalDistrict;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface LegalDistrictRepository extends JpaRepository<LegalDistrict, String> {

    @Query("SELECT COUNT(DISTINCT ld.sidoCode) FROM LegalDistrict ld WHERE ld.active = true")
    long countDistinctSidoCode();

    @Query("SELECT COUNT(DISTINCT ld.sigunguCode) FROM LegalDistrict ld WHERE ld.active = true AND ld.sigunguName IS NOT NULL")
    long countDistinctSigunguCode();

    @Query("SELECT COUNT(DISTINCT ld.dongCode) FROM LegalDistrict ld WHERE ld.active = true AND ld.dongName IS NOT NULL")
    long countDistinctDongCode();
}
