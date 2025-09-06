package org.fleetmanagement.user.service.criteria;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.Test;

class UserCriteriaTest {

    @Test
    void newUserCriteriaHasAllFiltersNullTest() {
        var userCriteria = new UserCriteria();
        assertThat(userCriteria).is(criteriaFiltersAre(Objects::isNull));
    }

    @Test
    void userCriteriaFluentMethodsCreatesFiltersTest() {
        var userCriteria = new UserCriteria();

        setAllFilters(userCriteria);

        assertThat(userCriteria).is(criteriaFiltersAre(Objects::nonNull));
    }

    @Test
    void userCriteriaCopyCreatesNullFilterTest() {
        var userCriteria = new UserCriteria();
        var copy = userCriteria.copy();

        assertThat(userCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::isNull)),
            criteria -> assertThat(criteria).isEqualTo(userCriteria)
        );
    }

    @Test
    void userCriteriaCopyDuplicatesEveryExistingFilterTest() {
        var userCriteria = new UserCriteria();
        setAllFilters(userCriteria);

        var copy = userCriteria.copy();

        assertThat(userCriteria).satisfies(
            criteria ->
                assertThat(criteria).is(
                    copyFiltersAre(copy, (a, b) -> (a == null || a instanceof Boolean) ? a == b : (a != b && a.equals(b)))
                ),
            criteria -> assertThat(criteria).isEqualTo(copy),
            criteria -> assertThat(criteria).hasSameHashCodeAs(copy)
        );

        assertThat(copy).satisfies(
            criteria -> assertThat(criteria).is(criteriaFiltersAre(Objects::nonNull)),
            criteria -> assertThat(criteria).isEqualTo(userCriteria)
        );
    }

    @Test
    void toStringVerifier() {
        var userCriteria = new UserCriteria();

        assertThat(userCriteria).hasToString("UserCriteria{}");
    }

    private static void setAllFilters(UserCriteria userCriteria) {
        userCriteria.id();
        userCriteria.firstName();
        userCriteria.lastName();
        userCriteria.profileImageUrl();
        userCriteria.mail();
        userCriteria.phoneNumber();
        userCriteria.password();
        userCriteria.oldPassword();
        userCriteria.lastLoginAt();
        userCriteria.isActive();
        userCriteria.isVerified();
        userCriteria.verificationToken();
        userCriteria.resetToken();
        userCriteria.resetTokenExpiry();
        userCriteria.twoFactorCode();
        userCriteria.twoFactorExpiry();
        userCriteria.createdAt();
        userCriteria.updatedAt();
        userCriteria.deletedAt();
        userCriteria.rolesId();
        userCriteria.distinct();
    }

    private static Condition<UserCriteria> criteriaFiltersAre(Function<Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId()) &&
                condition.apply(criteria.getFirstName()) &&
                condition.apply(criteria.getLastName()) &&
                condition.apply(criteria.getProfileImageUrl()) &&
                condition.apply(criteria.getMail()) &&
                condition.apply(criteria.getPhoneNumber()) &&
                condition.apply(criteria.getPassword()) &&
                condition.apply(criteria.getOldPassword()) &&
                condition.apply(criteria.getLastLoginAt()) &&
                condition.apply(criteria.getIsActive()) &&
                condition.apply(criteria.getIsVerified()) &&
                condition.apply(criteria.getVerificationToken()) &&
                condition.apply(criteria.getResetToken()) &&
                condition.apply(criteria.getResetTokenExpiry()) &&
                condition.apply(criteria.getTwoFactorCode()) &&
                condition.apply(criteria.getTwoFactorExpiry()) &&
                condition.apply(criteria.getCreatedAt()) &&
                condition.apply(criteria.getUpdatedAt()) &&
                condition.apply(criteria.getDeletedAt()) &&
                condition.apply(criteria.getRolesId()) &&
                condition.apply(criteria.getDistinct()),
            "every filter matches"
        );
    }

    private static Condition<UserCriteria> copyFiltersAre(UserCriteria copy, BiFunction<Object, Object, Boolean> condition) {
        return new Condition<>(
            criteria ->
                condition.apply(criteria.getId(), copy.getId()) &&
                condition.apply(criteria.getFirstName(), copy.getFirstName()) &&
                condition.apply(criteria.getLastName(), copy.getLastName()) &&
                condition.apply(criteria.getProfileImageUrl(), copy.getProfileImageUrl()) &&
                condition.apply(criteria.getMail(), copy.getMail()) &&
                condition.apply(criteria.getPhoneNumber(), copy.getPhoneNumber()) &&
                condition.apply(criteria.getPassword(), copy.getPassword()) &&
                condition.apply(criteria.getOldPassword(), copy.getOldPassword()) &&
                condition.apply(criteria.getLastLoginAt(), copy.getLastLoginAt()) &&
                condition.apply(criteria.getIsActive(), copy.getIsActive()) &&
                condition.apply(criteria.getIsVerified(), copy.getIsVerified()) &&
                condition.apply(criteria.getVerificationToken(), copy.getVerificationToken()) &&
                condition.apply(criteria.getResetToken(), copy.getResetToken()) &&
                condition.apply(criteria.getResetTokenExpiry(), copy.getResetTokenExpiry()) &&
                condition.apply(criteria.getTwoFactorCode(), copy.getTwoFactorCode()) &&
                condition.apply(criteria.getTwoFactorExpiry(), copy.getTwoFactorExpiry()) &&
                condition.apply(criteria.getCreatedAt(), copy.getCreatedAt()) &&
                condition.apply(criteria.getUpdatedAt(), copy.getUpdatedAt()) &&
                condition.apply(criteria.getDeletedAt(), copy.getDeletedAt()) &&
                condition.apply(criteria.getRolesId(), copy.getRolesId()) &&
                condition.apply(criteria.getDistinct(), copy.getDistinct()),
            "every filter matches"
        );
    }
}
