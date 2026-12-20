package com.bill.portal.mall.user.sms;

import com.bill.portal.common.core.exception.CheckedException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.time.LocalDate;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Pattern;

/**
 * 商城短信验证码服务。
 * <p>
 * 验证码存 Redis 5 分钟；同一手机号 60 秒内只能发一次、每天最多 10 次。
 * 支持 mock（直接回传验证码）与 aliyun（阿里云短信 SendSms）两种通道。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MallSmsService {

    private static final Pattern PHONE_PATTERN = Pattern.compile("^1\\d{10}$");
    private static final Duration CODE_TTL = Duration.ofMinutes(5);
    private static final Duration RATE_TTL = Duration.ofSeconds(60);
    private static final int DAILY_LIMIT = 10;

    private final StringRedisTemplate redis;
    private final MallSmsProperties properties;
    private final AliyunSmsSender aliyunSmsSender;

    /** 发送验证码；mock 模式下返回验证码，真实通道下返回空串 */
    public String sendCode(String phone, String scene) {
        if (!StringUtils.hasText(phone) || !PHONE_PATTERN.matcher(phone.trim()).matches()) {
            throw new CheckedException("请输入正确的手机号");
        }
        String normalizedPhone = phone.trim();
        String normalizedScene = normalizeScene(scene);
        if (!properties.isMock() && !"aliyun".equalsIgnoreCase(properties.getProvider())) {
            throw new CheckedException("不支持的短信通道：" + properties.getProvider());
        }

        String rateKey = "mall:sms:rate:" + normalizedPhone;
        Boolean acquired = redis.opsForValue().setIfAbsent(rateKey, "1", RATE_TTL);
        if (!Boolean.TRUE.equals(acquired)) {
            throw new CheckedException("验证码发送过于频繁，请稍后再试");
        }
        String dailyKey = "mall:sms:daily:" + normalizedPhone + ":" + LocalDate.now();
        Long count = redis.opsForValue().increment(dailyKey);
        if (count != null && count == 1L) {
            redis.expire(dailyKey, Duration.ofDays(1));
        }
        if (count != null && count > DAILY_LIMIT) {
            throw new CheckedException("今日验证码发送次数已达上限");
        }

        String code = String.format("%06d", ThreadLocalRandom.current().nextInt(1_000_000));
        redis.opsForValue().set(codeKey(normalizedScene, normalizedPhone), code, CODE_TTL);
        if (properties.isMock()) {
            log.info("商城短信验证码(mock) scene={} phone={} code={}",
                    normalizedScene, normalizedPhone, code);
            return code;
        }
        aliyunSmsSender.send(normalizedPhone, code);
        log.info("商城短信验证码已发送 scene={} phone={}", normalizedScene,
                normalizedPhone.substring(0, 3) + "****" + normalizedPhone.substring(7));
        return "";
    }

    /** 校验验证码；校验成功即作废 */
    public void verifyCode(String phone, String scene, String code) {
        if (!StringUtils.hasText(phone) || !PHONE_PATTERN.matcher(phone.trim()).matches()) {
            throw new CheckedException("请输入正确的手机号");
        }
        String normalizedPhone = phone.trim();
        String normalizedScene = normalizeScene(scene);
        String key = codeKey(normalizedScene, normalizedPhone);
        String saved = redis.opsForValue().get(key);
        if (!StringUtils.hasText(saved) || !saved.equals(code == null ? "" : code.trim())) {
            throw new CheckedException("验证码错误或已过期");
        }
        redis.delete(key);
    }

    private String codeKey(String scene, String phone) {
        return "mall:sms:code:" + scene + ":" + phone;
    }

    private String normalizeScene(String scene) {
        if ("register".equals(scene)) {
            return "register";
        }
        if ("reset".equals(scene)) {
            return "reset";
        }
        return "login";
    }
}
