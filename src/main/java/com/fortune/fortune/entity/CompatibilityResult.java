package com.fortune.fortune.entity;

import lombok.Builder;
import lombok.Data;

/**
 * DB 테이블이 아니라, 화면에 뿌려줄 궁합 결과를 담는 DTO입니다.
 */
@Data
@Builder
public class CompatibilityResult {

    /** 전체 궁합 점수 (0~100) */
    private int score;

    /** 한 줄 요약 (네이버 스타일 종합 요약) */
    private String summary;

    /** 연애/감정 궁합 설명 */
    private String loveComment;

    /** 대화/성향/소통 스타일 궁합 설명 */
    private String communicationComment;

    /** 오늘의 조언 / 두 사람이 신경 쓰면 좋은 포인트 */
    private String advice;
}
