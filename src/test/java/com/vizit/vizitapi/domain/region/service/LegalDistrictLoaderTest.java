package com.vizit.vizitapi.domain.region.service;

import com.vizit.vizitapi.domain.region.entity.LegalDistrict;
import com.vizit.vizitapi.domain.region.repository.LegalDistrictRepository;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyIterable;
import static org.mockito.Mockito.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class LegalDistrictLoaderTest {

    private List<LegalDistrict> all;

    @SuppressWarnings("unchecked")
    @BeforeAll
    void setUp() throws Exception {
        all = new ArrayList<>();
        LegalDistrictRepository repository = mock(LegalDistrictRepository.class);
        when(repository.count()).thenReturn(0L);
        doAnswer(invocation -> {
            // 로더는 batch.clear()로 같은 리스트를 재사용하므로 즉시 복사
            List<LegalDistrict> batch = (List<LegalDistrict>) invocation.getArgument(0);
            all.addAll(new ArrayList<>(batch));
            return batch;
        }).when(repository).saveAll(anyIterable());

        new LegalDistrictLoader(repository).run(null);
    }

    private LegalDistrict findByCode(String code) {
        return all.stream()
                .filter(d -> d.getCode().equals(code))
                .findFirst()
                .orElseThrow(() -> new AssertionError("코드 " + code + " 를 찾을 수 없음"));
    }

    @Test
    void 시도행은_sigunguName과_dongName이_null이다() {
        LegalDistrict sido = findByCode("1100000000"); // 서울특별시
        assertThat(sido.getSidoName()).isEqualTo("서울특별시");
        assertThat(sido.getSigunguName()).isNull();
        assertThat(sido.getDongName()).isNull();
    }

    @Test
    void 일반_동행_3단어_파싱이_정확하다() {
        LegalDistrict dong = findByCode("1111010100"); // 서울특별시 종로구 청운동
        assertThat(dong.getSidoName()).isEqualTo("서울특별시");
        assertThat(dong.getSigunguName()).isEqualTo("종로구");
        assertThat(dong.getDongName()).isEqualTo("청운동");
    }

    @Test
    void 세종_동행은_sigunguName에_시도명이_들어가고_dongName에_동명이_들어간다() {
        LegalDistrict dong = findByCode("3611010100"); // 세종특별자치시 반곡동
        assertThat(dong.getSidoName()).isEqualTo("세종특별자치시");
        assertThat(dong.getSigunguName()).isEqualTo("세종특별자치시");
        assertThat(dong.getDongName()).isEqualTo("반곡동");
    }

    @Test
    void 버그2_3단어_시군구행은_sigunguName에_시와_구가_합쳐진다() {
        LegalDistrict sigungu = findByCode("4111500000"); // 경기도 수원시 팔달구
        assertThat(sigungu.getSidoName()).isEqualTo("경기도");
        assertThat(sigungu.getSigunguName()).isEqualTo("수원시 팔달구");
        assertThat(sigungu.getDongName()).isNull();
    }

    @Test
    void 버그3_구포함_시군구_아래_동행은_sigunguName에_시와_구가_합쳐지고_dongName에_동명만_들어간다() {
        LegalDistrict dong = findByCode("4111510400"); // 경기도 수원시 팔달구 남창동
        assertThat(dong.getSidoName()).isEqualTo("경기도");
        assertThat(dong.getSigunguName()).isEqualTo("수원시 팔달구");
        assertThat(dong.getDongName()).isEqualTo("남창동");
    }

    @Test
    void 읍면포함_4단어_리행은_sigunguName은_시군구만_dongName에는_읍면과_리가_포함된다() {
        LegalDistrict ri = findByCode("1213025021"); // 전남광주통합특별시 여수시 돌산읍 군내리
        assertThat(ri.getSidoName()).isEqualTo("전남광주통합특별시");
        assertThat(ri.getSigunguName()).isEqualTo("여수시");
        assertThat(ri.getDongName()).isEqualTo("돌산읍 군내리");
    }

    @Test
    void 군읍포함_4단어_리행은_sigunguName에_군만_dongName에_읍과_동이_포함된다() {
        LegalDistrict ri = findByCode("4405001001"); // 충청남도 천안군 천안읍 문화동
        assertThat(ri.getSidoName()).isEqualTo("충청남도");
        assertThat(ri.getSigunguName()).isEqualTo("천안군");
        assertThat(ri.getDongName()).isEqualTo("천안읍 문화동");
    }
}
