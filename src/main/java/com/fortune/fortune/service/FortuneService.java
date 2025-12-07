package com.fortune.fortune.service;

import com.fortune.fortune.entity.Fortune;
import com.fortune.fortune.entity.UserFortune;
import com.fortune.fortune.entity.ZodiacSign;
import com.fortune.fortune.repository.FortuneRepository;
import com.fortune.fortune.repository.UserFortuneRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FortuneService {

    private final FortuneRepository fortuneRepository;
    private final UserFortuneRepository userFortuneRepository;
    private final GptService gptService;

    // AI 해설 가져오기
    public String getAiCommentary(String fortuneText) {
        return gptService.getAiCommentary(fortuneText);
    }

    public String generateGptFortuneForPeriod(String period, String userName, ZodiacSign zodiacSign) {
        return gptService.generateGptFortuneForPeriod(period, userName, zodiacSign);
    }

    private final String[] generalFortunes = {
            "오늘은 당신을 둘러싼 전반적인 분위기가 부드럽고 안정적입니다.\n삶의 흐름이 자연스럽게 이어지고 기대하지 않았던 작은 행운도 따라옵니다.\n평소보다 마음이 편안해지는 하루가 될 것입니다.",
            "좋은 기운이 당신을 감싸고 있어 모든 일이 원활하게 흘러갑니다.\n주변에서 긍정적인 소식이 들려오고 관계에서도 조화가 형성됩니다.\n기분 좋은 변화가 다가오는 날입니다.",
            "오늘은 새로운 시작을 하기 좋은 때입니다.\n막혀있던 문제가 조금씩 풀리기 시작하고 여유가 생길 수 있습니다.\n작은 노력도 큰 성과를 이룰 수 있습니다.",
            "평소보다 직감이 예리해져 중요한 결정을 내리기 좋은 날입니다.\n갈등이나 고민이 있었다면 해결의 실마리가 보일 것입니다.\n당신의 선택이 좋은 결과로 이어집니다.",
            "기운의 균형이 잘 맞춰져 있어 감정적으로도 안정적입니다.\n평소보다 집중력과 의지가 살아나 목표에 한 걸음 더 다가갈 수 있습니다.\n움직이는 만큼 흐름이 더 좋아집니다.",
            "주변 사람들과의 관계가 더 깊어지고 신뢰가 쌓이는 시기입니다.\n당신의 솔직함과 성실함이 긍정적으로 평가됩니다.\n누군가에게 큰 도움을 주거나 받게 될 수 있습니다.",
            "막혀 있던 마음이 풀어지고 생각이 정리되는 날입니다.\n스스로를 돌아보며 앞으로의 계획을 세우기 적합한 시기입니다.\n당신의 선택이 길을 넓혀줄 것입니다.",
            "새로운 기회가 예상치 못한 곳에서 나타날 수 있습니다.\n평소보다 도전 정신이 강해지며 변화를 받아들이기 쉬워집니다.\n작은 용기가 큰 행운으로 돌아옵니다.",
            "당신의 매력과 능력이 자연스럽게 드러나는 날입니다.\n주변 사람들에게 좋은 인상을 남길 수 있으며, 협력 관계도 좋아집니다.\n자신감 있게 움직여 보세요.",
            "오늘은 평범해 보일 수 있지만 중요한 힌트를 얻는 날입니다.\n일상의 작은 순간에서 통찰을 얻을 수 있고 앞으로의 방향 설정에 도움이 됩니다.",
            "당신의 삶에 안정과 활력이 함께 찾아옵니다.\n부담되던 일도 가볍게 느껴지고 긍정적인 에너지가 하루 전체를 감쌉니다.",
            "지금은 새로운 경험을 받아들이기에 완벽한 시기입니다.\n두려움보다 기대감이 더 큰 하루가 될 수 있습니다.\n당신의 선택이 당신을 성장하게 합니다.",
            "오늘은 난관이 있어도 쉽게 해결할 힘이 생깁니다.\n누군가의 조언이 큰 도움이 될 수 있으니 귀 기울여 보세요.\n협력 속에서 행운이 깃듭니다.",
            "기분 좋게 시작해 기분 좋게 마무리할 수 있는 날입니다.\n그동안 미뤄둔 일을 처리하면 의외로 쉽게 해결됩니다.\n움직이면 움직일수록 행운이 따라옵니다.",
            "당신의 성실함이 빛을 발하는 하루입니다.\n작은 성취가 연달아 이루어지며 자신감이 회복됩니다.\n긍정적인 흐름 속에서 의미 있는 하루를 보내게 될 것입니다."
    };


    private final String[] loveFortunes = {
            "오늘은 감정의 교류가 활발해져 사람들과의 관계가 더욱 깊어집니다.\n연인 또는 좋아하는 사람과의 대화에서 따뜻한 감정을 느낄 수 있습니다.\n상대에게 진심을 표현하면 좋은 반응을 기대할 수 있습니다.",
            "마음속 고민이 풀리고 편안한 감정의 흐름이 만들어집니다.\n상대방의 마음을 자연스럽게 이해하게 되고 오해가 해소될 수 있습니다.\n사랑이 한 단계 성장하는 날입니다.",
            "새로운 인연이 당신의 일상 가까이 다가올 수 있습니다.\n평소와 다르게 친근한 대화를 나누는 사람이 생길 수 있습니다.\n운명적인 흐름이 만들어지는 날입니다.",
            "연인과의 갈등이 있었다면 오늘은 화해의 기운이 강해집니다.\n차분한 감정과 성숙한 대화가 서로를 더 이해하게 합니다.\n관계가 안정적으로 굳어지는 시기입니다.",
            "당신의 매력이 자연스럽게 드러나 주변 사람들의 관심을 끌게 됩니다.\n호감 가는 사람이 당신에게 좋은 인상을 받게 될 것입니다.\n새로운 시작의 기운이 강합니다.",
            "연애운이 상승하며 감정 표현이 더 쉬워지는 날입니다.\n솔직하게 마음을 드러내면 좋은 결과로 이어집니다.\n상대방도 당신의 진심을 느낄 것입니다.",
            "오늘은 짝사랑 중인 사람에게 다가가기 좋은 날입니다.\n작은 관심 표시만으로도 상대에게 긍정적인 인상을 남기게 됩니다.\n용기를 내보세요.",
            "과거 감정에서 벗어나 새롭게 시작할 수 있는 기운이 들어옵니다.\n정리해야 할 감정이 있다면 편안하게 마무리할 수 있습니다.\n새로운 사랑이 준비되는 시기입니다.",
            "연인과의 감정 교류가 활발해지며 특별한 시간을 보낼 수 있습니다.\n서로에게 의지하게 되고 안정감을 느낄 수 있습니다.\n사랑의 깊이가 더해지는 날입니다.",
            "당신의 진심이 상대에게 그대로 전달되는 날입니다.\n말보다 행동에서 감동이 만들어질 수 있습니다.\n자연스럽게 관계가 더 가까워집니다.",
            "사람들과의 소통이 활발하여 새로운 만남이 생길 확률이 높습니다.\n예상치 못한 호감이 싹틀 수 있는 시기입니다.\n편안한 마음으로 대하면 더 좋아집니다.",
            "애정운의 흐름이 좋아 연애 성사 확률이 올라갑니다.\n상대도 당신에게 긍정적인 감정을 가지고 있을 수 있습니다.\n과감한 표현이 행운을 가져옵니다.",
            "오늘은 감정적으로 풍요로운 날입니다.\n사랑하는 사람과의 시간이 특별하게 느껴질 것입니다.\n고마운 마음을 표현해보세요.",
            "새로운 인연, 우연한 만남 등 로맨틱한 기운이 들어오는 시기입니다.\n설렘과 기대감이 커지는 날입니다.\n긍정적인 마음으로 주변을 살펴보세요.",
            "서로의 감정을 더욱 깊이 이해할 수 있는 시간이 주어집니다.\n감정적인 진폭이 넓어지는 만큼 더 나은 사랑의 방향을 찾을 수 있습니다.\n행복한 순간이 다가옵니다."
    };

    private final String[] moneyFortunes = {
            "오늘은 금전적인 흐름이 안정적이며 계산이 정확하게 맞아떨어지는 날입니다.\n지출보다 수입이 더 커질 가능성이 있으니 작은 기회도 놓치지 마세요.\n특히 실속 있는 소비가 행운을 가져옵니다.",
            "뜻밖의 수입이 들어오거나 지출을 절약할 수 있는 순간이 생깁니다.\n조금만 신중하게 판단한다면 큰 이득을 볼 수 있습니다.\n지혜로운 소비가 필요한 시기입니다.",
            "금전적으로 부담되던 일이 조금씩 가벼워지는 날입니다.\n당신의 선택이 재정에 긍정적인 변화를 가져옵니다.\n불필요한 지출만 줄여도 여유가 생길 것입니다.",
            "지금은 새로운 방식의 재테크나 작은 투자에 관심을 가질 만합니다.\n다만 급하게 결정하지 말고 신중히 정보를 모아 움직이는 것이 좋습니다.\n충동적인 지출은 피하세요.",
            "예상치 못한 절약 기회가 생깁니다.\n평소보다 금전 감각이 좋아지고 실수를 줄일 수 있는 날입니다.\n계획적으로 움직인다면 큰 혜택이 찾아옵니다.",
            "중요한 금전 거래는 오늘 처리하면 안정적으로 마무리됩니다.\n신뢰할 수 있는 사람과 상의하면 더욱 좋은 결과를 얻습니다.\n현명한 판단이 필요한 때입니다.",
            "불투명하던 재정 상황에 빛이 들어옵니다.\n지출보다 절약에 초점을 맞추면 큰 효과를 보게 됩니다.\n장기적인 계획을 세우기 좋은 날입니다.",
            "지갑을 두텁게 만들어 줄 작은 행운이 찾아옵니다.\n선물, 쿠폰, 할인 혜택 등 의외의 이득을 얻을 수 있습니다.\n운이 따라주는 소비 타이밍입니다.",
            "당신이 쓴 비용이 좋은 결과로 돌아올 가능성이 높습니다.\n필요한 곳에 적절히 투자하면 큰 보상을 기대할 수 있습니다.\n돈의 흐름이 안정적입니다.",
            "큰 돈을 벌 기회는 아니지만, 잃을 일도 없는 안정적인 날입니다.\n자잘한 지출만 조절해도 훌륭한 하루가 됩니다.\n알뜰함이 중요한 날입니다.",
            "오늘은 재정 상태를 점검하기에 최적의 시기입니다.\n지출을 기록하고 예산을 계획하면 놀랍도록 정리가 잘 됩니다.\n미래 재정 안정에 큰 도움이 됩니다.",
            "각종 지출 중 꼭 필요한 부분만 남기면 여유 자금이 생깁니다.\n오늘의 절약은 다음 주에 큰 행운으로 돌아옵니다.\n현명한 지출이 필요한 날입니다.",
            "금전적으로 고민하던 일이 해결될 조짐이 보입니다.\n도움이 필요하다면 주저하지 말고 전문가나 지인을 찾아보세요.\n현명한 선택이 금전운을 상승시킵니다.",
            "오늘은 지출이 생기더라도 그만한 가치가 있는 날입니다.\n중요한 곳에 사용한 돈은 좋은 에너지로 돌아옵니다.\n허투루 쓰지 않는다면 걱정할 필요 없습니다.",
            "금전과 관련해 신뢰할 만한 제안을 받을 수 있습니다.\n하지만 서두르지 말고 충분히 확인한 뒤 진행하세요.\n안정과 신중함이 행운을 부릅니다."
    };

    private final String[] healthFortunes = {
            "오늘은 체력과 집중력이 평소보다 좋아지는 날입니다.\n몸과 마음이 모두 가벼워져 평소보다 활동량이 늘어날 수 있습니다.\n적당한 운동이 건강운을 더욱 상승시킵니다.",
            "컨디션이 안정되며 일상에서 에너지가 솟아나는 것을 느낄 수 있습니다.\n몸이 가벼워져 생산성이 높아지는 하루입니다.\n잠시 스트레칭을 하며 활력을 유지해보세요.",
            "그동안 쌓였던 피로가 조금씩 풀리기 시작합니다.\n충분한 휴식과 수면이 건강에 큰 회복을 가져옵니다.\n몸이 보내는 신호에 귀 기울여야 합니다.",
            "가벼운 감기나 피로감이 있을 수 있으니 무리하지 않는 것이 좋습니다.\n따뜻한 음식이나 물을 충분히 섭취하면 도움이 됩니다.\n휴식이 필요한 시간입니다.",
            "스트레스가 줄어들어 마음이 편안해지고 집중력이 올라갑니다.\n정신적 안정이 건강에도 긍정적인 영향을 줍니다.\n가벼운 산책이 큰 효과를 줍니다.",
            "오늘은 마음의 균형이 좋아져 심신이 모두 안정됩니다.\n긍정적인 마음가짐이 건강운을 더욱 높여줍니다.\n호흡이나 명상을 해보는 것도 좋습니다.",
            "활동하기 좋은 날이며, 짧은 운동도 몸을 크게 상쾌하게 만들 수 있습니다.\n꾸준한 움직임이 건강운을 상승시켜줍니다.\n무리하지 않는 선에서 운동해보세요.",
            "긴장했던 마음이 풀리며 컨디션이 회복되는 시기입니다.\n스트레스가 많았다면 오늘은 가벼운 휴식이 도움이 됩니다.\n여유로운 시간을 가져보세요.",
            "건강을 위한 새로운 습관을 만들기 좋은 날입니다.\n식습관이나 수면 패턴을 조정하면 효과가 금방 나타납니다.\n작은 변화가 큰 건강을 만듭니다.",
            "평소보다 면역력이 상승하여 컨디션이 좋아질 수 있습니다.\n활동량을 늘려도 부담이 적습니다.\n건강과 활력의 흐름이 좋습니다.",
            "소소한 피로가 쌓일 수 있으니 충분한 물 섭취가 필요합니다.\n몸을 따뜻하게 보호하면 건강운이 유지됩니다.\n오늘은 무리하지 않는 것이 좋습니다.",
            "부드러운 스트레칭이나 요가가 큰 효과를 발휘합니다.\n근육의 긴장을 풀고 혈액 흐름을 좋게 만듭니다.\n몸이 원하는 만큼만 움직이세요.",
            "오늘은 식사 조절이 중요합니다.\n잘 먹고 잘 쉬는 것이 건강운을 높이는 핵심입니다.\n몸에 좋은 음식을 선택해보세요.",
            "불필요한 생각을 줄이고 마음을 편안히 하는 것이 건강에 도움이 됩니다.\n스트레스 관리가 건강을 지키는 중심이 됩니다.\n편안한 마음이 최고의 보약입니다.",
            "컨디션 회복 속도가 빨라지는 날입니다.\n그동안 지쳐 있었다면 오늘부터 에너지가 살아나기 시작합니다.\n적절한 휴식을 취하면 생기가 되살아납니다."
    };

    private final String[] dailyFortunes = {
            "오늘은 마음이 한결 편안해지고 감정의 균형이 맞춰지는 날입니다.\n" +
                    "불안했던 마음이 잦아들고 집중하기 좋은 흐름이 들어옵니다.\n" +
                    "작은 선택도 좋은 결과를 가져올 수 있습니다.",

            "오늘은 예상하지 못한 작은 행운이 찾아올 수 있습니다.\n" +
                    "걱정하던 일이 자연스럽게 해결될 가능성이 있습니다.\n" +
                    "가볍게 움직이려는 태도가 운을 더 좋게 합니다."
    };

    private final String[] generalMale = {
            "오늘은 도전적인 기운이 강하게 들어옵니다.",
            "행동력이 강해져 목표 달성에 유리한 날입니다.",
            "결단력 있는 선택이 좋은 결과를 만듭니다."
    };

    private final String[] generalFemale = {
            "오늘은 감성이 풍부해지고 인간관계에 운이 강합니다.",
            "섬세한 감각이 빛나는 날입니다.",
            "따뜻한 배려가 좋은 흐름을 만듭니다."
    };

    private final String[] loveMale = {
            "남성에게 특히 유리한 인연운이 들어옵니다.",
            "당신의 매력이 돋보이는 날입니다.",
            "새로운 만남에서 좋은 흐름이 있습니다."
    };

    private final String[] loveFemale = {
            "여성에게 사랑의 기운이 강하게 들어옵니다.",
            "상대가 먼저 관심을 보일 수 있는 날입니다.",
            "따뜻한 감정 교류가 쉽게 일어납니다."
    };

    public ZodiacSign calculateZodiacSign(LocalDate birthDate) {
        return ZodiacSign.fromBirthDate(birthDate.getMonthValue(), birthDate.getDayOfMonth());
    }

    public Fortune getTodayFortune(ZodiacSign zodiacSign, String gender, String calendarType, String bornTime) {
        LocalDate today = LocalDate.now();

        List<Fortune> fortunes = fortuneRepository.findByZodiacSignAndFortuneDate(zodiacSign, today);

        // 이미 저장된 운세가 있다면 가져오기
        if (!fortunes.isEmpty()) {
            Fortune f = fortunes.get(0);

            // 🔥 점수가 null이면 → 새로 생성해서 저장하고 덮어쓰기
            if (f.getOverallScore() == null
                    || f.getMoneyScore() == null
                    || f.getLoveScore() == null
                    || f.getHealthScore() == null) {

                // 새 운세 생성
                Fortune newF = generateFortune(zodiacSign, today, gender, calendarType, bornTime);

                // 기존 DB 데이터 교체
                f.setGeneralFortune(newF.getGeneralFortune());
                f.setLoveFortune(newF.getLoveFortune());
                f.setMoneyFortune(newF.getMoneyFortune());
                f.setHealthFortune(newF.getHealthFortune());

                f.setOverallScore(newF.getOverallScore());
                f.setMoneyScore(newF.getMoneyScore());
                f.setLoveScore(newF.getLoveScore());
                f.setHealthScore(newF.getHealthScore());

                f.setLuckyColor(newF.getLuckyColor());
                f.setLuckyItem(newF.getLuckyItem());
                f.setLuckyNumber(newF.getLuckyNumber());
                f.setLuckyPartner(newF.getLuckyPartner());

                return fortuneRepository.save(f);
            }

            return f;
        }

        // 오늘 운세가 없다면 새로 생성
        return generateFortune(zodiacSign, today, gender, calendarType, bornTime);
    }


    @Transactional
    public Fortune getFortuneForUser(String userName, LocalDate birthDate, String gender, String calendarType, String bornTime) {
        ZodiacSign zodiacSign = calculateZodiacSign(birthDate);
        // Pass personalization params down
        Fortune fortune = getTodayFortune(zodiacSign, gender, calendarType, bornTime);
        UserFortune userFortune = UserFortune.builder()
                .userName(userName)
                .birthDate(birthDate)
                .zodiacSign(zodiacSign)
                .fortune(fortune)
                .createdAt(LocalDateTime.now())
                .build();
        userFortuneRepository.save(userFortune);
        return fortune;
    }

    public List<UserFortune> getUserFortuneHistory(String userName) {
        return userFortuneRepository.findByUserNameOrderByCreatedAtDesc(userName);
    }

    public String getDailyFortune(LocalDate birthday, LocalDate targetDate) {
        int seed = birthday.getYear() * 10000 + birthday.getMonthValue() * 100 + birthday.getDayOfMonth() + targetDate.getYear() * 10000 + targetDate.getMonthValue() * 100 + targetDate.getDayOfMonth();
        Random random = new Random(seed);
        return dailyFortunes[random.nextInt(dailyFortunes.length)];
    }

    public String getRangeFortune(LocalDate birthday, LocalDate start, LocalDate end) {
        int seed = birthday.getYear() * 10000 + birthday.getMonthValue() * 100 + birthday.getDayOfMonth() + start.getDayOfYear() * 37 + end.getDayOfYear() * 73;
        Random random = new Random(seed);
        return dailyFortunes[random.nextInt(dailyFortunes.length)];
    }

    private String adjustByBornTime(String text, String bornTime) {
        switch (bornTime) {
            case "子": return text + " 오늘은 집중력이 강해지고 통찰력이 올라옵니다.";
            case "午": return text + " 오후 시간대에 운이 크게 상승합니다.";
            case "亥": return text + " 감정이 예민해질 수 있으니 주의하세요.";
            default: return text;
        }
    }

    // FortuneService.java 안

    @Transactional
    public Fortune generateFortune(ZodiacSign zodiacSign,
                                   LocalDate date,
                                   String gender,
                                   String calendarType,
                                   String bornTime) {

        Random random = new Random(
                zodiacSign.ordinal() * 100000
                        + date.getDayOfYear() * 100
                        + gender.hashCode()
                        + calendarType.hashCode()
                        + bornTime.hashCode()
        );

        // 🔹 텍스트 운세
        String general = gender.equals("female")
                ? generalFemale[random.nextInt(generalFemale.length)]
                : generalMale[random.nextInt(generalMale.length)];

        String love = gender.equals("female")
                ? loveFemale[random.nextInt(loveFemale.length)]
                : loveMale[random.nextInt(loveMale.length)];

        String money = moneyFortunes[random.nextInt(moneyFortunes.length)];
        String health = healthFortunes[random.nextInt(healthFortunes.length)];

        general = adjustByBornTime(general, bornTime);
        love = adjustByBornTime(love, bornTime);
        money = adjustByBornTime(money, bornTime);
        health = adjustByBornTime(health, bornTime);

        // 🔹 점수 생성 (60 ~ 100점 사이)
        int generalScore = 60 + random.nextInt(41);
        int moneyScore = 60 + random.nextInt(41);
        int loveScore = 60 + random.nextInt(41);
        int healthScore = 60 + random.nextInt(41);

        int overallScore = Math.round(
                (generalScore + moneyScore + loveScore + healthScore) / 4.0f
        );

        // 🔹 행운 색 / 아이템
        List<String> colors = Arrays.asList("빨강", "파랑", "노랑", "초록", "보라", "분홍", "주황", "하늘색");
        List<String> items = Arrays.asList("열쇠고리", "펜", "노트", "꽃", "책", "커피", "차", "향수");
        List<String> partners = Arrays.stream(ZodiacSign.values()).map(ZodiacSign::getKoreanName).toList();


        Fortune fortune = Fortune.builder()
                .zodiacSign(zodiacSign)
                .fortuneDate(date)
                .generalFortune(general)
                .loveFortune(love)
                .moneyFortune(money)
                .healthFortune(health)
                .luckyColor(colors.get(random.nextInt(colors.size())))
                .luckyItem(items.get(random.nextInt(items.size())))
                .luckyPartner(partners.get(random.nextInt(partners.size())))
                .luckyNumber(random.nextInt(99) + 1)
                .overallScore(overallScore)
                .moneyScore(moneyScore)
                .loveScore(loveScore)
                .healthScore(healthScore)
                .build();

        return fortuneRepository.save(fortune);
    }


    public record Omikuji(String grade, String summary, String details) {}

    public Omikuji getDdiddiFortune(String ddiddi) {

        Map<String, List<Omikuji>> ddiddiMap = new HashMap<>();

        // 🐭 쥐띠
        ddiddiMap.put("쥐띠", Arrays.asList(
                new Omikuji("대길(大吉)", "빠른 판단력이 빛을 발하는 최고의 날입니다.", "오늘은 빠른 판단력이 유난히 돋보입니다.\n작은 선택이 큰 결과를 만들 수 있는 날입니다.\n기회를 보았다면 주저하지 말고 움직이세요.\n당신의 민첩함이 모든 흐름을 이롭게 합니다."),
                new Omikuji("길(吉)", "새로운 시도가 좋은 반응을 얻습니다.", "평소와는 다른 새로운 시도가 좋은 반응을 얻습니다.\n오랫동안 고민했던 일이 해결될 실마리가 보입니다.\n마음을 여유롭게 가져보세요.\n좋은 변화가 조용히 다가오고 있습니다."),
                new Omikuji("중길(中吉)", "사람들과의 관계에서 도움을 받습니다.", "사람들과의 관계에서 예상치 못한 도움을 받습니다.\n말 한마디로 상황이 유리하게 흘러갈 수 있습니다.\n진심을 담아 대화를 나누어 보세요.\n운이 자연스럽게 따라옵니다.")
        ));

        // 🐮 소띠
        ddiddiMap.put("소띠", Arrays.asList(
                new Omikuji("대길(大吉)", "성실함이 가장 강력한 무기가 됩니다.", "오늘은 성실함이 가장 강력한 무기가 됩니다.\n꾸준히 해오던 일이 좋은 결과로 나타납니다.\n지금의 페이스를 유지하는 것이 가장 좋습니다.\n당신의 진정성이 큰 신뢰를 만듭니다."),
                new Omikuji("길(吉)", "오랫동안 고민하던 일이 자연스럽게 풀립니다.", "오랫동안 고민하던 일이 자연스럽게 풀립니다.\n약간의 인내가 결국 좋은 결실로 이어집니다.\n조급함을 버리고 천천히 걸어가세요.\n운이 당신 뒤에서 밀어주고 있습니다."),
                new Omikuji("중길(中吉)", "주변에서 당신의 노력을 인정받습니다.", "당신의 노력이 주변에서 인정받는 날입니다.\n조용히 해온 일들이 높게 평가됩니다.\n겸손한 태도가 더 큰 기회를 가져옵니다.\n당신의 진가가 드디어 드러나기 시작합니다.")
        ));

        // 🐯 호랑이띠
        ddiddiMap.put("호랑이띠", Arrays.asList(
                new Omikuji("대길(大吉)", "도전 정신이 강해져 무엇이든 할 수 있습니다.", "도전 정신이 강해지는 날입니다.\n새로운 일에 도전하면 성공 확률이 높습니다.\n당신의 에너지가 주변에도 긍정적 영향을 줍니다.\n과감함이 오늘의 키워드입니다."),
                new Omikuji("길(吉)", "자신감이 넘치고 리더십이 빛나는 날입니다.", "매사에 자신감이 넘치는 흐름입니다.\n작은 행동도 큰 효과를 냅니다.\n리더십이 강하게 빛나는 날입니다.\n당신의 한 마디가 분위기를 바꿉니다.")
        ));

        // 🐰 토끼띠
        ddiddiMap.put("토끼띠", Arrays.asList(
                new Omikuji("길(吉)", "차분한 기운 속에서 지혜로운 선택을 합니다.", "차분한 기운이 당신을 감쌉니다.\n지혜로운 선택이 좋은 결과로 이어집니다.\n부드러운 대화가 관계를 회복시킵니다.\n편안함이 하루 전체에 깃듭니다.")
        ));

        // 🐲 용띠
        ddiddiMap.put("용띠", Arrays.asList(
                new Omikuji("대길(大吉)", "당신의 존재감이 강하게 드러나는 날입니다.", "당신의 존재감이 강하게 드러나는 날입니다.\n사람들의 관심이 자연스럽게 모입니다.\n큰 기회가 기다리고 있을 수 있습니다.\n대담하게 움직여도 좋습니다.")
        ));

        // 🐍 뱀띠
        ddiddiMap.put("뱀띠", Arrays.asList(
                new Omikuji("중길(中吉)", "깊은 통찰력으로 문제의 본질을 꿰뚫습니다.", "지혜로운 판단력이 돋보이는 날입니다.\n문제를 깊게 바라볼 수 있습니다.\n사람들이 당신의 의견에 귀 기울입니다.\n차분함이 행운을 가져옵니다.")
        ));

        // 🐴 말띠
        ddiddiMap.put("말띠", Arrays.asList(
                new Omikuji("길(吉)", "활동적인 에너지가 행운을 불러옵니다.", "활동적인 에너지가 강한 날입니다.\n움직일수록 행운이 커집니다.\n새로운 계획을 실천하기 좋습니다.\n당신의 에너지가 주변을 밝힙니다.")
        ));

        // 🐑 양띠
        ddiddiMap.put("양띠", Arrays.asList(
                new Omikuji("소길(小吉)", "평온한 기운이 하루를 감싸 안습니다.", "평온한 기운이 하루를 감쌉니다.\n마음이 가볍고 편안해집니다.\n관계에서도 따뜻한 느낌이 가득합니다.\n안정된 흐름이 이어집니다.")
        ));

        // 🐵 원숭이띠
        ddiddiMap.put("원숭이띠", Arrays.asList(
                new Omikuji("대길(大吉)", "지혜와 재치가 빛나는 최고의 날입니다.", "지혜와 재치가 빛나는 날입니다.\n당신의 판단이 정확합니다.\n유연한 사고가 문제를 해결합니다.\n행운이 함께합니다.")
        ));

        // 🐔 닭띠
        ddiddiMap.put("닭띠", Arrays.asList(
                new Omikuji("중길(中吉)", "집중력과 책임감 있는 모습이 신뢰를 줍니다.", "집중력이 강해지는 날입니다.\n작은 일도 놓치지 않습니다.\n정확한 판단이 행운을 부릅니다.\n성취의 기운입니다.")
        ));

        // 🐶 개띠
        ddiddiMap.put("개띠", Arrays.asList(
                new Omikuji("길(吉)", "기다리던 일이 좋은 방향으로 흘러갑니다.", "기다리던 일이 좋은 방향으로 흘러갑니다.\n희망적인 소식이 들립니다.\n어깨가 가벼워지는 하루입니다.\n긍정적인 에너지가 강합니다.")
        ));

        // 🐷 돼지띠
        ddiddiMap.put("돼지띠", Arrays.asList(
                new Omikuji("대길(大吉)", "재물운과 행운이 강하게 들어오는 날입니다.", "행운이 강하게 들어오는 날입니다.\n작은 일에도 기쁨이 생깁니다.\n넉넉한 기운이 하루를 감쌉니다.\n따뜻한 행복이 찾아옵니다.")
        ));


        List<Omikuji> list = ddiddiMap.get(ddiddi);

        if (list == null || list.isEmpty()) {
            return new Omikuji("운세 정보 없음", "해당 띠의 운세 정보를 불러오지 못했습니다.", "관리자에게 문의해주세요.");
        }

        return list.get(new Random().nextInt(list.size()));
    }

    public String getDdiddiYears(String ddiddi) {
        Map<String, List<Integer>> map = new HashMap<>();
        map.put("쥐띠", Arrays.asList(1948, 1960, 1972, 1984, 1996, 2008, 2020));
        map.put("소띠", Arrays.asList(1949, 1961, 1973, 1985, 1997, 2009, 2021));
        map.put("호랑이띠", Arrays.asList(1950, 1962, 1974, 1986, 1998, 2010, 2022));
        map.put("토끼띠", Arrays.asList(1951, 1963, 1975, 1987, 1999, 2011, 2023));
        map.put("용띠", Arrays.asList(1952, 1964, 1976, 1988, 2000, 2012, 2024));
        map.put("뱀띠", Arrays.asList(1953, 1965, 1977, 1989, 2001, 2013, 2025));
        map.put("말띠", Arrays.asList(1954, 1966, 1978, 1990, 2002, 2014, 2026));
        map.put("양띠", Arrays.asList(1943, 1955, 1967, 1979, 1991, 2003, 2015));
        map.put("원숭이띠", Arrays.asList(1944, 1956, 1968, 1980, 1992, 2004, 2016));
        map.put("닭띠", Arrays.asList(1945, 1957, 1969, 1981, 1993, 2005, 2017));
        map.put("개띠", Arrays.asList(1946, 1958, 1970, 1982, 1994, 2006, 2018));
        map.put("돼지띠", Arrays.asList(1947, 1959, 1971, 1983, 1995, 2007, 2019));
        List<Integer> years = map.get(ddiddi);
        if (years == null) return "정보 없음";
        return years.toString().replaceAll("[\\[\\]]", "");
    }
    public String getDdiddi(int birthYear) {
        String[] ddiNames = {
                "원숭이", // 0
                "닭",     // 1
                "개",     // 2
                "돼지",   // 3
                "쥐",     // 4
                "소",     // 5
                "호랑이", // 6
                "토끼",   // 7
                "용",     // 8
                "뱀",     // 9
                "말",     // 10
                "양"      // 11
        };
        return ddiNames[birthYear % 12];
    }

}