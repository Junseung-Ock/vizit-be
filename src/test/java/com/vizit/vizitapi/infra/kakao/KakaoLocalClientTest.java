package com.vizit.vizitapi.infra.kakao;

import com.vizit.vizitapi.global.exception.CustomException;
import com.vizit.vizitapi.global.exception.ErrorCode;
import com.vizit.vizitapi.infra.kakao.dto.KakaoRegionResponse;
import com.vizit.vizitapi.infra.kakao.dto.RegionCodeResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.mock;

@SuppressWarnings("unchecked")
@ExtendWith(MockitoExtension.class)
class KakaoLocalClientTest {

    private RestClient restClient;
    private RestClient.RequestHeadersUriSpec<?> uriSpec;
    private RestClient.ResponseSpec responseSpec;
    private KakaoLocalClient kakaoLocalClient;

    @BeforeEach
    void setUp() {
        restClient = mock(RestClient.class);
        uriSpec = mock(RestClient.RequestHeadersUriSpec.class);
        responseSpec = mock(RestClient.ResponseSpec.class);

        RestClient.Builder builder = mock(RestClient.Builder.class);
        when(builder.baseUrl(anyString())).thenReturn(builder);
        when(builder.requestFactory(any())).thenReturn(builder);
        when(builder.build()).thenReturn(restClient);

        kakaoLocalClient = new KakaoLocalClient(builder, "https://dapi.kakao.com", "test-key");

        doReturn(uriSpec).when(restClient).get();
        doReturn(uriSpec).when(uriSpec).uri(any(Function.class));
        doReturn(uriSpec).when(uriSpec).header(anyString(), anyString());
        doReturn(responseSpec).when(uriSpec).retrieve();
    }

    @Test
    void coordToRegionCode_B타입_코드에서_레벨별_코드를_추출한다() {
        // given: H(행정동)와 B(법정동) 둘 다 반환되는 정상 응답
        KakaoRegionResponse response = new KakaoRegionResponse(List.of(
                new KakaoRegionResponse.Document("H", "1168053000", "서울 강남구 대치4동", "서울", "강남구", "대치4동", 127.0495556, 37.4947206),
                new KakaoRegionResponse.Document("B", "1168010800", "서울 강남구 대치4동", "서울", "강남구", "대치4동", 127.0495556, 37.4947206)
        ));
        when(responseSpec.body(KakaoRegionResponse.class)).thenReturn(response);

        // when
        RegionCodeResult result = kakaoLocalClient.coordToRegionCode(127.0495556, 37.4947206);

        // then
        assertThat(result.sidoCode()).isEqualTo("11");
        assertThat(result.sigunguCode()).isEqualTo("11680");
        assertThat(result.dongCode()).isEqualTo("11680108");
        assertThat(result.fullCode()).isEqualTo("1168010800");
    }

    @Test
    void coordToRegionCode_H타입만_있으면_GEOCODING_FAILED_예외() {
        // given: B(법정동) 타입 없이 H(행정동)만 반환
        KakaoRegionResponse response = new KakaoRegionResponse(List.of(
                new KakaoRegionResponse.Document("H", "1168053000", "서울 강남구 대치4동", "서울", "강남구", "대치4동", 127.0, 37.0)
        ));
        when(responseSpec.body(KakaoRegionResponse.class)).thenReturn(response);

        // when & then
        assertThatThrownBy(() -> kakaoLocalClient.coordToRegionCode(127.0, 37.0))
                .isInstanceOf(CustomException.class)
                .extracting(e -> ((CustomException) e).getErrorCode())
                .isEqualTo(ErrorCode.PLACE_GEOCODING_FAILED);
    }

    @Test
    void coordToRegionCode_빈_documents_이면_GEOCODING_FAILED_예외() {
        KakaoRegionResponse response = new KakaoRegionResponse(List.of());
        when(responseSpec.body(KakaoRegionResponse.class)).thenReturn(response);

        assertThatThrownBy(() -> kakaoLocalClient.coordToRegionCode(127.0, 37.0))
                .isInstanceOf(CustomException.class)
                .extracting(e -> ((CustomException) e).getErrorCode())
                .isEqualTo(ErrorCode.PLACE_GEOCODING_FAILED);
    }

    @Test
    void coordToRegionCode_응답이_null이면_GEOCODING_FAILED_예외() {
        when(responseSpec.body(KakaoRegionResponse.class)).thenReturn(null);

        assertThatThrownBy(() -> kakaoLocalClient.coordToRegionCode(127.0, 37.0))
                .isInstanceOf(CustomException.class)
                .extracting(e -> ((CustomException) e).getErrorCode())
                .isEqualTo(ErrorCode.PLACE_GEOCODING_FAILED);
    }
}
