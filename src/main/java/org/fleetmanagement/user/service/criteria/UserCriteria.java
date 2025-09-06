package org.fleetmanagement.user.service.criteria;

import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link org.fleetmanagement.user.domain.User} entity. This class is used
 * in {@link org.fleetmanagement.user.web.rest.UserResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /users?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class UserCriteria implements Serializable, Criteria {

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter firstName;

    private StringFilter lastName;

    private StringFilter profileImageUrl;

    private StringFilter mail;

    private StringFilter phoneNumber;

    private StringFilter password;

    private StringFilter oldPassword;

    private LocalDateFilter lastLoginAt;

    private BooleanFilter isActive;

    private BooleanFilter isVerified;

    private StringFilter verificationToken;

    private StringFilter resetToken;

    private LocalDateFilter resetTokenExpiry;

    private StringFilter twoFactorCode;

    private LocalDateFilter twoFactorExpiry;

    private LocalDateFilter createdAt;

    private LocalDateFilter updatedAt;

    private LocalDateFilter deletedAt;

    private LongFilter rolesId;

    private Boolean distinct;

    public UserCriteria() {}

    public UserCriteria(UserCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.firstName = other.optionalFirstName().map(StringFilter::copy).orElse(null);
        this.lastName = other.optionalLastName().map(StringFilter::copy).orElse(null);
        this.profileImageUrl = other.optionalProfileImageUrl().map(StringFilter::copy).orElse(null);
        this.mail = other.optionalMail().map(StringFilter::copy).orElse(null);
        this.phoneNumber = other.optionalPhoneNumber().map(StringFilter::copy).orElse(null);
        this.password = other.optionalPassword().map(StringFilter::copy).orElse(null);
        this.oldPassword = other.optionalOldPassword().map(StringFilter::copy).orElse(null);
        this.lastLoginAt = other.optionalLastLoginAt().map(LocalDateFilter::copy).orElse(null);
        this.isActive = other.optionalIsActive().map(BooleanFilter::copy).orElse(null);
        this.isVerified = other.optionalIsVerified().map(BooleanFilter::copy).orElse(null);
        this.verificationToken = other.optionalVerificationToken().map(StringFilter::copy).orElse(null);
        this.resetToken = other.optionalResetToken().map(StringFilter::copy).orElse(null);
        this.resetTokenExpiry = other.optionalResetTokenExpiry().map(LocalDateFilter::copy).orElse(null);
        this.twoFactorCode = other.optionalTwoFactorCode().map(StringFilter::copy).orElse(null);
        this.twoFactorExpiry = other.optionalTwoFactorExpiry().map(LocalDateFilter::copy).orElse(null);
        this.createdAt = other.optionalCreatedAt().map(LocalDateFilter::copy).orElse(null);
        this.updatedAt = other.optionalUpdatedAt().map(LocalDateFilter::copy).orElse(null);
        this.deletedAt = other.optionalDeletedAt().map(LocalDateFilter::copy).orElse(null);
        this.rolesId = other.optionalRolesId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public UserCriteria copy() {
        return new UserCriteria(this);
    }

    public LongFilter getId() {
        return id;
    }

    public Optional<LongFilter> optionalId() {
        return Optional.ofNullable(id);
    }

    public LongFilter id() {
        if (id == null) {
            setId(new LongFilter());
        }
        return id;
    }

    public void setId(LongFilter id) {
        this.id = id;
    }

    public StringFilter getFirstName() {
        return firstName;
    }

    public Optional<StringFilter> optionalFirstName() {
        return Optional.ofNullable(firstName);
    }

    public StringFilter firstName() {
        if (firstName == null) {
            setFirstName(new StringFilter());
        }
        return firstName;
    }

    public void setFirstName(StringFilter firstName) {
        this.firstName = firstName;
    }

    public StringFilter getLastName() {
        return lastName;
    }

    public Optional<StringFilter> optionalLastName() {
        return Optional.ofNullable(lastName);
    }

    public StringFilter lastName() {
        if (lastName == null) {
            setLastName(new StringFilter());
        }
        return lastName;
    }

    public void setLastName(StringFilter lastName) {
        this.lastName = lastName;
    }

    public StringFilter getProfileImageUrl() {
        return profileImageUrl;
    }

    public Optional<StringFilter> optionalProfileImageUrl() {
        return Optional.ofNullable(profileImageUrl);
    }

    public StringFilter profileImageUrl() {
        if (profileImageUrl == null) {
            setProfileImageUrl(new StringFilter());
        }
        return profileImageUrl;
    }

    public void setProfileImageUrl(StringFilter profileImageUrl) {
        this.profileImageUrl = profileImageUrl;
    }

    public StringFilter getMail() {
        return mail;
    }

    public Optional<StringFilter> optionalMail() {
        return Optional.ofNullable(mail);
    }

    public StringFilter mail() {
        if (mail == null) {
            setMail(new StringFilter());
        }
        return mail;
    }

    public void setMail(StringFilter mail) {
        this.mail = mail;
    }

    public StringFilter getPhoneNumber() {
        return phoneNumber;
    }

    public Optional<StringFilter> optionalPhoneNumber() {
        return Optional.ofNullable(phoneNumber);
    }

    public StringFilter phoneNumber() {
        if (phoneNumber == null) {
            setPhoneNumber(new StringFilter());
        }
        return phoneNumber;
    }

    public void setPhoneNumber(StringFilter phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public StringFilter getPassword() {
        return password;
    }

    public Optional<StringFilter> optionalPassword() {
        return Optional.ofNullable(password);
    }

    public StringFilter password() {
        if (password == null) {
            setPassword(new StringFilter());
        }
        return password;
    }

    public void setPassword(StringFilter password) {
        this.password = password;
    }

    public StringFilter getOldPassword() {
        return oldPassword;
    }

    public Optional<StringFilter> optionalOldPassword() {
        return Optional.ofNullable(oldPassword);
    }

    public StringFilter oldPassword() {
        if (oldPassword == null) {
            setOldPassword(new StringFilter());
        }
        return oldPassword;
    }

    public void setOldPassword(StringFilter oldPassword) {
        this.oldPassword = oldPassword;
    }

    public LocalDateFilter getLastLoginAt() {
        return lastLoginAt;
    }

    public Optional<LocalDateFilter> optionalLastLoginAt() {
        return Optional.ofNullable(lastLoginAt);
    }

    public LocalDateFilter lastLoginAt() {
        if (lastLoginAt == null) {
            setLastLoginAt(new LocalDateFilter());
        }
        return lastLoginAt;
    }

    public void setLastLoginAt(LocalDateFilter lastLoginAt) {
        this.lastLoginAt = lastLoginAt;
    }

    public BooleanFilter getIsActive() {
        return isActive;
    }

    public Optional<BooleanFilter> optionalIsActive() {
        return Optional.ofNullable(isActive);
    }

    public BooleanFilter isActive() {
        if (isActive == null) {
            setIsActive(new BooleanFilter());
        }
        return isActive;
    }

    public void setIsActive(BooleanFilter isActive) {
        this.isActive = isActive;
    }

    public BooleanFilter getIsVerified() {
        return isVerified;
    }

    public Optional<BooleanFilter> optionalIsVerified() {
        return Optional.ofNullable(isVerified);
    }

    public BooleanFilter isVerified() {
        if (isVerified == null) {
            setIsVerified(new BooleanFilter());
        }
        return isVerified;
    }

    public void setIsVerified(BooleanFilter isVerified) {
        this.isVerified = isVerified;
    }

    public StringFilter getVerificationToken() {
        return verificationToken;
    }

    public Optional<StringFilter> optionalVerificationToken() {
        return Optional.ofNullable(verificationToken);
    }

    public StringFilter verificationToken() {
        if (verificationToken == null) {
            setVerificationToken(new StringFilter());
        }
        return verificationToken;
    }

    public void setVerificationToken(StringFilter verificationToken) {
        this.verificationToken = verificationToken;
    }

    public StringFilter getResetToken() {
        return resetToken;
    }

    public Optional<StringFilter> optionalResetToken() {
        return Optional.ofNullable(resetToken);
    }

    public StringFilter resetToken() {
        if (resetToken == null) {
            setResetToken(new StringFilter());
        }
        return resetToken;
    }

    public void setResetToken(StringFilter resetToken) {
        this.resetToken = resetToken;
    }

    public LocalDateFilter getResetTokenExpiry() {
        return resetTokenExpiry;
    }

    public Optional<LocalDateFilter> optionalResetTokenExpiry() {
        return Optional.ofNullable(resetTokenExpiry);
    }

    public LocalDateFilter resetTokenExpiry() {
        if (resetTokenExpiry == null) {
            setResetTokenExpiry(new LocalDateFilter());
        }
        return resetTokenExpiry;
    }

    public void setResetTokenExpiry(LocalDateFilter resetTokenExpiry) {
        this.resetTokenExpiry = resetTokenExpiry;
    }

    public StringFilter getTwoFactorCode() {
        return twoFactorCode;
    }

    public Optional<StringFilter> optionalTwoFactorCode() {
        return Optional.ofNullable(twoFactorCode);
    }

    public StringFilter twoFactorCode() {
        if (twoFactorCode == null) {
            setTwoFactorCode(new StringFilter());
        }
        return twoFactorCode;
    }

    public void setTwoFactorCode(StringFilter twoFactorCode) {
        this.twoFactorCode = twoFactorCode;
    }

    public LocalDateFilter getTwoFactorExpiry() {
        return twoFactorExpiry;
    }

    public Optional<LocalDateFilter> optionalTwoFactorExpiry() {
        return Optional.ofNullable(twoFactorExpiry);
    }

    public LocalDateFilter twoFactorExpiry() {
        if (twoFactorExpiry == null) {
            setTwoFactorExpiry(new LocalDateFilter());
        }
        return twoFactorExpiry;
    }

    public void setTwoFactorExpiry(LocalDateFilter twoFactorExpiry) {
        this.twoFactorExpiry = twoFactorExpiry;
    }

    public LocalDateFilter getCreatedAt() {
        return createdAt;
    }

    public Optional<LocalDateFilter> optionalCreatedAt() {
        return Optional.ofNullable(createdAt);
    }

    public LocalDateFilter createdAt() {
        if (createdAt == null) {
            setCreatedAt(new LocalDateFilter());
        }
        return createdAt;
    }

    public void setCreatedAt(LocalDateFilter createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateFilter getUpdatedAt() {
        return updatedAt;
    }

    public Optional<LocalDateFilter> optionalUpdatedAt() {
        return Optional.ofNullable(updatedAt);
    }

    public LocalDateFilter updatedAt() {
        if (updatedAt == null) {
            setUpdatedAt(new LocalDateFilter());
        }
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateFilter updatedAt) {
        this.updatedAt = updatedAt;
    }

    public LocalDateFilter getDeletedAt() {
        return deletedAt;
    }

    public Optional<LocalDateFilter> optionalDeletedAt() {
        return Optional.ofNullable(deletedAt);
    }

    public LocalDateFilter deletedAt() {
        if (deletedAt == null) {
            setDeletedAt(new LocalDateFilter());
        }
        return deletedAt;
    }

    public void setDeletedAt(LocalDateFilter deletedAt) {
        this.deletedAt = deletedAt;
    }

    public LongFilter getRolesId() {
        return rolesId;
    }

    public Optional<LongFilter> optionalRolesId() {
        return Optional.ofNullable(rolesId);
    }

    public LongFilter rolesId() {
        if (rolesId == null) {
            setRolesId(new LongFilter());
        }
        return rolesId;
    }

    public void setRolesId(LongFilter rolesId) {
        this.rolesId = rolesId;
    }

    public Boolean getDistinct() {
        return distinct;
    }

    public Optional<Boolean> optionalDistinct() {
        return Optional.ofNullable(distinct);
    }

    public Boolean distinct() {
        if (distinct == null) {
            setDistinct(true);
        }
        return distinct;
    }

    public void setDistinct(Boolean distinct) {
        this.distinct = distinct;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final UserCriteria that = (UserCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(firstName, that.firstName) &&
            Objects.equals(lastName, that.lastName) &&
            Objects.equals(profileImageUrl, that.profileImageUrl) &&
            Objects.equals(mail, that.mail) &&
            Objects.equals(phoneNumber, that.phoneNumber) &&
            Objects.equals(password, that.password) &&
            Objects.equals(oldPassword, that.oldPassword) &&
            Objects.equals(lastLoginAt, that.lastLoginAt) &&
            Objects.equals(isActive, that.isActive) &&
            Objects.equals(isVerified, that.isVerified) &&
            Objects.equals(verificationToken, that.verificationToken) &&
            Objects.equals(resetToken, that.resetToken) &&
            Objects.equals(resetTokenExpiry, that.resetTokenExpiry) &&
            Objects.equals(twoFactorCode, that.twoFactorCode) &&
            Objects.equals(twoFactorExpiry, that.twoFactorExpiry) &&
            Objects.equals(createdAt, that.createdAt) &&
            Objects.equals(updatedAt, that.updatedAt) &&
            Objects.equals(deletedAt, that.deletedAt) &&
            Objects.equals(rolesId, that.rolesId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            firstName,
            lastName,
            profileImageUrl,
            mail,
            phoneNumber,
            password,
            oldPassword,
            lastLoginAt,
            isActive,
            isVerified,
            verificationToken,
            resetToken,
            resetTokenExpiry,
            twoFactorCode,
            twoFactorExpiry,
            createdAt,
            updatedAt,
            deletedAt,
            rolesId,
            distinct
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "UserCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalFirstName().map(f -> "firstName=" + f + ", ").orElse("") +
            optionalLastName().map(f -> "lastName=" + f + ", ").orElse("") +
            optionalProfileImageUrl().map(f -> "profileImageUrl=" + f + ", ").orElse("") +
            optionalMail().map(f -> "mail=" + f + ", ").orElse("") +
            optionalPhoneNumber().map(f -> "phoneNumber=" + f + ", ").orElse("") +
            optionalPassword().map(f -> "password=" + f + ", ").orElse("") +
            optionalOldPassword().map(f -> "oldPassword=" + f + ", ").orElse("") +
            optionalLastLoginAt().map(f -> "lastLoginAt=" + f + ", ").orElse("") +
            optionalIsActive().map(f -> "isActive=" + f + ", ").orElse("") +
            optionalIsVerified().map(f -> "isVerified=" + f + ", ").orElse("") +
            optionalVerificationToken().map(f -> "verificationToken=" + f + ", ").orElse("") +
            optionalResetToken().map(f -> "resetToken=" + f + ", ").orElse("") +
            optionalResetTokenExpiry().map(f -> "resetTokenExpiry=" + f + ", ").orElse("") +
            optionalTwoFactorCode().map(f -> "twoFactorCode=" + f + ", ").orElse("") +
            optionalTwoFactorExpiry().map(f -> "twoFactorExpiry=" + f + ", ").orElse("") +
            optionalCreatedAt().map(f -> "createdAt=" + f + ", ").orElse("") +
            optionalUpdatedAt().map(f -> "updatedAt=" + f + ", ").orElse("") +
            optionalDeletedAt().map(f -> "deletedAt=" + f + ", ").orElse("") +
            optionalRolesId().map(f -> "rolesId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
