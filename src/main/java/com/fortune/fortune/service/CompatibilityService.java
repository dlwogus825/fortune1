package com.fortune.fortune.service;

import com.fortune.fortune.entity.CompatibilityResult;
import com.fortune.fortune.entity.ZodiacSign;
import org.springframework.stereotype.Service;

/**
 * 별자리 궁합 서비스 (요소 기반 자동 계산 버전)
 * - 12개 별자리를 4원소(불/흙/공기/물)로 나누고
 * - 조합에 따라 점수와 문구를 자동으로 생성한다.
 */
@Service
public class CompatibilityService {

    /**
     * 별자리 궁합 계산
     */
    public CompatibilityResult calculate(ZodiacSign me, ZodiacSign partner) {
        if (me == null || partner == null) {
            return CompatibilityResult.builder()
                    .score(70)
                    .summary("별자리 정보가 정확하지 않아, 기본적인 평범 궁합으로 볼 수 있습니다.")
                    .loveComment("천천히 서로를 알아가며 관계를 만들어가는 것이 좋습니다.")
                    .communicationComment("대화의 속도와 스타일을 맞추려는 노력이 필요합니다.")
                    .advice("성급한 판단보다는 시간을 두고 서로를 이해해 보세요.")
                    .build();
        }

        // 같은 사람일 때(자기 자신과 궁합 보기 방지용)도 그냥 동일 별자리 궁합으로 처리
        if (me == partner) {
            return buildSameSignResult(me);
        }

        Element meElement = getElement(me);
        Element partnerElement = getElement(partner);

        int score = calculateScore(meElement, partnerElement, me, partner);
        String summary = buildSummary(me, partner, meElement, partnerElement, score);
        String loveComment = buildLoveComment(me, partner, meElement, partnerElement);
        String communicationComment = buildCommunicationComment(me, partner, meElement, partnerElement);
        String advice = buildAdvice(me, partner, meElement, partnerElement);

        return CompatibilityResult.builder()
                .score(score)
                .summary(summary)
                .loveComment(loveComment)
                .communicationComment(communicationComment)
                .advice(advice)
                .build();
    }

    /**
     * 같은 별자리끼리 궁합
     */
    private CompatibilityResult buildSameSignResult(ZodiacSign sign) {
        Element element = getElement(sign);

        int score;
        String summary;
        String love;
        String comm;
        String advice;

        switch (element) {
            case FIRE -> {
                score = 91;
                summary = sign.getKoreanName() + "끼리는 에너지 레벨이 비슷해 자연스럽게 호흡이 맞는 조합입니다.";
                love = "연애에서는 서로의 추진력과 열정을 인정해 줄수록 관계가 탄탄해집니다.";
                comm = "대화는 직선적이고 빠르게 오가며, 결정을 내리는 속도도 비슷한 편입니다.";
                advice = "감정이 격해질 때 한 번만 더 숨 고르기를 하면 불필요한 충돌을 줄일 수 있습니다.";
            }
            case EARTH -> {
                score = 89;
                summary = sign.getKoreanName() + "끼리는 안정감과 현실적인 감각이 잘 맞는 차분한 궁합입니다.";
                love = "연애에서는 서두르지 않고 천천히 신뢰를 쌓으며 깊어지는 스타일입니다.";
                comm = "대화는 생활, 미래, 현실적인 주제를 중심으로 차분하게 이어집니다.";
                advice = "서로의 고집이 부딪힐 때 먼저 분위기를 부드럽게 풀어주는 사람이 있으면 더 편안해집니다.";
            }
            case AIR -> {
                score = 93;
                summary = sign.getKoreanName() + "끼리는 생각과 대화 코드가 잘 맞는, 편안하고 유연한 궁합입니다.";
                love = "연애에서는 친구 같은 분위기로 자연스럽게 이어지는 경우가 많습니다.";
                comm = "대화가 끊기지 않고 다양한 주제로 자연스럽게 이어지는 것이 큰 장점입니다.";
                advice = "가끔은 감정 이야기도 솔직하게 나누면 관계가 더 깊어집니다.";
            }
            case WATER -> {
                score = 90;
                summary = sign.getKoreanName() + "끼리는 감정의 깊이가 비슷해 서로를 잘 이해하는 궁합입니다.";
                love = "연애에서는 말보다 분위기와 눈빛, 작은 행동에서 많은 것을 느끼는 스타일입니다.";
                comm = "대화는 공감과 위로, 속마음 공유를 중심으로 조용히 이어집니다.";
                advice = "서로 너무 과하게 몰입하기보다는, 가끔은 개인적인 시간을 확보하는 것도 도움이 됩니다.";
            }
            default -> {
                score = 80;
                summary = sign.getKoreanName() + "끼리의 궁합은 기본적으로 무난하고 안정적인 편입니다.";
                love = "연애에서는 서두르지 않고 자연스러운 흐름을 따르는 것이 좋습니다.";
                comm = "대화는 솔직하고 단순할수록 오해가 적습니다.";
                advice = "기대치를 맞춰 가며 조율하면 관계가 더 편안해집니다.";
            }
        }

        return CompatibilityResult.builder()
                .score(score)
                .summary(summary)
                .loveComment(love)
                .communicationComment(comm)
                .advice(advice)
                .build();
    }

    /**
     * 4원소 분류
     */
    private enum Element {
        FIRE, EARTH, AIR, WATER
    }

    private Element getElement(ZodiacSign sign) {
        return switch (sign) {
            case ARIES, LEO, SAGITTARIUS -> Element.FIRE;
            case TAURUS, VIRGO, CAPRICORN -> Element.EARTH;
            case GEMINI, LIBRA, AQUARIUS -> Element.AIR;
            case CANCER, SCORPIO, PISCES -> Element.WATER;
        };
    }

    /**
     * 원소 조합과 특정 별자리 조합에 따른 점수 계산
     */
    private int calculateScore(Element meE, Element youE, ZodiacSign me, ZodiacSign you) {
        // 일부 유명한 좋은 궁합은 별도로 상향
        if ((me == ZodiacSign.ARIES && you == ZodiacSign.LEO) ||
                (me == ZodiacSign.LEO && you == ZodiacSign.ARIES)) {
            return 96;
        }
        if ((me == ZodiacSign.GEMINI && you == ZodiacSign.LIBRA) ||
                (me == ZodiacSign.LIBRA && you == ZodiacSign.GEMINI)) {
            return 95;
        }
        if ((me == ZodiacSign.SCORPIO && you == ZodiacSign.PISCES) ||
                (me == ZodiacSign.PISCES && you == ZodiacSign.SCORPIO)) {
            return 94;
        }

        // 같은 원소
        if (meE == youE) {
            return switch (meE) {
                case FIRE -> 92;
                case EARTH -> 90;
                case AIR -> 91;
                case WATER -> 90;
            };
        }

        // 잘 맞는 조합: FIRE-AIR, EARTH-WATER
        if ((meE == Element.FIRE && youE == Element.AIR) ||
                (meE == Element.AIR && youE == Element.FIRE)) {
            return 89;
        }
        if ((meE == Element.EARTH && youE == Element.WATER) ||
                (meE == Element.WATER && youE == Element.EARTH)) {
            return 87;
        }

        // 약간 긴장 있지만 보완 가능한 조합: FIRE-EARTH, AIR-WATER
        if ((meE == Element.FIRE && youE == Element.EARTH) ||
                (meE == Element.EARTH && youE == Element.FIRE) ||
                (meE == Element.AIR && youE == Element.WATER) ||
                (meE == Element.WATER && youE == Element.AIR)) {
            return 75;
        }

        // 긴장 많은 조합: FIRE-WATER, AIR-EARTH
        if ((meE == Element.FIRE && youE == Element.WATER) ||
                (meE == Element.WATER && youE == Element.FIRE) ||
                (meE == Element.AIR && youE == Element.EARTH) ||
                (meE == Element.EARTH && youE == Element.AIR)) {
            return 70;
        }

        // 혹시 빠진 경우 기본값
        return 75;
    }

    /**
     * 한 줄 요약
     */
    private String buildSummary(ZodiacSign me,
                                ZodiacSign you,
                                Element meE,
                                Element youE,
                                int score) {

        String pairText = me.getKoreanName() + "와(과) " + you.getKoreanName();

        if (meE == youE) {
            return switch (meE) {
                case FIRE -> pairText + "는 에너지 레벨이 비슷해 함께 있을 때 활기가 살아나는 궁합입니다.";
                case EARTH -> pairText + "는 안정적인 분위기를 공유하며, 오래 볼수록 편안해지는 궁합입니다.";
                case AIR -> pairText + "는 생각과 대화 코드가 잘 맞아, 자연스럽게 연결되는 궁합입니다.";
                case WATER -> pairText + "는 감정선이 비슷해 서로의 마음을 깊이 이해할 수 있는 궁합입니다.";
            };
        }

        // 요소 조합별 요약
        if ((meE == Element.FIRE && youE == Element.AIR) ||
                (meE == Element.AIR && youE == Element.FIRE)) {
            return pairText + "는 서로에게 좋은 자극을 주며, 함께 성장할 수 있는 활기찬 궁합입니다.";
        }
        if ((meE == Element.EARTH && youE == Element.WATER) ||
                (meE == Element.WATER && youE == Element.EARTH)) {
            return pairText + "는 안정과 감성이 자연스럽게 어우러지는, 잔잔하지만 깊은 궁합입니다.";
        }
        if ((meE == Element.FIRE && youE == Element.EARTH) ||
                (meE == Element.EARTH && youE == Element.FIRE)) {
            return pairText + "는 속도와 방식은 다르지만, 방향만 맞추면 든든한 팀이 되는 궁합입니다.";
        }
        if ((meE == Element.AIR && youE == Element.WATER) ||
                (meE == Element.WATER && youE == Element.AIR)) {
            return pairText + "는 생각과 감정의 방식이 달라, 조율을 통해 성장하는 관계입니다.";
        }
        if ((meE == Element.FIRE && youE == Element.WATER) ||
                (meE == Element.WATER && youE == Element.FIRE)) {
            return pairText + "는 강한 끌림과 동시에 감정 온도 차이가 공존하는, 밀도 높은 궁합입니다.";
        }
        if ((meE == Element.AIR && youE == Element.EARTH) ||
                (meE == Element.EARTH && youE == Element.AIR)) {
            return pairText + "는 이상과 현실의 간격을 맞춰 가야 하는, 실용적인 조율형 궁합입니다.";
        }

        // 기본
        return pairText + "의 궁합은 전반적으로 " + score + "점 정도로, 서로를 이해하려는 태도에 따라 충분히 좋은 관계가 될 수 있습니다.";
    }

    /**
     * 연애/감정 코멘트
     */
    private String buildLoveComment(ZodiacSign me,
                                    ZodiacSign you,
                                    Element meE,
                                    Element youE) {

        if (meE == youE) {
            return switch (meE) {
                case FIRE -> "연애에서는 서로의 열정과 추진력을 인정해 줄수록 관계가 빠르게 깊어집니다.";
                case EARTH -> "연애에서는 안정감과 신뢰를 중심으로, 서두르지 않고 단단하게 쌓이는 사랑을 만들어 갑니다.";
                case AIR -> "연애에서는 친구 같은 편안함과 가벼운 설렘이 공존하는, 유연한 스타일의 관계가 형성됩니다.";
                case WATER -> "연애에서는 말보다 감정과 분위기로 소통하며, 서로에게 큰 정서적 지지가 되어 줍니다.";
            };
        }

        if ((meE == Element.FIRE && youE == Element.AIR) ||
                (meE == Element.AIR && youE == Element.FIRE)) {
            return "연애에서는 서로에게 활력을 주고받으며, 함께 있을 때 새로운 시도를 많이 하게 되는 스타일입니다.";
        }
        if ((meE == Element.EARTH && youE == Element.WATER) ||
                (meE == Element.WATER && youE == Element.EARTH)) {
            return "연애에서는 일상 속 작은 순간들을 소중히 여기며, 잔잔하지만 깊은 애정을 나누는 타입입니다.";
        }
        if ((meE == Element.FIRE && youE == Element.EARTH) ||
                (meE == Element.EARTH && youE == Element.FIRE)) {
            return "연애에서는 한쪽의 추진력과 한쪽의 현실감각이 균형을 이루면 장기적으로 탄탄한 관계가 됩니다.";
        }
        if ((meE == Element.AIR && youE == Element.WATER) ||
                (meE == Element.WATER && youE == Element.AIR)) {
            return "연애에서는 감정 표현 방식의 차이가 있지만, 서로의 언어를 이해하려는 노력만 더해지면 따뜻해질 수 있습니다.";
        }
        if ((meE == Element.FIRE && youE == Element.WATER) ||
                (meE == Element.WATER && youE == Element.FIRE)) {
            return "연애에서는 강한 끌림과 동시에 감정 기복이 있을 수 있어, 속도를 조절하는 것이 중요합니다.";
        }
        if ((meE == Element.AIR && youE == Element.EARTH) ||
                (meE == Element.EARTH && youE == Element.AIR)) {
            return "연애에서는 한쪽은 이상과 대화를, 한쪽은 안정과 현실을 중시해, 중간지점을 찾는 과정이 필요합니다.";
        }

        return "연애에서는 서로의 스타일을 있는 그대로 존중할수록, 편안하고 자연스러운 관계를 만들 수 있습니다.";
    }

    /**
     * 소통/성향 코멘트
     */
    private String buildCommunicationComment(ZodiacSign me,
                                             ZodiacSign you,
                                             Element meE,
                                             Element youE) {

        if (meE == youE) {
            return switch (meE) {
                case FIRE -> "대화는 직관적이고 빠르게 오가며, 결론을 빨리 내리는 편입니다.";
                case EARTH -> "대화는 차분하고 현실적인 주제를 중심으로 진행되는 경우가 많습니다.";
                case AIR -> "대화는 다양한 주제로 자연스럽게 확장되며, 말이 잘 통한다는 느낌을 받기 쉽습니다.";
                case WATER -> "대화는 구체적인 정보보다는 감정과 분위기, 속마음을 나누는 쪽에 가깝습니다.";
            };
        }

        if ((meE == Element.FIRE && youE == Element.AIR) ||
                (meE == Element.AIR && youE == Element.FIRE)) {
            return "대화에서는 아이디어가 빠르게 오가며, 즉흥적인 제안도 가볍게 받아들이는 편입니다.";
        }
        if ((meE == Element.EARTH && youE == Element.WATER) ||
                (meE == Element.WATER && youE == Element.EARTH)) {
            return "대화는 감정과 현실 사이를 오가면서, 실질적인 도움을 주고받는 방향으로 흐르기 쉽습니다.";
        }
        if ((meE == Element.FIRE && youE == Element.EARTH) ||
                (meE == Element.EARTH && youE == Element.FIRE)) {
            return "대화에서는 속도 차이가 있을 수 있어, 결론을 서두르지 않는 태도가 필요합니다.";
        }
        if ((meE == Element.AIR && youE == Element.WATER) ||
                (meE == Element.WATER && youE == Element.AIR)) {
            return "대화에서는 생각과 감정의 해석 방식 차이가 있어, 질문을 통해 확인하는 과정이 중요합니다.";
        }
        if ((meE == Element.FIRE && youE == Element.WATER) ||
                (meE == Element.WATER && youE == Element.FIRE)) {
            return "대화에서는 감정이 격해지지 않도록, 말의 강도와 속도를 조절하는 것이 도움이 됩니다.";
        }
        if ((meE == Element.AIR && youE == Element.EARTH) ||
                (meE == Element.EARTH && youE == Element.AIR)) {
            return "대화에서는 한쪽이 구체적 예시를, 한쪽이 전체 그림을 설명하면 이해가 더 빨라집니다.";
        }

        return "대화에서는 서두르기보다는, 서로의 의도를 한 번 더 확인하는 여유가 도움이 됩니다.";
    }

    /**
     * 오늘의 조언 / 관계 팁
     */
    private String buildAdvice(ZodiacSign me,
                               ZodiacSign you,
                               Element meE,
                               Element youE) {

        if (meE == youE) {
            return switch (meE) {
                case FIRE -> "서로의 열정을 꺾기보다는, 같은 방향으로 잘 묶어 주면 강력한 팀이 됩니다.";
                case EARTH -> "완벽함보다 적절한 타협을 택하면, 관계가 훨씬 편안해집니다.";
                case AIR -> "생각이 잘 통할수록, 가끔은 감정에 대한 이야기도 나누면 좋습니다.";
                case WATER -> "너무 깊이 몰입하기보다, 서로에게 작은 여유 공간을 남겨 두면 더 오래 갑니다.";
            };
        }

        if ((meE == Element.FIRE && youE == Element.AIR) ||
                (meE == Element.AIR && youE == Element.FIRE)) {
            return "서로의 자유로움을 인정하면서도, 기본적인 약속은 명확하게 맞춰 두면 좋습니다.";
        }
        if ((meE == Element.EARTH && youE == Element.WATER) ||
                (meE == Element.WATER && youE == Element.EARTH)) {
            return "작은 표현이라도 자주 해 준다면, 관계의 안정감이 더 커질 것입니다.";
        }
        if ((meE == Element.FIRE && youE == Element.EARTH) ||
                (meE == Element.EARTH && youE == Element.FIRE)) {
            return "서로의 속도가 다르다는 사실을 인정하고, 중간 속도를 함께 찾는 것이 중요합니다.";
        }
        if ((meE == Element.AIR && youE == Element.WATER) ||
                (meE == Element.WATER && youE == Element.AIR)) {
            return "상대가 무엇을 느끼는지, 그리고 무엇을 생각하는지 차례로 들어보는 시간이 필요합니다.";
        }
        if ((meE == Element.FIRE && youE == Element.WATER) ||
                (meE == Element.WATER && youE == Element.FIRE)) {
            return "감정이 올라오는 순간에 바로 대화하기보다, 조금 진정된 뒤에 이야기하는 것이 좋습니다.";
        }
        if ((meE == Element.AIR && youE == Element.EARTH) ||
                (meE == Element.EARTH && youE == Element.AIR)) {
            return "이상과 현실 중 하나를 포기하기보다는, 둘이 함께 만족할 수 있는 기준을 만들어 보세요.";
        }

        return "서로의 다름을 단점이 아닌 보완 포인트로 바라볼 때, 관계는 훨씬 더 편안해집니다.";
    }
}
