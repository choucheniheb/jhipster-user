package org.fleetmanagement.user.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class UserTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    public static User getUserSample1() {
        return new User()
            .id(1L)
            .firstName("firstName1")
            .lastName("lastName1")
            .profileImageUrl("profileImageUrl1")
            .mail("mail1")
            .phoneNumber("phoneNumber1")
            .password("password1")
            .oldPassword("oldPassword1")
            .verificationToken("verificationToken1")
            .resetToken("resetToken1")
            .twoFactorCode("twoFactorCode1");
    }

    public static User getUserSample2() {
        return new User()
            .id(2L)
            .firstName("firstName2")
            .lastName("lastName2")
            .profileImageUrl("profileImageUrl2")
            .mail("mail2")
            .phoneNumber("phoneNumber2")
            .password("password2")
            .oldPassword("oldPassword2")
            .verificationToken("verificationToken2")
            .resetToken("resetToken2")
            .twoFactorCode("twoFactorCode2");
    }

    public static User getUserRandomSampleGenerator() {
        return new User()
            .id(longCount.incrementAndGet())
            .firstName(UUID.randomUUID().toString())
            .lastName(UUID.randomUUID().toString())
            .profileImageUrl(UUID.randomUUID().toString())
            .mail(UUID.randomUUID().toString())
            .phoneNumber(UUID.randomUUID().toString())
            .password(UUID.randomUUID().toString())
            .oldPassword(UUID.randomUUID().toString())
            .verificationToken(UUID.randomUUID().toString())
            .resetToken(UUID.randomUUID().toString())
            .twoFactorCode(UUID.randomUUID().toString());
    }
}
