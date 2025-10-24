package com.tradingbot.presentation.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class ApiResponseTest {

    @Test
    @DisplayName("성공 응답을 데이터와 함께 생성할 수 있다")
    void shouldCreateSuccessResponseWithData() {
        // given
        String message = "Operation successful";
        String data = "test-data";

        // when
        ApiResponse<String> response = ApiResponse.success(message, data);

        // then
        assertThat(response.getStatus()).isEqualTo("success");
        assertThat(response.getMessage()).isEqualTo(message);
        assertThat(response.getData()).isEqualTo(data);
        assertThat(response.getTimestamp()).isNotNull();
        assertThat(response.getTimestamp()).isBefore(LocalDateTime.now().plusSeconds(1));
    }

    @Test
    @DisplayName("성공 응답을 데이터 없이 생성할 수 있다")
    void shouldCreateSuccessResponseWithoutData() {
        // given
        String message = "Operation successful";

        // when
        ApiResponse<String> response = ApiResponse.success(message);

        // then
        assertThat(response.getStatus()).isEqualTo("success");
        assertThat(response.getMessage()).isEqualTo(message);
        assertThat(response.getData()).isNull();
        assertThat(response.getTimestamp()).isNotNull();
    }

    @Test
    @DisplayName("생성 응답을 데이터와 함께 생성할 수 있다")
    void shouldCreateCreatedResponseWithData() {
        // given
        String message = "Resource created";
        String data = "created-resource";

        // when
        ApiResponse<String> response = ApiResponse.created(message, data);

        // then
        assertThat(response.getStatus()).isEqualTo("created");
        assertThat(response.getMessage()).isEqualTo(message);
        assertThat(response.getData()).isEqualTo(data);
        assertThat(response.getTimestamp()).isNotNull();
    }

    @Test
    @DisplayName("이미 존재함 응답을 데이터와 함께 생성할 수 있다")
    void shouldCreateAlreadyExistsResponseWithData() {
        // given
        String message = "Resource already exists";
        String data = "existing-resource";

        // when
        ApiResponse<String> response = ApiResponse.alreadyExists(message, data);

        // then
        assertThat(response.getStatus()).isEqualTo("already_exists");
        assertThat(response.getMessage()).isEqualTo(message);
        assertThat(response.getData()).isEqualTo(data);
        assertThat(response.getTimestamp()).isNotNull();
    }

    @Test
    @DisplayName("찾을 수 없음 응답을 데이터와 함께 생성할 수 있다")
    void shouldCreateNotFoundResponseWithData() {
        // given
        String message = "Resource not found";
        String data = "error-details";

        // when
        ApiResponse<String> response = ApiResponse.notFound(message, data);

        // then
        assertThat(response.getStatus()).isEqualTo("not_found");
        assertThat(response.getMessage()).isEqualTo(message);
        assertThat(response.getData()).isEqualTo(data);
        assertThat(response.getTimestamp()).isNotNull();
    }

    @Test
    @DisplayName("찾을 수 없음 응답을 데이터 없이 생성할 수 있다")
    void shouldCreateNotFoundResponseWithoutData() {
        // given
        String message = "Resource not found";

        // when
        ApiResponse<Object> response = ApiResponse.notFound(message, null);

        // then
        assertThat(response.getStatus()).isEqualTo("not_found");
        assertThat(response.getMessage()).isEqualTo(message);
        assertThat(response.getData()).isNull();
        assertThat(response.getTimestamp()).isNotNull();
    }

    @Test
    @DisplayName("타임스탬프가 현재 시간 근처에 설정된다")
    void shouldSetTimestampNearCurrentTime() {
        // given
        LocalDateTime beforeCreation = LocalDateTime.now().minusSeconds(1);

        // when
        ApiResponse<String> response = ApiResponse.notFound("Test message", "test");

        // then
        LocalDateTime afterCreation = LocalDateTime.now().plusSeconds(1);
        assertThat(response.getTimestamp()).isAfter(beforeCreation);
        assertThat(response.getTimestamp()).isBefore(afterCreation);
    }

    @Test
    @DisplayName("제네릭 타입이 다른 데이터 타입에 대해서도 정상 작동한다")
    void shouldWorkWithDifferentDataTypes() {
        // given
        Integer integerData = 42;
        Boolean booleanData = true;

        // when
        ApiResponse<Integer> intResponse = ApiResponse.notFound("Number not found", integerData);
        ApiResponse<Boolean> boolResponse = ApiResponse.notFound("Boolean not found", booleanData);

        // then
        assertThat(intResponse.getData()).isEqualTo(integerData);
        assertThat(boolResponse.getData()).isEqualTo(booleanData);
        assertThat(intResponse.getStatus()).isEqualTo("not_found");
        assertThat(boolResponse.getStatus()).isEqualTo("not_found");
    }
}