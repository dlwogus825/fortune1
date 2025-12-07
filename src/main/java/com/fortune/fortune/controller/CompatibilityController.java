package com.fortune.fortune.controller;

import com.fortune.fortune.entity.CompatibilityResult;
import com.fortune.fortune.entity.ZodiacSign;
import com.fortune.fortune.service.CompatibilityService;
import com.fortune.fortune.service.FortuneService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Controller
@RequiredArgsConstructor
public class CompatibilityController {

    private final FortuneService fortuneService;
    private final CompatibilityService compatibilityService;

    /** 궁합 폼 화면 (GET) */
    @GetMapping("/compatibility")
    public String showCompatibilityForm() {
        return "compatibility";
    }

    /** 궁합 계산 처리 (POST) */
    @PostMapping("/compatibility")
    public String calculateCompatibility(
            @RequestParam("myBirthDate")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate myBirthDate,
            @RequestParam("partnerBirthDate")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate partnerBirthDate,
            Model model
    ) {

        if (myBirthDate == null || partnerBirthDate == null) {
            model.addAttribute("error", "나와 상대방의 생년월일을 모두 입력해주세요.");
            return "compatibility";
        }

        // 1) 생년월일 → 별자리 자동 계산 (기존 FortuneService 재사용)
        ZodiacSign mySign = fortuneService.calculateZodiacSign(myBirthDate);
        ZodiacSign partnerSign = fortuneService.calculateZodiacSign(partnerBirthDate);

        // 2) 별자리 궁합 계산
        CompatibilityResult result = compatibilityService.calculate(mySign, partnerSign);

        // 3) 화면에 보여줄 형식으로 날짜 포맷팅
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy년 MM월 dd일");

        model.addAttribute("myBirthDate", myBirthDate.format(formatter));
        model.addAttribute("partnerBirthDate", partnerBirthDate.format(formatter));
        model.addAttribute("myBirthDateRaw", myBirthDate);           // input value 유지용
        model.addAttribute("partnerBirthDateRaw", partnerBirthDate); // input value 유지용

        model.addAttribute("mySign", mySign);
        model.addAttribute("partnerSign", partnerSign);
        model.addAttribute("result", result);

        return "compatibility";
    }
}
